package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Creative Energy Battery: a machine block whose whole GUI is its side config (owner, 2026-12-22). */
public class CreativeEnergyBatteryBlock extends MachineBlock {
    public CreativeEnergyBatteryBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected BlockEntityType<CreativeEnergyBatteryBlockEntity> getBlockEntityType() {
        return ModBlockEntities.CREATIVE_ENERGY_BATTERY.get();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof CreativeEnergyBatteryBlockEntity battery) {
            SideConfigMenu.open(player, battery);
        }
        return InteractionResult.SUCCESS;
    }
}
