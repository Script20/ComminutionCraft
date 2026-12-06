package com.script.comminutioncraft.common.cable;

import com.script.comminutioncraft.common.config.ConfigInt;
import com.script.comminutioncraft.common.config.MachineConfig;
import com.script.comminutioncraft.common.pipe.ItemPipeBlock;
import com.script.comminutioncraft.common.registry.ModBlockEntities;
import com.script.comminutioncraft.common.registry.ModFluids;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.Nullable;

/**
 * A fluid conduit; fluid moves through {@link PipeFluidHandler}. The Fluid Pipe carries any fluid, the Plasma Cable
 * only plasma (and faster). A pipe connects to any block with a fluid handler on that side that can hold something it
 * carries (so a Plasma Cable ignores a water generator), but never to another kind of conduit.
 * <p>
 * Like the Item Pipe (owner, 2026-12-06), each side touching a block is Insert (the default), Extract or None (the cut
 * side): the wrench's Cables/Pipes mode cycles them, and right-click opens the GUI on the clicked side, with the
 * redstone mode for Extract and a circuit-sized fluid filter ({@link FluidPipeBlockEntity}).
 */
public class FluidPipeBlock extends ConduitBlock implements EntityBlock {
    /** Fluid Pipe: any fluid. */
    public static final ConfigInt FLUID_PIPE_RATE = MachineConfig.CABLES_FLUID_PIPE;
    /** Tier 5 Magnetic Conduit (antimatter only). */
    public static final ConfigInt MAGNETIC_CONDUIT_RATE = MachineConfig.CABLES_MAGNETIC_CONDUIT;
    /** Plasma Cable: plasma only. */
    public static final ConfigInt PLASMA_CABLE_RATE = MachineConfig.CABLES_PLASMA_CABLE;

    private final IntSupplier transferRate;
    private final Predicate<FluidResource> carries;
    /** A fluid this pipe carries, used to ask neighbours whether they could hold it (EMPTY = any fluid). */
    private final Supplier<FluidResource> sample;

    public FluidPipeBlock(Properties properties, IntSupplier transferRate, Predicate<FluidResource> carries,
                          Supplier<FluidResource> sample) {
        super(properties);
        this.transferRate = transferRate;
        this.carries = carries;
        this.sample = sample;
    }

    /** A pipe for any fluid. */
    public FluidPipeBlock(Properties properties, IntSupplier transferRate) {
        this(properties, transferRate, resource -> !ModFluids.isAntimatter(resource),
                () -> FluidResource.EMPTY);
    }

    /** Most mB one insert carries, and one Extract side pulls each tick. */
    public int getTransferRate() {
        return transferRate.getAsInt();
    }

    public boolean carries(FluidResource resource) {
        return carries.test(resource);
    }

    @Override
    protected boolean connectsTo(Level level, BlockPos neighbourPos, Direction side) {
        return hasTank(level, neighbourPos, side);
    }

    /** Whether the block at {@code neighbourPos} has a fluid handler on {@code side} that can hold what this pipe carries. */
    private boolean hasTank(Level level, BlockPos neighbourPos, Direction side) {
        if (level.getBlockState(neighbourPos).getBlock() instanceof ConduitBlock) {
            return false;
        }
        ResourceHandler<FluidResource> handler = level.getCapability(Capabilities.Fluid.BLOCK, neighbourPos, side);
        if (handler == null) {
            return false;
        }
        FluidResource fluid = sample.get();
        if (fluid.isEmpty()) {
            return true;
        }
        for (int i = 0; i < handler.size(); i++) {
            if (handler.isValid(i, fluid)) {
                return true;
            }
        }
        return false;
    }

