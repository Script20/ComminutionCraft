package com.script.comminutioncraft.common.data;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.item.tool.ModToolMaterials;
import com.script.comminutioncraft.common.registry.ModItems;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

/** PORT: stone sets and Purpleheart come back with their stage (7e). */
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
        // Tools
        tag(ModToolMaterials.PLATING_REPAIR).add(ModItems.REACTOR_PLATING.get());
        tag(ModToolMaterials.SINGULARITY_REPAIR).add(ModItems.SINGULARITY_SHARD.get());
        tag(ItemTags.PICKAXES).add(ModItems.ORE_HAMMER.get());
        for (ModItems.ToolSet set : List.of(ModItems.REACTOR_PLATING_TOOLS, ModItems.SINGULARITY_TOOLS)) {
            tag(ItemTags.PICKAXES).add(set.pickaxe().get(), set.paxel().get());
            tag(ItemTags.AXES).add(set.axe().get(), set.paxel().get());
            tag(ItemTags.SHOVELS).add(set.shovel().get(), set.paxel().get());
            tag(ItemTags.HOES).add(set.hoe().get(), set.paxel().get());
            tag(ItemTags.SWORDS).add(set.sword().get());
        }
        ModItems.DRILLS.forEach(drill -> {
            tag(ItemTags.PICKAXES).add(drill.get());
            tag(ItemTags.SHOVELS).add(drill.get());
        });
        ModItems.CHAINSAWS.forEach(chainsaw -> tag(ItemTags.AXES).add(chainsaw.get()));
    }
}
