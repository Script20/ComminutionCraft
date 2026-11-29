package com.script.comminutioncraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.script.comminutioncraft.common.storage.SoarynChestBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/**
 * The Soaryn Chest as an item: the chest drawn by its block entity renderer, like a vanilla chest item (26.1: the
 * {@code ChestSpecialRenderer} in its item model; 1.21.1's built-in renderer only knows vanilla's chests).
 */
public class SoarynChestItemRenderer extends BlockEntityWithoutLevelRenderer {
    public static final IClientItemExtensions EXTENSION = new IClientItemExtensions() {
        private SoarynChestItemRenderer renderer;

        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (renderer == null) {
                renderer = new SoarynChestItemRenderer();
            }
            return renderer;
        }
    };

    private SoarynChestBlockEntity chest;

    private SoarynChestItemRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers,
                             int light, int overlay) {
        if (chest == null) {
            chest = new SoarynChestBlockEntity(BlockPos.ZERO, com.script.comminutioncraft.common.registry.ModBlocks.SOARYN_CHEST.get().defaultBlockState());
        }
        Minecraft.getInstance().getBlockEntityRenderDispatcher().renderItem(chest, poseStack, buffers, light, overlay);
    }
}
