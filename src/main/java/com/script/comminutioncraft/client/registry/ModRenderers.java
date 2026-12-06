package com.script.comminutioncraft.client.registry;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.client.render.BlackHoleEntityRenderer;
import com.script.comminutioncraft.client.render.BlackHoleRenderer;
import com.script.comminutioncraft.client.render.FennecFoxRenderer;
import com.script.comminutioncraft.client.render.FluidPipeRenderer;
import com.script.comminutioncraft.client.render.FluidTankRenderer;
import com.script.comminutioncraft.client.render.FusionReactorRenderer;
import com.script.comminutioncraft.client.render.ItemPipeRenderer;
import com.script.comminutioncraft.client.render.SoarynChestItemRenderer;
import com.script.comminutioncraft.client.render.TankItemRenderer;
import com.script.comminutioncraft.common.machine.ContainmentCellBlockEntity;
import com.script.comminutioncraft.common.registry.ModBlockEntities;
import com.script.comminutioncraft.common.registry.ModEntities;
import com.script.comminutioncraft.common.registry.ModFluids;
import com.script.comminutioncraft.common.registry.ModItems;
import java.util.function.Supplier;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.fluids.FluidType;

/**
 * Everything drawn by our own code: block entity renderers, entity renderers, our fluids' textures and the special item
 * renderers. (The 3D multiblock view in JEI and the guide book draws itself: {@code MultiblockView.render}.)
 */
public final class ModRenderers {
    private ModRenderers() {
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // tanks draw their inner walls and contents
        event.registerBlockEntityRenderer(ModBlockEntities.FLUID_TANK.get(), context -> new FluidTankRenderer());
        event.registerBlockEntityRenderer(ModBlockEntities.CONTAINMENT_CELL.get(), context -> new FluidTankRenderer());
        event.registerBlockEntityRenderer(ModBlockEntities.CREATIVE_FLUID_TANK.get(), context -> new FluidTankRenderer());
        // items on their way through Item Pipes, and the Extract plates
        event.registerBlockEntityRenderer(ModBlockEntities.ITEM_PIPE.get(), context -> new ItemPipeRenderer());
        // Extract plates on fluid pipes
        event.registerBlockEntityRenderer(ModBlockEntities.FLUID_PIPE.get(), context -> new FluidPipeRenderer());
        // the Soaryn Chest is a vanilla chest to look at
        event.registerBlockEntityRenderer(ModBlockEntities.SOARYN_CHEST.get(), ChestRenderer::new);
        // the Event Horizon Reactor's black hole and field; the summonable black hole
        event.registerBlockEntityRenderer(ModBlockEntities.EVENT_HORIZON_REACTOR.get(), context -> new BlackHoleRenderer());
        event.registerEntityRenderer(ModEntities.BLACK_HOLE.get(), BlackHoleEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.FENNEC_FOX.get(), FennecFoxRenderer::new);
        // a burning Fusion Reactor's glowing core
        event.registerBlockEntityRenderer(ModBlockEntities.FUSION_REACTOR.get(), context -> new FusionReactorRenderer());
    }

    /**
     * Our fluids' textures (they have no world blocks, but tanks, GUIs and JEI draw them), and the tank items, which draw
     * the fluid they hold (wrench pickup). 26.1 does these with fluid models and a special item model renderer.
     */
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        fluid(event, "plasma", ModFluids.PLASMA_TYPE);
        fluid(event, "hydrogen", ModFluids.HYDROGEN_TYPE);
        fluid(event, "oxygen", ModFluids.OXYGEN_TYPE);
        fluid(event, "deuterium", ModFluids.DEUTERIUM_TYPE);
        fluid(event, "tritium", ModFluids.TRITIUM_TYPE);
        fluid(event, "antimatter", ModFluids.ANTIMATTER_TYPE);
        event.registerItem(TankItemRenderer.fluidTank(), ModItems.FLUID_TANK.get());
        event.registerItem(SoarynChestItemRenderer.EXTENSION, ModItems.SOARYN_CHEST.get());
        event.registerItem(TankItemRenderer.extension(ContainmentCellBlockEntity.CAPACITY::get), ModItems.CONTAINMENT_CELL.get());
    }

    private static void fluid(RegisterClientExtensionsEvent event, String name, Supplier<FluidType> type) {
        ResourceLocation still = ComminutionCraft.id("block/" + name + "_still");
        ResourceLocation flowing = ComminutionCraft.id("block/" + name + "_flow");
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return still;
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return flowing;
            }
        }, type.get());
    }
}
