package com.script.comminutioncraft.common.data;

import com.script.comminutioncraft.common.registry.ModItems;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

/**
 * Data maps.
 * <p>PORT: the black hole's matter masses (stage 6, ModDataMaps.MATTER_MASS) and Purpleheart stripping (stage 7) come
 * back with their stages (from {@code port/java/.../common/data/ModDataMapProvider.java}).
 */
public class ModDataMapProvider extends DataMapProvider {
    public ModDataMapProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void gather() {
        // Tiny Coal burns 200 ticks = one furnace item (our fuel machines scale it like any fuel)
        builder(NeoForgeDataMaps.FURNACE_FUELS)
                .add(ModItems.TINY_COAL.getId(), new FurnaceFuel(200), false);
    }
}
