package com.script.comminutioncraft.client.registry;

import com.script.comminutioncraft.client.ModKeyMappings;
import net.neoforged.bus.api.IEventBus;

/**
 * Everything the client registers on the mod event bus: screens, renderers, fluid models, key mappings.
 * <p>PORT: screens (stage 2), renderers + fluid models (stage 3 on), Fennec Fox + wood renderers (stage 7) come back
 * with their stages.
 */
public final class ClientRegistries {
    private ClientRegistries() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(ModKeyMappings::register);
    }
}
