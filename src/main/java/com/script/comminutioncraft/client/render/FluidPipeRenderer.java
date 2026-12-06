package com.script.comminutioncraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.script.comminutioncraft.common.cable.CableConnection;
import com.script.comminutioncraft.common.cable.ConduitBlock;
import com.script.comminutioncraft.common.cable.FluidPipeBlockEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Fluid pipes (Fluid Pipe, Plasma Cable, Magnetic Conduit): the orange-flanged plate on their Extract sides, drawn just
 * over the model's own plate (texture {@code block/<pipe>_extract}, the 8x8 plate at (0,0)).
 */
public class FluidPipeRenderer implements BlockEntityRenderer<FluidPipeBlockEntity, FluidPipeRenderer.State> {
    private static final float E = 0.004F; // over the model's plate

    private final SpriteGetter sprites;

    public FluidPipeRenderer(BlockEntityRendererProvider.Context context) {
        this.sprites = context.sprites();
    }

    public static class State extends BlockEntityRenderState {
        final List<Direction> extract = new ArrayList<>();
        @Nullable SpriteId plate;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(FluidPipeBlockEntity pipe, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(pipe, state, partialTicks, cameraPosition, breakProgress);
        state.extract.clear();
        BlockState block = pipe.getBlockState();
        for (Direction direction : Direction.values()) {
            if (pipe.side(direction).isExtract()
                    && block.getValue(ConduitBlock.CONNECTIONS.get(direction)) == CableConnection.MACHINE) {
                state.extract.add(direction);
            }
        }
        Identifier id = BuiltInRegistries.BLOCK.getKey(block.getBlock());
        state.plate = new SpriteId(TextureAtlas.LOCATION_BLOCKS, id.withPath(path -> "block/" + path + "_extract"));
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (state.extract.isEmpty() || state.plate == null) {
            return;
        }
        TextureAtlasSprite sprite = sprites.get(state.plate);
        int light = state.lightCoords;
        for (Direction direction : state.extract) {
            pose.pushPose();
            pose.translate(0.5F, 0.5F, 0.5F);
            pose.mulPose(direction.getRotation()); // the plate is built on the top face
            pose.translate(-0.5F, -0.5F, -0.5F);
            collector.submitCustomGeometry(pose, Sheets.cutoutBlockSheet(), (p, buffer) ->
                    plate(new FluidTankRenderer.Face(buffer, p, sprite, 0xFFFFFFFF, light)));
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
