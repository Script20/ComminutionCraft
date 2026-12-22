package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.config.ConfigInt;
import com.script.comminutioncraft.common.config.MachineConfig;
import com.script.comminutioncraft.common.machine.control.ControllableMachine;
import com.script.comminutioncraft.common.machine.control.MachineControls;
import com.script.comminutioncraft.common.machine.control.RelativeSide;
import com.script.comminutioncraft.common.machine.control.SideMode;
import com.script.comminutioncraft.common.registry.ModBlockEntities;
import com.script.comminutioncraft.common.util.Transfer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import org.jetbrains.annotations.Nullable;

/**
 * Where a Fusion Reactor meets the world. The whole port is Input or Output ({@link AcceleratorPortBlock#OUTPUT},
 * switched with the wrench): an Input port takes fuel pellets and plasma on every face; an Output port gives FE and
 * tritium on every face and pushes them into the blocks around it. The port only works while it's part of a formed
 * reactor; the controller links it on every structure check.
 * <p>
 * Up to 0.16.0 every face had its own mode; {@link #convertOldPort} turns such a port into an Input or Output one.
 */
public class ReactorPortBlockEntity extends BlockEntity implements TickingMachine, ControllableMachine {
    /** Max mB of tritium pushed per tick, across all output faces. */
    public static final ConfigInt MAX_TRITIUM_OUTPUT = MachineConfig.FUSION_REACTOR_PORT_TRITIUM_OUTPUT;

    private final MachineControls controls = new MachineControls(MachineControls.outputBelow(), this::setChanged);
    private @Nullable BlockPos controllerPos;
    /** The face modes of a port saved before 0.17.0, until its first tick converts it. */
    private @Nullable Integer oldSides;

    public ReactorPortBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REACTOR_PORT.get(), pos, state);
    }

    /** Links the port; cables and pipes beside it look again when it just became part of a formed multiblock. */
    void setController(BlockPos pos, boolean justFormed) {
        if (justFormed || !pos.equals(controllerPos)) {
            controllerPos = pos;
            refreshFaces();
        }
    }

    /** The formed reactor this port belongs to, or null. */
    public @Nullable FusionReactorBlockEntity getReactor() {
        if (controllerPos == null || level == null) {
            return null;
        }
        return level.getBlockEntity(controllerPos) instanceof FusionReactorBlockEntity reactor && reactor.isFormed() ? reactor : null;
    }

    public boolean isOutput() {
        return AcceleratorPortBlock.isOutput(getBlockState());
    }

    public @Nullable IItemHandler getItemHandler(@Nullable Direction side) {
        FusionReactorBlockEntity reactor = getReactor();
        return reactor != null && !isOutput() ? new SidedInvWrapper(reactor, Direction.UP) : null;
    }

    public @Nullable IFluidHandler getFluidHandler(@Nullable Direction side) {
        FusionReactorBlockEntity reactor = getReactor();
        if (reactor == null) {
            return null;
        }
        return isOutput() ? reactor.getTritium().extractOnly() : reactor.getPlasma().insertOnly();
    }

    public @Nullable IEnergyStorage getEnergyHandler(@Nullable Direction side) {
        FusionReactorBlockEntity reactor = getReactor();
        return reactor != null && isOutput() ? reactor.getEnergyOutput() : null;
    }

    // ---- Ticking: an Output port pushes FE and tritium out of every face ----

    @Override
    public MachineControls getControls() {
        return controls;
    }

    @Override
    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        if (oldSides != null) {
            convertOldPort(level, pos, oldSides);
            return;
        }
        FusionReactorBlockEntity reactor = getReactor();
        if (reactor == null || !isOutput()) {
            return;
        }
        int energyBudget = Math.min(FusionReactorBlockEntity.MAX_ENERGY_OUTPUT.get(), reactor.getEnergy().getEnergy());
        int tritiumBudget = Math.min(MAX_TRITIUM_OUTPUT.get(), reactor.getTritium().getAmount());
        for (Direction direction : Direction.values()) {
            BlockPos next = pos.relative(direction);
            if (isReactorPart(level, next)) {
                continue; // don't feed the reactor its own output
            }
            if (energyBudget > 0) {
                IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK, next, direction.getOpposite());
                if (target != null) {
                    energyBudget -= Transfer.energy(reactor.getEnergyOutput(), target, energyBudget);
                }
            }
            if (tritiumBudget > 0) {
                IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, next, direction.getOpposite());
                if (target != null) {
                    tritiumBudget -= Transfer.fluid(reactor.getTritium(), target, tritiumBudget);
                }
            }
        }
    }

    private static boolean isReactorPart(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ReactorPortBlockEntity || level.getBlockEntity(pos) instanceof FusionReactorBlockEntity;
    }

    /** An old port becomes Output if one of its Output faces had something to give FE or tritium to, else Input. */
    private void convertOldPort(ServerLevel level, BlockPos pos, int sides) {
        oldSides = null;
        setChanged();
        for (Direction direction : Direction.values()) {
            BlockPos next = pos.relative(direction);
            if (MachineControls.unpackSide(sides, RelativeSide.of(getFacing(), direction)) == SideMode.OUTPUT && !isReactorPart(level, next)
                    && (level.getCapability(Capabilities.EnergyStorage.BLOCK, next, direction.getOpposite()) != null
                    || level.getCapability(Capabilities.FluidHandler.BLOCK, next, direction.getOpposite()) != null)) {
                AcceleratorPortBlock.toggle(level, pos);
                return;
            }
        }
    }

    // ---- Saving (the mode is in the block state) ----

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        oldSides = tag.contains("side_config") ? tag.getInt("side_config") : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (oldSides != null) {
            tag.putInt("side_config", oldSides);
        }
    }
}
