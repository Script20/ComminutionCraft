package com.script.comminutioncraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.machine.FusionReactorBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;

/**
 * Draws a burning Fusion Reactor's core: a glowing ring of tritium-green plasma in the empty block behind the
 * controller, seen through the Reactor Glass. Full bright; it pulses a little.
 */
public class FusionReactorRenderer implements BlockEntityRenderer<FusionReactorBlockEntity> {
    private static final ResourceLocation CORE = ComminutionCraft.id("block/tritium_still");

    @Override
    public void render(FusionReactorBlockEntity reactor, float partialTick, PoseStack poseStack, MultiBufferSource buffers,
                       int light, int overlay) {
        if (!reactor.isBurning() || reactor.getLevel() == null) {
            return;
        }
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(CORE);
        float time = (reactor.getLevel().getGameTime() % 80 + partialTick) / 80;
        float pulse = 0.06F * (float) Math.sin(time * Math.PI * 2);
        BlockPos core = reactor.getCorePos().subtract(reactor.getBlockPos());
        poseStack.pushPose();
        poseStack.translate(core.getX(), core.getY(), core.getZ());
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer buffer = buffers.getBuffer(Sheets.translucentCullBlockSheet());
        // A square ring (four bars) round the middle of the core block, and a dimmer heart.
        float lo = 0.18F - pulse;
        float hi = 0.82F + pulse;
        float w = 0.14F;
        float y0 = 0.44F;
        float y1 = 0.56F;
        box(buffer, pose, sprite, 0xFFFFFFFF, lo, y0, lo, hi, y1, lo + w);
        box(buffer, pose, sprite, 0xFFFFFFFF, lo, y0, hi - w, hi, y1, hi);
        box(buffer, pose, sprite, 0xFFFFFFFF, lo, y0, lo + w, lo + w, y1, hi - w);
        box(buffer, pose, sprite, 0xFFFFFFFF, hi - w, y0, lo + w, hi, y1, hi - w);
        box(buffer, pose, sprite, 0xA0FFFFFF, 0.42F, 0.42F, 0.42F, 0.58F, 0.58F, 0.58F);
        poseStack.popPose();
    }

    /** The core sits next to the controller, so the render box covers the whole reactor (else it's culled early). */
    @Override
    public AABB getRenderBoundingBox(FusionReactorBlockEntity reactor) {
        return new AABB(reactor.getCorePos()).inflate(1.5);
    }

    /** An outward-facing box (all six faces), the sprite stretched over each face. */
    private static void box(VertexConsumer b, PoseStack.Pose pose, TextureAtlasSprite s, int color,
                            float x0, float y0, float z0, float x1, float y1, float z1) {
        quad(b, pose, s, color, 0, 1, 0, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        quad(b, pose, s, color, 0, -1, 0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        quad(b, pose, s, color, 0, 0, -1, x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0);
        quad(b, pose, s, color, 0, 0, 1, x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1);
        quad(b, pose, s, color, -1, 0, 0, x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1);
        quad(b, pose, s, color, 1, 0, 0, x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0);
    }

    private static void quad(VertexConsumer b, PoseStack.Pose pose, TextureAtlasSprite s, int color, float nx, float ny, float nz,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz) {
        vertex(b, pose, s, color, nx, ny, nz, ax, ay, az, 0, 0);
        vertex(b, pose, s, color, nx, ny, nz, bx, by, bz, 0, 1);
        vertex(b, pose, s, color, nx, ny, nz, cx, cy, cz, 1, 1);
        vertex(b, pose, s, color, nx, ny, nz, dx, dy, dz, 1, 0);
    }

    private static void vertex(VertexConsumer b, PoseStack.Pose pose, TextureAtlasSprite s, int color, float nx, float ny, float nz,
                               float x, float y, float z, float u, float v) {
        b.addVertex(pose, x, y, z)
                .setColor(color)
                .setUv(s.getU(u), s.getV(v))
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, nx, ny, nz);
    }
}
