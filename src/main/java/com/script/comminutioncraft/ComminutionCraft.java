package com.script.comminutioncraft;

import com.script.comminutioncraft.common.config.ComminutionConfig;
import com.script.comminutioncraft.common.config.MachineConfig;
import com.script.comminutioncraft.common.data.ModDataGenerators;
import com.script.comminutioncraft.common.registry.ModRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(ComminutionCraft.MODID)
public class ComminutionCraft {
    public static final String MODID = "comminutioncraft";

    public ComminutionCraft(IEventBus modEventBus, ModContainer modContainer) {
        // Blocks, items, block entities, capabilities... (see ModRegistries / ModCapabilities)
        ModRegistries.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.COMMON, ComminutionConfig.SPEC);
        // Balance numbers: per world, synced to players (see MachineConfig)
        modContainer.registerConfig(ModConfig.Type.SERVER, MachineConfig.SPEC);

        // Data generation (./gradlew runData). 1.21.1's data run fires GatherDataEvent once, for client and server data.
        modEventBus.addListener(ModDataGenerators::gatherData);

        // PORT: game-bus listeners come back with their stages (guide book 8, ore hammer + area breaker 7).
        // RecipeSync is gone: 1.21.1 still sends recipes to clients itself.
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
