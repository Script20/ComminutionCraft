package com.script.comminutioncraft.common.cable;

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
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

/**
 * The settings of a fluid pipe's six sides (Fluid Pipe, Plasma Cable, Magnetic Conduit; owner 2026-12-06: the Item
 * Pipe's extract and filter system). Extract sides pull up to the pipe's rate every tick (when redstone allows) and hand
 * it to the Insert sides of the pipes joined to it: the nearest that takes it first, or with a circuit and round robin
 * on, a different one first each time. Nothing waits in the pipe: a pull only takes what the targets accept.
 */
public class FluidPipeBlockEntity extends BlockEntity {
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
    public static boolean takes(Level level, BlockPos pipe, Direction side, FluidResource resource) {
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
     * targets that take it (in one transaction: what nobody takes stays where it was).
     */
    private void pull(ServerLevel level, BlockPos pos, Direction direction, FluidPipeSide side, FluidPipeBlock pipe) {
        BlockPos sourcePos = pos.relative(direction);
        ResourceHandler<FluidResource> source = level.getCapability(Capabilities.Fluid.BLOCK, sourcePos, direction.getOpposite());
        if (source == null || source instanceof PipeFluidHandler) {
            return;
        }
        int budget = pipe.getTransferRate();
        List<Target> targets = null;
        for (int slot = 0; slot < source.size() && budget > 0; slot++) {
            FluidResource resource = source.getResource(slot);
            if (resource.isEmpty() || !pipe.carries(resource) || !side.passes(resource)) {
                continue;
            }
            int have = (int) Math.min(source.getAmountAsLong(slot), budget);
            if (have <= 0) {
                continue;
            }
            if (targets == null) {
                targets = targets(level, pos);
            }
            List<ResourceHandler<FluidResource>> into = handlers(level, targets, resource, sourcePos);
            if (into.isEmpty()) {
                continue;
            }
            int first = side.spreads() ? Math.floorMod(side.robin, into.size()) : 0;
            try (Transaction transaction = Transaction.openRoot()) {
                int given = 0;
                for (int i = 0; i < into.size() && given < have; i++) {
                    given += into.get((first + i) % into.size()).insert(resource, have - given, transaction);
                }
                if (given > 0 && source.extract(slot, resource, given, transaction) == given) {
                    transaction.commit();
                    budget -= given;
                    if (side.spreads()) {
                        side.robin = first + 1;
                    }
                    setChanged();
                }
            }
        }
    }

    /** The handlers behind the targets that take {@code resource}, nearest first (never the block it came out of). */
    private static List<ResourceHandler<FluidResource>> handlers(Level level, List<Target> targets, FluidResource resource,
                                                                 BlockPos sourcePos) {
        List<ResourceHandler<FluidResource>> handlers = new ArrayList<>();
        for (Target target : targets) {
            BlockPos block = target.pipe().relative(target.side());
            if (block.equals(sourcePos) || !level.isLoaded(block) || !takes(level, target.pipe(), target.side(), resource)) {
                continue;
            }
            ResourceHandler<FluidResource> handler = level.getCapability(Capabilities.Fluid.BLOCK, block, target.side().getOpposite());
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
        super.preRemoveSideEffects(pos, state);
        if (level != null) {
            for (FluidPipeSide side : sides.values()) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, side.circuit);
            }
        }
    }

    // ---- Saving and client sync ----

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        for (Direction direction : Direction.values()) {
            FluidPipeSide side = new FluidPipeSide();
            input.child(direction.getSerializedName()).ifPresent(side::load);
            sides.put(direction, side);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        for (Direction direction : Direction.values()) {
            FluidPipeSide side = sides.get(direction);
            if (!side.isDefault()) {
                side.save(output.child(direction.getSerializedName()));
            }
        }
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
