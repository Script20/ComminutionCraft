package com.script.comminutioncraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.script.comminutioncraft.common.cable.CableConnection;
import com.script.comminutioncraft.common.cable.ConduitBlock;
import com.script.comminutioncraft.common.cable.FluidPipeBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Fluid pipes (Fluid Pipe, Plasma Cable, Magnetic Conduit): the orange-flanged plate on their Extract sides, drawn just
 * over the model's own plate (texture {@code block/<pipe>_extract}, the 8x8 plate at (0,0)).
 */
public class FluidPipeRenderer implements BlockEntityRenderer<FluidPipeBlockEntity> {
    private static final float E = 0.004F; // over the model's plate

    @Override
    public void render(FluidPipeBlockEntity pipe, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockState block = pipe.getBlockState();
        TextureAtlasSprite sprite = null;
        for (Direction direction : Direction.values()) {
            if (!pipe.side(direction).isExtract() || block.getValue(ConduitBlock.CONNECTIONS.get(direction)) != CableConnection.MACHINE) {
                continue;
            }
            if (sprite == null) {
                ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block.getBlock());
                sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                        .apply(id.withPath(path -> "block/" + path + "_extract"));
            }
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.mulPose(direction.getRotation()); // the plate is built on the top face
            pose.translate(-0.5F, -0.5F, -0.5F);
            plate(new FluidTankRenderer.Face(buffers.getBuffer(Sheets.cutoutBlockSheet()), pose.last(), sprite, 0xFFFFFFFF, light));
            pose.popPose();
        }
    }

    /** The 8x8x1 plate on the top face (texture: the plate at (0,0), 8 texels square), a hair bigger than the model's. */
    private static void plate(FluidTankRenderer.Face face) {
        float lo = 4 / 16F - E;
        float hi = 12 / 16F + E;
        float bottom = 15 / 16F - E;
        float top = 1 + E;
        float uv = 8 / 16F;
        float rim = 1 / 16F;
        face.quad(false, 0, 1, 0, lo, top, lo, 0, 0, lo, top, hi, 0, uv, hi, top, hi, uv, uv, hi, top, lo, uv, 0);
        face.quad(false, 0, -1, 0, lo, bottom, lo, 0, 0, hi, bottom, lo, uv, 0, hi, bottom, hi, uv, uv, lo, bottom, hi, 0, uv);
        face.quad(false, 0, 0, -1, hi, top, lo, 0, 0, hi, bottom, lo, 0, rim, lo, bottom, lo, uv, rim, lo, top, lo, uv, 0);
        face.quad(false, 0, 0, 1, lo, top, hi, 0, 0, lo, bottom, hi, 0, rim, hi, bottom, hi, uv, rim, hi, top, hi, uv, 0);
        face.quad(false, -1, 0, 0, lo, top, lo, 0, 0, lo, bottom, lo, 0, rim, lo, bottom, hi, uv, rim, lo, top, hi, uv, 0);
        face.quad(false, 1, 0, 0, hi, top, hi, 0, 0, hi, bottom, hi, 0, rim, hi, bottom, lo, uv, rim, hi, top, lo, uv, 0);
    }
}
