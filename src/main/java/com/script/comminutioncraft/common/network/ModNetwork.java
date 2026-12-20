package com.script.comminutioncraft.common.network;

import com.script.comminutioncraft.ComminutionCraft;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Registers every packet under the mod's own version, so NeoForge turns away a player whose Comminution Craft doesn't
 * match the server's at join, with both versions on screen, instead of letting them in to crash on a changed menu.
 */
public final class ModNetwork {
    private ModNetwork() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        String version = ModList.get().getModContainerById(ComminutionCraft.MODID).orElseThrow().getModInfo().getVersion().toString();
        PayloadRegistrar registrar = event.registrar(version);
        SwitchWrenchModePayload.register(registrar);
        SwitchDrillModePayload.register(registrar);
        SetGhostItemPayload.register(registrar);
        SetGhostFluidPayload.register(registrar);
    }
}
