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
import org.jetbrains.annotations.Nullable;

/**
 * Creative Energy Battery (creative only, no recipe): endless FE. Every tick it offers up to {@link #PUSH_PER_FACE} FE
 * to the block on each Output face (all of them until the side config says otherwise), and anything can pull as much as
 * it likes there. None faces don't connect. It takes nothing in.
 */
public class CreativeEnergyBatteryBlockEntity extends BlockEntity implements TickingMachine, ControllableMachine {
    public static final ConfigInt PUSH_PER_FACE = MachineConfig.CREATIVE_ENERGY_BATTERY_PUSH_PER_FACE;

    /** Always full, never runs down, accepts nothing. */
    public static final IEnergyStorage ENDLESS = new IEnergyStorage() {
        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            return 0;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            return Math.max(0, toExtract);
        }

        @Override
        public int getEnergyStored() {
            return Integer.MAX_VALUE;
        }

        @Override
        public int getMaxEnergyStored() {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean canExtract() {
            return true;
        }

        @Override
        public boolean canReceive() {
            return false;
        }
    };

    private final MachineControls controls =
            new MachineControls(MachineControls.outputEverywhere(), this::onControlsChanged, MachineControls.OUTPUT_ONLY);

    public CreativeEnergyBatteryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CREATIVE_ENERGY_BATTERY.get(), pos, state);
    }

    @Override
    public MachineControls getControls() {
        return controls;
    }

    private void onControlsChanged() {
        setChanged();
        refreshFaces();
    }

    /** The FE capability on a face: endless on Output faces (and for "no side"), none on None faces. */
    public @Nullable IEnergyStorage getEnergyHandler(@Nullable Direction side) {
        return side == null || sideMode(side) == SideMode.OUTPUT ? ENDLESS : null;
    }

    @Override
    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        for (Direction direction : Direction.values()) {
            if (sideMode(direction) != SideMode.OUTPUT) {
                continue;
            }
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos.relative(direction), direction.getOpposite());
            if (target != null && target != ENDLESS) {
                Transfer.energy(ENDLESS, target, PUSH_PER_FACE.get());
            }
        }
    }

    // ---- Wrench pickup: the item keeps the settings (see WrenchItem) ----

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

    // ---- Saving ----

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
