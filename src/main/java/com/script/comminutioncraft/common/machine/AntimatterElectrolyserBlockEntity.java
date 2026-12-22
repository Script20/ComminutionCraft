package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.config.ConfigInt;
import com.script.comminutioncraft.common.config.MachineConfig;
import com.script.comminutioncraft.common.registry.ModBlockEntities;
import com.script.comminutioncraft.common.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.state.BlockState;

/** Tier 5 Electrolyser: the same water and FE per mB of hydrogen, four times as fast, with tanks four times the size. */
public class AntimatterElectrolyserBlockEntity extends ElectrolyserBlockEntity {
    public static final ConfigInt HYDROGEN_PER_TICK = MachineConfig.ANTIMATTER_ELECTROLYSER_HYDROGEN_PER_TICK;

    public AntimatterElectrolyserBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ANTIMATTER_ELECTROLYSER.get(), pos, state,
                MachineConfig.ANTIMATTER_MACHINES_ENERGY_CAPACITY.get(), MachineConfig.ANTIMATTER_MACHINES_MAX_ENERGY_INPUT.get());
    }

    @Override
    protected int hydrogenPerTick() {
        return HYDROGEN_PER_TICK.get();
    }

    @Override
    protected int tankCapacity() {
        return MachineConfig.ANTIMATTER_ELECTROLYSER_TANK_CAPACITY.get();
    }

    @Override
    protected MenuType<FluidMachineMenu> getMenuType() {
        return ModMenus.ANTIMATTER_ELECTROLYSER.get();
    }
}
