package com.script.comminutioncraft.client.render;

import com.script.comminutioncraft.common.registry.ModBlocks;
import net.minecraft.client.renderer.Sheets;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client side of the Purpleheart wood: the sign sprites ({@code textures/entity/signs/purpleheart.png} and
 * {@code .../hanging/purpleheart.png}; vanilla's sign renderers and model layers cover every registered wood type).
 * The boats need nothing here: they're a vanilla boat type (see ModBoats), so vanilla's boat renderer draws them.
 */
public final class WoodRenderers {
    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(WoodRenderers::clientSetup);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> Sheets.addWoodType(ModBlocks.PURPLEHEART.woodType));
    }

    private WoodRenderers() {}
}
