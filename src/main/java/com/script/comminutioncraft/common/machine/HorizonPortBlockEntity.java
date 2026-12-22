package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.machine.control.ControllableMachine;
import com.script.comminutioncraft.common.machine.control.MachineControls;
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
 * Where the Event Horizon Reactor meets the world. An Input port takes items (matter for the black hole, into the
 * controller's intake slot) and antimatter (to ignite it) on every face; an Output port gives FE on every face and
 * pushes it into the blocks around it (never into the reactor). Works only while it's part of a formed reactor.
 */
public class HorizonPortBlockEntity extends BlockEntity implements TickingMachine, ControllableMachine {
    private final MachineControls controls = new MachineControls(MachineControls.outputBelow(), this::setChanged);
    private @Nullable BlockPos controllerPos;

    public HorizonPortBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HORIZON_PORT.get(), pos, state);
    }

    /** Links the port; cables and pipes beside it look again when it just became part of a formed multiblock. */
    void setController(BlockPos pos, boolean justFormed) {
        if (justFormed || !pos.equals(controllerPos)) {
            controllerPos = pos;
            refreshFaces();
        }
    }

    public boolean isOutput() {
        return AcceleratorPortBlock.isOutput(getBlockState());
    }

    /** The formed reactor this port belongs to, or null. */
    public @Nullable EventHorizonReactorBlockEntity getReactor() {
        if (controllerPos == null || level == null) {
            return null;
        }
        return level.getBlockEntity(controllerPos) instanceof EventHorizonReactorBlockEntity reactor && reactor.isFormed() ? reactor : null;
    }

    public @Nullable IItemHandler getItemHandler(@Nullable Direction side) {
        EventHorizonReactorBlockEntity reactor = getReactor();
        return reactor != null && !isOutput() ? new SidedInvWrapper(reactor, Direction.UP) : null;
    }

    public @Nullable IFluidHandler getFluidHandler(@Nullable Direction side) {
        EventHorizonReactorBlockEntity reactor = getReactor();
        return reactor != null && !isOutput() ? reactor.getAntimatter().insertOnly() : null;
    }

    public @Nullable IEnergyStorage getEnergyHandler(@Nullable Direction side) {
        EventHorizonReactorBlockEntity reactor = getReactor();
        return reactor != null && isOutput() ? reactor.getEnergyOutput() : null;
    }

    @Override
    public MachineControls getControls() {
        return controls;
    }

    @Override
    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        EventHorizonReactorBlockEntity reactor = getReactor();
        if (reactor == null || !isOutput()) {
            return;
        }
        int budget = Math.min(EventHorizonReactorBlockEntity.MAX_ENERGY_OUTPUT.get(), reactor.getEnergy().getEnergy());
        for (Direction direction : Direction.values()) {
            if (budget <= 0) {
                return;
            }
            BlockPos next = pos.relative(direction);
            if (level.getBlockEntity(next) instanceof HorizonPortBlockEntity || level.getBlockEntity(next) instanceof EventHorizonReactorBlockEntity) {
                continue; // don't feed the reactor its own output
            }
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK, next, direction.getOpposite());
            if (target != null) {
                budget -= Transfer.energy(reactor.getEnergyOutput(), target, budget);
            }
        }
    }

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
