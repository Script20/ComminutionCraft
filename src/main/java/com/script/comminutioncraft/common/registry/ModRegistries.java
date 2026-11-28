package com.script.comminutioncraft.common.registry;

import com.script.comminutioncraft.common.network.SetGhostItemPayload;
import com.script.comminutioncraft.common.network.SwitchWrenchModePayload;
import net.neoforged.bus.api.IEventBus;

/**
 * Everything the mod registers on the mod event bus: the deferred registers and the registration events.
 * <p>PORT: fluids, blocks, block entities, entities, sounds, triggers, menus, recipes, creative tab, game tests,
 * capabilities, data maps, chunk tickets, the fox and the woods come back with their stages (full list in
 * {@code port/java/.../common/registry/ModRegistries.java}).
 */
public final class ModRegistries {
    private ModRegistries() {
    }

    public static void register(IEventBus modEventBus) {
        ModItems.ITEMS.register(modEventBus);
        ModDataComponents.DATA_COMPONENTS.register(modEventBus);

        modEventBus.addListener(SwitchWrenchModePayload::register);
        modEventBus.addListener(SetGhostItemPayload::register);
    }
}
