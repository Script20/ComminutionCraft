package com.script.comminutioncraft.client.registry;

import com.script.comminutioncraft.client.ModKeyMappings;
import com.script.comminutioncraft.client.render.FennecFoxRenderer;
import com.script.comminutioncraft.client.render.WoodRenderers;
import com.script.comminutioncraft.common.item.WrenchItem;
import com.script.comminutioncraft.common.registry.ModItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Everything the client registers on the mod event bus: screens, renderers, fluid models, key mappings.
 */
public final class ClientRegistries {
    private ClientRegistries() {
    }

    /** The wrench's model follows its mode (26.1 selects on the component in its item definition). */
    private static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(ModItems.WRENCH.get(), WrenchItem.MODE_PROPERTY,
                (stack, level, entity, seed) -> WrenchItem.getMode(stack).ordinal()));
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModScreens::register);
        modEventBus.addListener(ModRenderers::registerRenderers);
        modEventBus.addListener(ModRenderers::registerClientExtensions);
        modEventBus.addListener(ClientRegistries::setup);
        modEventBus.addListener(ModKeyMappings::register);
        modEventBus.addListener(FennecFoxRenderer::registerLayers);
        WoodRenderers.register(modEventBus); // purpleheart signs
    }
}