    /** The sides of the pipe at {@code pos} that touch a block it can join, as a bit mask (bit = ordinal). */
    public static int tankSides(Level level, BlockPos pos) {
        if (!(level.getBlockState(pos).getBlock() instanceof FluidPipeBlock pipe)) {
            return 0;
        }
        int mask = 0;
        for (Direction direction : Direction.values()) {
            if (pipe.hasTank(level, pos.relative(direction), direction.getOpposite())) {
                mask |= 1 << direction.ordinal();
            }
        }
        return mask;
    }

    // ---- Insert / Extract / None ----

    public static ItemPipeBlock.Mode mode(Level level, BlockPos pos, Direction side) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof FluidPipeBlock) || !(level.getBlockEntity(pos) instanceof FluidPipeBlockEntity pipe)
                || state.getValue(CONNECTIONS.get(side)) != CableConnection.MACHINE) {
            return ItemPipeBlock.Mode.NONE;
        }
        return pipe.side(side).isExtract() ? ItemPipeBlock.Mode.EXTRACT : ItemPipeBlock.Mode.INSERT;
    }

    /**
     * Insert -> Extract -> None -> Insert on a side touching a block. Returns the new mode, or null if that side doesn't
     * touch a block (then it's a pipe-to-pipe arm, which the wrench cuts / restores as usual).
     */
    public static ItemPipeBlock.@Nullable Mode cycleMode(Level level, BlockPos pos, Direction side) {
        if ((tankSides(level, pos) & (1 << side.ordinal())) == 0) {
            return null;
        }
        ItemPipeBlock.Mode next = switch (mode(level, pos, side)) {
            case INSERT -> ItemPipeBlock.Mode.EXTRACT;
            case EXTRACT -> ItemPipeBlock.Mode.NONE;
            case NONE -> ItemPipeBlock.Mode.INSERT;
        };
        setMode(level, pos, side, next);
        return next;
    }

    /** Sets a side touching a block to Insert, Extract or None (None cuts the side). */
    public static void setMode(Level level, BlockPos pos, Direction side, ItemPipeBlock.Mode mode) {
        if (!(level.getBlockEntity(pos) instanceof FluidPipeBlockEntity pipe)) {
            return;
        }
        BlockState state = level.getBlockState(pos);
        CableConnection connection = state.getValue(CONNECTIONS.get(side));
        if ((mode == ItemPipeBlock.Mode.NONE) != (connection == CableConnection.DISABLED)) {
            toggleSide(level, pos, side);
        } else if (mode != ItemPipeBlock.Mode.NONE && connection != CableConnection.MACHINE) {
            level.setBlock(pos, state.setValue(CONNECTIONS.get(side),
                    ((ConduitBlock) state.getBlock()).connectionTo(level, pos, side, connection)), UPDATE_ALL);
        }
        pipe.side(side).extract = mode == ItemPipeBlock.Mode.EXTRACT;
        pipe.settingsChanged();
    }

    // ---- GUI ----

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        int sides = tankSides(level, pos);
        if (sides == 0) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof FluidPipeBlockEntity pipe) {
            Vec3 offset = hit.getLocation().subtract(Vec3.atCenterOf(pos));
            Direction clicked = Direction.getApproximateNearest(offset.x, offset.y, offset.z);
            Direction first = (sides & (1 << clicked.ordinal())) != 0 ? clicked : firstSide(sides);
            serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) -> new FluidPipeMenu(id, inventory, pipe, first),
                    getName()), buffer -> {
                buffer.writeBlockPos(pos);
                buffer.writeEnum(first);
            });
        }
        return InteractionResult.SUCCESS;
    }

    private static Direction firstSide(int sides) {
        for (Direction direction : Direction.values()) {
            if ((sides & (1 << direction.ordinal())) != 0) {
                return direction;
            }
        }
        return Direction.NORTH;
    }

    // ---- Block entity ----

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FluidPipeBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() || type != ModBlockEntities.FLUID_PIPE.get() ? null
                : (tickLevel, pos, tickState, entity) -> ((FluidPipeBlockEntity) entity).serverTick((ServerLevel) tickLevel, pos, tickState);
    }
}
