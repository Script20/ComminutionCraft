package com.script.comminutioncraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.script.comminutioncraft.common.entity.BlackHoleEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Draws a {@link BlackHoleEntity}: the same black hole as the Event Horizon Reactor's, without the field. */
public class BlackHoleEntityRenderer extends EntityRenderer<BlackHoleEntity> {
    public BlackHoleEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(BlackHoleEntity entity, Frustum frustum, double x, double y, double z) {
        return true; // the disc reaches well past its little bounding box
    }

    @Override
    public void render(BlackHoleEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        poseStack.pushPose();
        poseStack.translate(0, 0.45F, 0); // the middle of its box
        Vec3 camera = entityRenderDispatcher.camera.getPosition();
        Vec3 at = entity.getPosition(partialTick);
        Vector3f toCamera = new Vector3f((float) (camera.x - at.x), (float) (camera.y - at.y - 0.45), (float) (camera.z - at.z));
        BlackHoleRenderer.drawHole(poseStack, buffers, entityRenderDispatcher.cameraOrientation(), toCamera,
                (entity.tickCount + partialTick) / 20F);
        poseStack.popPose();
        super.render(entity, yaw, partialTick, poseStack, buffers, light);
    }

    /** Not used: the hole draws its own textures. */
    @Override
    public ResourceLocation getTextureLocation(BlackHoleEntity entity) {
        return InventoryMenu.BLOCK_ATLAS;
    }
}
