package com.script.comminutioncraft.common.cable;

import com.script.comminutioncraft.common.machine.BlockRemoval;
import com.script.comminutioncraft.common.registry.ModBlockEntities;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/**
 * The settings of a fluid pipe's six sides (Fluid Pipe, Plasma Cable, Magnetic Conduit; owner 2026-12-06: the Item
 * Pipe's extract and filter system). Extract sides pull up to the pipe's rate every tick (when redstone allows) and hand
 * it to the Insert sides of the pipes joined to it: the nearest that takes it first, or with a circuit and round robin
 * on, a different one first each time. Nothing waits in the pipe: a pull only takes what the targets accept.
 */
public class FluidPipeBlockEntity extends BlockEntity implements BlockRemoval {
    /** A pipe side touching a block. */
    public record Target(BlockPos pipe, Direction side) {}

    private final Map<Direction, FluidPipeSide> sides = new EnumMap<>(Direction.class);
    /** The targets nearest first, for the network they were found in (rebuilt when the network changes). */
    private CableNetworks.@Nullable Network cachedFor;
    private List<Target> cachedTargets = List.of();

    public FluidPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUID_PIPE.get(), pos, state);
        for (Direction direction : Direction.values()) {
            sides.put(direction, new FluidPipeSide());
        }
    }

    public FluidPipeSide side(Direction direction) {
        return sides.get(direction);
    }

    /** Settings changed (mode, filter...): save and tell clients (the renderer draws Extract plates). */
    public void settingsChanged() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /**
     * Whether the pipe side at {@code pipe} / {@code side} takes this fluid: an Insert side whose filter lets it through.
     * Used for the fluid machines push in too.
     */
    public static boolean takes(Level level, BlockPos pipe, Direction side, FluidStack resource) {
        if (!(level.getBlockEntity(pipe) instanceof FluidPipeBlockEntity entity)) {
            return true;
        }
        FluidPipeSide settings = entity.side(side);
        return !settings.extract && settings.passes(resource);
    }

    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof FluidPipeBlock pipe)) {
            return;
        }
        Boolean powered = null;
        for (Direction direction : Direction.values()) {
            FluidPipeSide side = sides.get(direction);
            if (!side.extract || state.getValue(ConduitBlock.CONNECTIONS.get(direction)) != CableConnection.MACHINE) {
                continue;
            }
            if (powered == null) {
                powered = level.hasNeighborSignal(pos);
            }
            if (side.redstone.allows(powered)) {
                pull(level, pos, direction, side, pipe);
            }
        }
    }

    /**
     * Pulls up to the pipe's rate out of the block on {@code direction}, tank by tank, and puts it straight into the
     * targets that take it. 26.1 does it in one transaction; here what the targets would take is worked out first
     * (simulated), and only that is drained.
     */
    private void pull(ServerLevel level, BlockPos pos, Direction direction, FluidPipeSide side, FluidPipeBlock pipe) {
        BlockPos sourcePos = pos.relative(direction);
        IFluidHandler source = level.getCapability(Capabilities.FluidHandler.BLOCK, sourcePos, direction.getOpposite());
        if (source == null || source instanceof PipeFluidHandler) {
            return;
        }
        int budget = pipe.getTransferRate();
        List<Target> targets = null;
        for (int tank = 0; tank < source.getTanks() && budget > 0; tank++) {
            FluidStack resource = source.getFluidInTank(tank);
            if (resource.isEmpty() || !pipe.carries(resource) || !side.passes(resource)) {
                continue;
            }
            FluidStack can = source.drain(resource.copyWithAmount(Math.min(resource.getAmount(), budget)), IFluidHandler.FluidAction.SIMULATE);
            if (can.isEmpty()) {
                continue;
            }
            if (targets == null) {
                targets = targets(level, pos);
            }
            List<IFluidHandler> into = handlers(level, targets, can, sourcePos);
            if (into.isEmpty()) {
                continue;
            }
            int first = side.spreads() ? Math.floorMod(side.robin, into.size()) : 0;
            int fits = 0;
            for (int i = 0; i < into.size() && fits < can.getAmount(); i++) {
                fits += into.get((first + i) % into.size()).fill(can.copyWithAmount(can.getAmount() - fits), IFluidHandler.FluidAction.SIMULATE);
            }
            if (fits <= 0) {
                continue;
            }
            FluidStack taken = source.drain(can.copyWithAmount(fits), IFluidHandler.FluidAction.EXECUTE);
            int left = taken.getAmount();
            for (int i = 0; i < into.size() && left > 0; i++) {
                left -= into.get((first + i) % into.size()).fill(taken.copyWithAmount(left), IFluidHandler.FluidAction.EXECUTE);
            }
            if (left > 0) {
                source.fill(taken.copyWithAmount(left), IFluidHandler.FluidAction.EXECUTE); // nobody took it after all
            }
            budget -= taken.getAmount() - left;
            if (side.spreads()) {
                side.robin = first + 1;
            }
            setChanged();
        }
    }

    /** The handlers behind the targets that take {@code resource}, nearest first (never the block it came out of). */
    private static List<IFluidHandler> handlers(Level level, List<Target> targets, FluidStack resource, BlockPos sourcePos) {
        List<IFluidHandler> handlers = new ArrayList<>();
        for (Target target : targets) {
            BlockPos block = target.pipe().relative(target.side());
            if (block.equals(sourcePos) || !level.isLoaded(block) || !takes(level, target.pipe(), target.side(), resource)) {
                continue;
            }
            IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, block, target.side().getOpposite());
            if (handler != null && !(handler instanceof PipeFluidHandler)) {
                handlers.add(handler);
            }
        }
        return handlers;
    }

    private List<Target> targets(Level level, BlockPos pos) {
        CableNetworks.Network network = CableNetworks.get(level, pos);
        if (network != cachedFor) {
            cachedTargets = search(level, pos);
            cachedFor = network;
        }
        return cachedTargets;
    }

    /** Every pipe side touching a block in the pipes joined to {@code start}, nearest (fewest pipes away) first. */
    static List<Target> search(Level level, BlockPos start) {
        Block block = level.getBlockState(start).getBlock();
        List<Target> targets = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>(List.of(start));
        ArrayDeque<BlockPos> queue = new ArrayDeque<>(List.of(start));
        while (!queue.isEmpty() && seen.size() < 8192) {
            BlockPos pos = queue.poll();
            BlockState state = level.getBlockState(pos);
            if (!state.is(block)) {
                continue;
            }
            for (Direction direction : Direction.values()) {
                CableConnection connection = state.getValue(ConduitBlock.CONNECTIONS.get(direction));
                BlockPos next = pos.relative(direction);
                if (connection == CableConnection.CABLE && level.isLoaded(next) && seen.add(next)) {
                    queue.add(next);
                } else if (connection == CableConnection.MACHINE) {
                    targets.add(new Target(pos.immutable(), direction));
                }
            }
        }
        return List.copyOf(targets);
    }

    // ---- Breaking: the circuits drop ----

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null) {
            for (FluidPipeSide side : sides.values()) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, side.circuit);
            }
        }
    }

    // ---- Saving and client sync ----

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
        for (Direction direction : Direction.values()) {
            FluidPipeSide side = new FluidPipeSide();
            if (tag.contains(direction.getSerializedName())) {
                side.load(tag.getCompound(direction.getSerializedName()), ops);
            }
            sides.put(direction, side);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
        for (Direction direction : Direction.values()) {
            FluidPipeSide side = sides.get(direction);
            if (!side.isDefault()) {
                CompoundTag saved = new CompoundTag();
                side.save(saved, ops);
                tag.put(direction.getSerializedName(), saved);
            }
        }
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = saveWithoutMetadata(registries);
        // Default sides aren't saved, so a pipe set back to all-Insert gives an empty tag, and 1.21.1's onDataPacket
        // skips empty tags: the client would keep drawing the old Extract plate. Never send it empty.
        tag.putBoolean("synced", true);
        return tag;
    }
}
