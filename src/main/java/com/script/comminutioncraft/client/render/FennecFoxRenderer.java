package com.script.comminutioncraft.client.render;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.entity.FennecFox;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Draws the Fennec Fox; babies come from the same model (AgeableListModel scales them), sitting from the model too. */
public class FennecFoxRenderer extends MobRenderer<FennecFox, FennecFoxModel> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(ComminutionCraft.id("fennec_fox"), "main");
    private static final ResourceLocation TEXTURE = ComminutionCraft.id("textures/entity/fennec_fox.png");

    public FennecFoxRenderer(EntityRendererProvider.Context context) {
        super(context, new FennecFoxModel(context.bakeLayer(LAYER)), 0.3F);
    }

    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(LAYER, FennecFoxModel::createBodyLayer);
    }

    @Override
    public ResourceLocation getTextureLocation(FennecFox fox) {
        return TEXTURE;
    }
}
