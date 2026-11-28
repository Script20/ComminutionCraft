package com.script.comminutioncraft.common.data;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.registry.ModItems;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

/** PORT: stone sets, Purpleheart and the tools' tags come back with their stages. */
public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                               CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, @Nullable ExistingFileHelper files) {
        super(output, lookupProvider, blockTags, ComminutionCraft.MODID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        for (ProcessedMetal metal : ProcessedMetal.ALL) {
            tag(metal.dustTag()).add(metal.granulated().get());
            tag(ProcessedMetal.commonItemTag("dusts")).addTag(metal.dustTag());
        }
        // Lets other mods' wrench-aware blocks recognise ours.
        tag(Tags.Items.TOOLS_WRENCH).add(ModItems.WRENCH.get());
        // Other mods' recipes that take "a basic circuit" accept ours.
        tag(ProcessedMetal.commonItemTag("circuits/basic")).add(ModItems.ELECTRONIC_CIRCUIT.get());
        tag(ProcessedMetal.commonItemTag("circuits/advanced")).add(ModItems.PLASMA_CIRCUIT.get());
        tag(ProcessedMetal.commonItemTag("circuits/elite")).add(ModItems.FUSION_CIRCUIT.get());
        tag(ProcessedMetal.commonItemTag("circuits/ultimate")).add(ModItems.ANTIMATTER_CIRCUIT.get());
        tag(ProcessedMetal.commonItemTag("circuits/singularity")).add(ModItems.SINGULARITY_CIRCUIT.get());
    }
}
