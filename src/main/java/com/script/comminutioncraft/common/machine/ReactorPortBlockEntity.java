package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.config.ConfigInt;
import com.script.comminutioncraft.common.config.MachineConfig;
import com.script.comminutioncraft.common.machine.control.ControllableMachine;
import com.script.comminutioncraft.common.machine.control.MachineControls;
import com.script.comminutioncraft.common.machine.control.SideMode;
import com.script.comminutioncraft.common.registry.ModBlockEntities;
import com.script.comminutioncraft.common.registry.ModDataComponents;
import com.script.comminutioncraft.common.util.Transfer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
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
 * Where a Fusion Reactor meets the world. Each face follows the side config like a machine: Input faces take fuel
 * pellets and plasma, Output faces give FE and tritium (and push them into the block there). The port only works while
 * it's part of a formed reactor; the controller links it on every structure check.
 */
public class ReactorPortBlockEntity extends BlockEntity implements TickingMachine, ControllableMachine {
    /** Max mB of tritium pushed per tick, across all output faces. */
    public static final ConfigInt MAX_TRITIUM_OUTPUT = MachineConfig.FUSION_REACTOR_PORT_TRITIUM_OUTPUT;

    private final MachineControls controls = new MachineControls(MachineControls.outputBelow(), this::onControlsChanged);
    private @Nullable BlockPos controllerPos;

    public ReactorPortBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REACTOR_PORT.get(), pos, state);
    }

    void setController(BlockPos pos) {
        if (!pos.equals(controllerPos)) {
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

    public @Nullable IItemHandler getItemHandler(@Nullable Direction side) {
        FusionReactorBlockEntity reactor = getReactor();
        return reactor != null && sideMode(side) == SideMode.INPUT ? new SidedInvWrapper(reactor, Direction.UP) : null;
    }

    public @Nullable IFluidHandler getFluidHandler(@Nullable Direction side) {
        FusionReactorBlockEntity reactor = getReactor();
        if (reactor == null) {
            return null;
        }
        return switch (sideMode(side)) {
            case INPUT -> reactor.getPlasma().insertOnly();
            case OUTPUT -> reactor.getTritium().extractOnly();
            case NONE, BYPRODUCT -> null;
        };
    }

    public @Nullable IEnergyStorage getEnergyHandler(@Nullable Direction side) {
        FusionReactorBlockEntity reactor = getReactor();
        return reactor != null && sideMode(side) == SideMode.OUTPUT ? reactor.getEnergyOutput() : null;
    }

    // ---- Ticking: push FE and tritium out of Output faces ----

    @Override
    public MachineControls getControls() {
        return controls;
    }

    private void onControlsChanged() {
        setChanged();
        refreshFaces();
    }

    @Override
    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        FusionReactorBlockEntity reactor = getReactor();
        if (reactor == null) {
            return;
        }
        int energyBudget = Math.min(FusionReactorBlockEntity.MAX_ENERGY_OUTPUT.get(), reactor.getEnergy().getEnergy());
        int tritiumBudget = Math.min(MAX_TRITIUM_OUTPUT.get(), reactor.getTritium().getAmount());
        for (Direction direction : Direction.values()) {
            if (sideMode(direction) != SideMode.OUTPUT) {
                continue;
            }
            BlockPos next = pos.relative(direction);
            if (level.getBlockEntity(next) instanceof ReactorPortBlockEntity || level.getBlockEntity(next) instanceof FusionReactorBlockEntity) {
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

    // ---- Wrench pickup keeps the settings ----

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        controls.saveTo(components);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        controls.loadFrom(components.get(ModDataComponents.MACHINE_SETTINGS.get()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        controls.load(tag);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        controls.save(tag);
    }
}
