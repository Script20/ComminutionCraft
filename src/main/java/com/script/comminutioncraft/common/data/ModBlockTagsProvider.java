package com.script.comminutioncraft.common.data;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.registry.ModBlocks;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

/** PORT: the later stages' blocks, stone sets, Purpleheart and the tool mineable tags come back with their stages. */
public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper files) {
        super(output, lookupProvider, ComminutionCraft.MODID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.COAL_GRANULATOR.get())
                .add(ModBlocks.COAL_SMELTER.get())
                .add(ModBlocks.ELECTRIC_GRANULATOR.get())
                .add(ModBlocks.ELECTRIC_SMELTER.get())
                .add(ModBlocks.ELECTRIC_GENERATOR.get())
                .add(ModBlocks.ENERGY_BATTERY.get())
                .add(ModBlocks.ENERGY_CABLE.get());
    }
}
