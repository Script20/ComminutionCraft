package com.script.comminutioncraft.client.registry;

import com.script.comminutioncraft.client.ModKeyMappings;
import com.script.comminutioncraft.common.item.WrenchItem;
import com.script.comminutioncraft.common.registry.ModItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Everything the client registers on the mod event bus: screens, renderers, fluid models, key mappings.
 * <p>PORT: later stages' renderers (4 on), Fennec Fox + wood renderers (stage 7) come back
 * with their stages.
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
    }
}
