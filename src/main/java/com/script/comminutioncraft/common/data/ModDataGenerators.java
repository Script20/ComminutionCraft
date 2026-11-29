package com.script.comminutioncraft.common.data;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * Registered from the common entrypoint; runs with the "data" run config (./gradlew runData).
 * <p>PORT: worldgen (7), damage type tags (6) and sounds (6) come back with their stages.
 */
public final class ModDataGenerators {
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper files = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> registries = event.getLookupProvider();

        generator.addProvider(event.includeServer(), new ModRecipeProvider(output, registries));
        BlockTagsProvider blockTags = generator.addProvider(event.includeServer(), new ModBlockTagsProvider(output, registries, files));
        generator.addProvider(event.includeServer(), new ModItemTagsProvider(output, registries, blockTags.contentsGetter(), files));
        generator.addProvider(event.includeServer(), new ModFluidTagsProvider(output, registries, files));
        generator.addProvider(event.includeServer(), new ModLootTableProvider(output, registries));
        generator.addProvider(event.includeServer(), new ModDataMapProvider(output, registries));
        generator.addProvider(event.includeServer(), new AdvancementProvider(output, registries, files, List.of(new ModAdvancements())));

        generator.addProvider(event.includeClient(), new ModBlockStateProvider(output, files));
        generator.addProvider(event.includeClient(), new ModItemModelProvider(output, files));
        generator.addProvider(event.includeClient(), new ModLanguageProvider(output));
    }

    private ModDataGenerators() {}
}
