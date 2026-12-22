package com.script.comminutioncraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.script.comminutioncraft.common.machine.CreativeFluidTankBlockEntity;
import com.script.comminutioncraft.common.machine.FluidTankBlockEntity;
import com.script.comminutioncraft.common.machine.MachineBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Draws a Fluid Tank's inside: its own walls facing inwards (the block model is a cube with see-through windows, so
 * without them you'd look straight through the tank), and the contents as a box filling the tank, as high as the
 * window shows it full, using the fluid's own still texture and tint (water is blue, plasma glows). Fluids that give
 * off light are drawn full bright.
 */
public class FluidTankRenderer implements BlockEntityRenderer<FluidTankBlockEntity> {
    static final float WALL = 0.002F;   // inner walls, just inside the block faces
    static final float FLUID = 0.01F;   // the fluid, just inside the walls
    // The window spans texture rows 1-14: an empty tank shows nothing, a full one fills the window.
    static final float WINDOW_BOTTOM = 1F / 16;
    static final float WINDOW_HEIGHT = 14F / 16;

    @Override
    public void render(FluidTankBlockEntity tank, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
                       int light, int overlay) {
        ResourceLocation block = BuiltInRegistries.BLOCK.getKey(tank.getBlockState().getBlock());
        VertexConsumer buffer = buffers.getBuffer(Sheets.translucentCullBlockSheet());
        PoseStack.Pose pose = poseStack.last();
        // Only the Creative Fluid Tank's block model turns, so only its inner walls turn with it.
        float turn = tank instanceof CreativeFluidTankBlockEntity ? 180 - tank.getBlockState().getValue(MachineBlock.FACING).toYRot() : 0;
        poseStack.pushPose();
        poseStack.rotateAround(Axis.YP.rotationDegrees(turn), 0.5F, 0.5F, 0.5F);
        drawWalls(buffer, poseStack.last(), block, light);
        poseStack.popPose();

        FluidStack stack = tank.getTank().getStack();
        if (stack.isEmpty() || tank.getLevel() == null) {
            return;
        }
        FluidState state = stack.getFluid().defaultFluidState();
        IClientFluidTypeExtensions fluid = IClientFluidTypeExtensions.of(state);
        TextureAtlasSprite sprite = sprite(fluid.getStillTexture(state, tank.getLevel(), tank.getBlockPos()));
        int color = fluid.getTintColor(state, tank.getLevel(), tank.getBlockPos()) | 0xFF000000;
        float fill = Math.min(1.0F, (float) stack.getAmount() / tank.getTank().getCapacity());
        boolean glows = stack.getFluidType().getLightLevel(stack) > 0;
        drawFluid(buffer, pose, sprite, color, fill, glows ? LightTexture.FULL_BRIGHT : light);
    }

    /** The block's own side / end textures facing inwards (Fluid Tank, Containment Cell, Creative Fluid Tank). */
    static void drawWalls(VertexConsumer buffer, PoseStack.Pose pose, ResourceLocation block, int light) {
        TextureAtlasSprite side = sprite(block.withPath(p -> "block/" + p + "_side"));
        TextureAtlasSprite end = sprite(block.withPath(p -> "block/" + p + "_top"));
        box(new Face(buffer, pose, end, 0xFFFFFFFF, light), new Face(buffer, pose, side, 0xFFFFFFFF, light),
                WALL, WALL, 1 - WALL, 1 - WALL, 0, true);
    }

    /** The contents, {@code fill} (0-1) of the window high. */
    static void drawFluid(VertexConsumer buffer, PoseStack.Pose pose, TextureAtlasSprite sprite, int color, float fill, int light) {
        if (fill <= 0) {
            return;
        }
        float top = WINDOW_BOTTOM + WINDOW_HEIGHT * fill;
        Face face = new Face(buffer, pose, sprite, color, light);
        box(face, face, FLUID, FLUID, 1 - FLUID, top, 1 - (top - FLUID), false);
    }

    static TextureAtlasSprite sprite(ResourceLocation texture) {
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
    }

    /**
     * A box from (min, bottom, min) to (max, top, max): `ends` on the top and bottom, `sides` round it, faces pointing
     * out (or in, for the walls). The sides show the sprite from `vTop` down, so a part-full box isn't squashed.
     */
    static void box(Face ends, Face sides, float min, float bottom, float max, float top, float vTop, boolean inward) {
        ends.quad(inward, 0, 1, 0, min, top, min, 0, 0, min, top, max, 0, 1, max, top, max, 1, 1, max, top, min, 1, 0);
        ends.quad(inward, 0, -1, 0, min, bottom, min, 0, 0, max, bottom, min, 1, 0, max, bottom, max, 1, 1, min, bottom, max, 0, 1);
        // north (-z), south (+z), west (-x), east (+x)
        sides.quad(inward, 0, 0, -1, max, top, min, 0, vTop, max, bottom, min, 0, 1, min, bottom, min, 1, 1, min, top, min, 1, vTop);
        sides.quad(inward, 0, 0, 1, min, top, max, 0, vTop, min, bottom, max, 0, 1, max, bottom, max, 1, 1, max, top, max, 1, vTop);
        sides.quad(inward, -1, 0, 0, min, top, min, 0, vTop, min, bottom, min, 0, 1, min, bottom, max, 1, 1, min, top, max, 1, vTop);
        sides.quad(inward, 1, 0, 0, max, top, max, 0, vTop, max, bottom, max, 0, 1, max, bottom, min, 1, 1, max, top, min, 1, vTop);
    }

    /** Emits textured quads (four corners as x, y, z, u, v with u/v from 0 to 1 across the sprite). */
    record Face(VertexConsumer buffer, PoseStack.Pose pose, TextureAtlasSprite sprite, int color, int light) {
        void quad(boolean inward, float nx, float ny, float nz,
                  float x0, float y0, float z0, float u0, float v0,
                  float x1, float y1, float z1, float u1, float v1,
                  float x2, float y2, float z2, float u2, float v2,
                  float x3, float y3, float z3, float u3, float v3) {
            if (inward) { // reversed winding faces the other way (back faces are culled)
                vertex(-nx, -ny, -nz, x3, y3, z3, u3, v3);
                vertex(-nx, -ny, -nz, x2, y2, z2, u2, v2);
                vertex(-nx, -ny, -nz, x1, y1, z1, u1, v1);
                vertex(-nx, -ny, -nz, x0, y0, z0, u0, v0);
            } else {
                vertex(nx, ny, nz, x0, y0, z0, u0, v0);
                vertex(nx, ny, nz, x1, y1, z1, u1, v1);
                vertex(nx, ny, nz, x2, y2, z2, u2, v2);
                vertex(nx, ny, nz, x3, y3, z3, u3, v3);
            }
        }

        private void vertex(float nx, float ny, float nz, float x, float y, float z, float u, float v) {
            buffer.addVertex(pose, x, y, z)
                    .setColor(color)
                    .setUv(sprite.getU(u), sprite.getV(v))
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light)
                    .setNormal(pose, nx, ny, nz);
        }
    }
}
