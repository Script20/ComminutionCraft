package com.script.comminutioncraft;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/**
 * The 1.21.1 port's entrypoint. The 26.1 code waits in {@code port/java} and comes back stage by stage
 * (see the 1.21.1 CLAUDE.md); for now the mod only loads.
 */
@Mod(ComminutionCraft.MOD_ID)
public class ComminutionCraft {
    public static final String MOD_ID = "comminutioncraft";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ComminutionCraft(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("Comminution Craft (1.21.1 port) loading");
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
