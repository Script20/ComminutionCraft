package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.config.ConfigInt;
import com.script.comminutioncraft.common.config.MachineConfig;
import com.script.comminutioncraft.common.machine.control.ControllableMachine;
import com.script.comminutioncraft.common.machine.control.MachineControls;
import com.script.comminutioncraft.common.machine.control.RelativeSide;
import com.script.comminutioncraft.common.machine.control.SideMode;
import com.script.comminutioncraft.common.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import org.jspecify.annotations.Nullable;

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

    public @Nullable ResourceHandler<ItemResource> getItemHandler(@Nullable Direction side) {
        FusionReactorBlockEntity reactor = getReactor();
        return reactor != null && !isOutput() ? new WorldlyContainerWrapper(reactor, Direction.UP) : null;
    }

    public @Nullable ResourceHandler<FluidResource> getFluidHandler(@Nullable Direction side) {
        FusionReactorBlockEntity reactor = getReactor();
        if (reactor == null) {
            return null;
        }
        return isOutput() ? reactor.getTritium().extractOnly() : reactor.getPlasma().insertOnly();
    }

    public @Nullable EnergyHandler getEnergyHandler(@Nullable Direction side) {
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
                EnergyHandler target = level.getCapability(Capabilities.Energy.BLOCK, next, direction.getOpposite());
                if (target != null) {
                    energyBudget -= EnergyHandlerUtil.move(reactor.getEnergyOutput(), target, energyBudget, null);
                }
            }
            if (tritiumBudget > 0) {
                ResourceHandler<FluidResource> target = level.getCapability(Capabilities.Fluid.BLOCK, next, direction.getOpposite());
                if (target != null) {
                    tritiumBudget -= ResourceHandlerUtil.move(reactor.getTritium(), target, resource -> true, tritiumBudget, null);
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
                    && (level.getCapability(Capabilities.Energy.BLOCK, next, direction.getOpposite()) != null
                    || level.getCapability(Capabilities.Fluid.BLOCK, next, direction.getOpposite()) != null)) {
                AcceleratorPortBlock.toggle(level, pos);
                return;
            }
        }
    }

    // ---- Saving (the mode is in the block state) ----

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        oldSides = input.getInt("side_config").orElse(null);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        if (oldSides != null) {
            output.putInt("side_config", oldSides);
        }
    }
}
