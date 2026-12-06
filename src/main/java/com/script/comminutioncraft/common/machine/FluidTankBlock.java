package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/**
 * Fluid Tank block: right-click with a bucket (or any fluid container) to fill or empty it; empty-handed it opens the
 * side config cube (owner, 2026-12-06; the wrench sets faces too). Its window is see-through (the model renders cutout), the contents are drawn by
 * FluidTankRenderer. Comparators read how full it is.
 */
public class FluidTankBlock extends MachineBlock {
    public FluidTankBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected BlockEntityType<? extends FluidTankBlockEntity> getBlockEntityType() {
        return ModBlockEntities.FLUID_TANK.get();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof FluidTankBlockEntity tank
                && FluidUtil.interactWithFluidHandler(player, hand, tank.getTank())) {
            return ItemInteractionResult.SUCCESS;
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /** Empty hand: the side config cube (the Creative Fluid Tank keeps its own GUI). */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof FluidTankBlockEntity tank) || tank instanceof MenuProvider) {
            return super.useWithoutItem(state, level, pos, player, hit);
        }
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) -> new FluidTankMenu(id, tank), getName()),
                    buffer -> buffer.writeUtf(FluidTankMenu.blockName(tank)));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof FluidTankBlockEntity tank ? tank.getComparatorSignal() : 0;
    }
}
