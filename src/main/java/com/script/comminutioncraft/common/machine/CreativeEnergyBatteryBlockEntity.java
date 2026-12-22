package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.config.ConfigInt;
import com.script.comminutioncraft.common.config.MachineConfig;
import com.script.comminutioncraft.common.machine.control.ControllableMachine;
import com.script.comminutioncraft.common.machine.control.MachineControls;
import com.script.comminutioncraft.common.machine.control.SideMode;
import com.script.comminutioncraft.common.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandlerUtil;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

/**
 * Creative Energy Battery (creative only, no recipe): endless FE. Every tick it offers up to {@link #PUSH_PER_FACE} FE
 * to the block on each Output face (all of them until the side config says otherwise), and anything can pull as much as
 * it likes there. None faces don't connect. It takes nothing in.
 */
public class CreativeEnergyBatteryBlockEntity extends BlockEntity implements TickingMachine, ControllableMachine {
    public static final ConfigInt PUSH_PER_FACE = MachineConfig.CREATIVE_ENERGY_BATTERY_PUSH_PER_FACE;

    /** Always full, never runs down, accepts nothing. */
    public static final EnergyHandler ENDLESS = new EnergyHandler() {
        @Override
        public long getAmountAsLong() {
            return Integer.MAX_VALUE;
        }

        @Override
        public long getCapacityAsLong() {
            return Integer.MAX_VALUE;
        }

        @Override
        public int insert(int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonNegative(amount);
            return 0;
        }

        @Override
        public int extract(int amount, TransactionContext transaction) {
            TransferPreconditions.checkNonNegative(amount);
            return amount;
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
    public @Nullable EnergyHandler getEnergyHandler(@Nullable Direction side) {
        return side == null || sideMode(side) == SideMode.OUTPUT ? ENDLESS : null;
    }

    @Override
    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        for (Direction direction : Direction.values()) {
            if (sideMode(direction) != SideMode.OUTPUT) {
                continue;
            }
            EnergyHandler target = level.getCapability(Capabilities.Energy.BLOCK, pos.relative(direction), direction.getOpposite());
            if (target != null && target != ENDLESS) {
                EnergyHandlerUtil.move(ENDLESS, target, PUSH_PER_FACE.get(), null);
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
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        controls.loadFrom(components);
    }

    // ---- Saving ----

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        controls.load(input);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        controls.save(output);
    }
}
