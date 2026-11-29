package com.script.comminutioncraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.cable.CableConnection;
import com.script.comminutioncraft.common.cable.ConduitBlock;
import com.script.comminutioncraft.common.pipe.ItemPipeBlockEntity;
import com.script.comminutioncraft.common.pipe.TravellingItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Item Pipe: the stacks travelling through it (small spinning items, entry face -> middle -> exit face) and the orange
 * plate on its Extract sides (drawn just over the blue Insert plate of the block model).
 */
public class ItemPipeRenderer implements BlockEntityRenderer<ItemPipeBlockEntity> {
    private static final ResourceLocation EXTRACT = ComminutionCraft.id("block/item_pipe_extract");
    /** Small enough to ride inside the 6x6 tube. */
    private static final float ITEM_SCALE = 0.3F;
    private static final float E = 0.004F; // over the model's plate

    @Override
    public void render(ItemPipeBlockEntity pipe, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        ItemRenderer items = Minecraft.getInstance().getItemRenderer();
        float time = pipe.getLevel() == null ? 0 : (pipe.getLevel().getGameTime() % 3600) + partialTick;
        float step = 1.0F / Math.max(1, ItemPipeBlockEntity.TICKS_PER_BLOCK.get());
        int seed = 0;
        for (TravellingItem moving : pipe.items()) {
            float p = Math.min(1, moving.progress() + partialTick * step);
            Direction side = p < 0.5F ? moving.from() : moving.to();
            float out = Math.abs(p - 0.5F);
            item(pose, buffers, items, pipe, moving.stack(), 0.5 + side.getStepX() * out, 0.5 + side.getStepY() * out,
                    0.5 + side.getStepZ() * out, time, seed++, light);
        }
        for (ItemStack stuck : pipe.stuck()) { // a little heap in the core
            double spread = (seed % 3 - 1) * 0.08;
            item(pose, buffers, items, pipe, stuck, 0.5 + spread, 0.45 + (seed / 3) * 0.06, 0.5 - spread, time, seed++, light);
        }

        BlockState block = pipe.getBlockState();
        TextureAtlasSprite sprite = null;
        for (Direction direction : Direction.values()) {
            if (!pipe.side(direction).isExtract() || block.getValue(ConduitBlock.CONNECTIONS.get(direction)) != CableConnection.MACHINE) {
                continue;
            }
            if (sprite == null) {
                sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(EXTRACT);
            }
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.mulPose(direction.getRotation()); // the plate is built on the top face
            pose.translate(-0.5F, -0.5F, -0.5F);
            plate(new FluidTankRenderer.Face(buffers.getBuffer(Sheets.cutoutBlockSheet()), pose.last(), sprite, 0xFFFFFFFF, light));
            pose.popPose();
        }
    }

    private static void item(PoseStack pose, MultiBufferSource buffers, ItemRenderer items, ItemPipeBlockEntity pipe, ItemStack stack,
                             double x, double y, double z, float time, int seed, int light) {
        pose.pushPose();
        pose.translate(x, y - 0.07, z);
        pose.mulPose(Axis.YP.rotationDegrees(time * 4 + seed * 47));
        pose.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
        items.renderStatic(stack, ItemDisplayContext.GROUND, light, OverlayTexture.NO_OVERLAY, pose, buffers, pipe.getLevel(), seed);
        pose.popPose();
    }

    /** The 10x10x1 plate on the top face (texture: the plate at (0,0), 10 texels square), a hair bigger than the model's. */
    private static void plate(FluidTankRenderer.Face face) {
        float lo = 3 / 16F - E;
        float hi = 13 / 16F + E;
        float bottom = 15 / 16F - E;
        float top = 1 + E;
        float uv = 10 / 16F;
        float rim = 1 / 16F;
        face.quad(false, 0, 1, 0, lo, top, lo, 0, 0, lo, top, hi, 0, uv, hi, top, hi, uv, uv, hi, top, lo, uv, 0);
        face.quad(false, 0, -1, 0, lo, bottom, lo, 0, 0, hi, bottom, lo, uv, 0, hi, bottom, hi, uv, uv, lo, bottom, hi, 0, uv);
        face.quad(false, 0, 0, -1, hi, top, lo, 0, 0, hi, bottom, lo, 0, rim, lo, bottom, lo, uv, rim, lo, top, lo, uv, 0);
        face.quad(false, 0, 0, 1, lo, top, hi, 0, 0, lo, bottom, hi, 0, rim, hi, bottom, hi, uv, rim, hi, top, hi, uv, 0);
        face.quad(false, -1, 0, 0, lo, top, lo, 0, 0, lo, bottom, lo, 0, rim, lo, bottom, hi, uv, rim, lo, top, hi, uv, 0);
        face.quad(false, 1, 0, 0, hi, top, hi, 0, 0, hi, bottom, hi, 0, rim, hi, bottom, lo, uv, rim, hi, top, lo, uv, 0);
    }
}
