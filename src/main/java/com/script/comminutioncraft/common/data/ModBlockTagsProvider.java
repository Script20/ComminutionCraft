package com.script.comminutioncraft.common.data;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.item.tool.ModToolMaterials;
import com.script.comminutioncraft.common.registry.ModBlocks;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

/** PORT: the later stages' blocks, stone sets and Purpleheart come back with their stages. */
public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper files) {
        super(output, lookupProvider, ComminutionCraft.MODID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Tools: a drill mines like a pickaxe and a shovel, a chainsaw like an axe (and leaves), a paxel like all four
        tag(ModToolMaterials.MINEABLE_DRILL).addTag(BlockTags.MINEABLE_WITH_PICKAXE).addTag(BlockTags.MINEABLE_WITH_SHOVEL);
        tag(ModToolMaterials.MINEABLE_CHAINSAW).addTag(BlockTags.MINEABLE_WITH_AXE).addTag(BlockTags.LEAVES);
        tag(ModToolMaterials.MINEABLE_PAXEL).addTag(BlockTags.MINEABLE_WITH_PICKAXE).addTag(BlockTags.MINEABLE_WITH_AXE)
                .addTag(BlockTags.MINEABLE_WITH_SHOVEL).addTag(BlockTags.MINEABLE_WITH_HOE);
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.SOARYN_CHEST.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.COAL_GRANULATOR.get())
                .add(ModBlocks.COAL_SMELTER.get())
                .add(ModBlocks.ELECTRIC_GRANULATOR.get())
                .add(ModBlocks.ELECTRIC_SMELTER.get())
                .add(ModBlocks.ELECTRIC_GENERATOR.get())
                .add(ModBlocks.ENERGY_BATTERY.get())
                .add(ModBlocks.ENERGY_CABLE.get())
                .add(ModBlocks.PLASMA_GENERATOR.get())
                .add(ModBlocks.ATMOSPHERIC_WATER_GENERATOR.get())
                .add(ModBlocks.ELECTROLYSER.get())
                .add(ModBlocks.MHD_GENERATOR.get())
                .add(ModBlocks.PLASMA_GRANULATOR.get())
                .add(ModBlocks.PLASMA_SMELTER.get())
                .add(ModBlocks.CIRCUIT_ASSEMBLER.get())
                .add(ModBlocks.ORE_WASHER.get())
                .add(ModBlocks.PLASMA_ENERGY_BATTERY.get())
                .add(ModBlocks.PLASMA_CABLE.get())
                .add(ModBlocks.FLUID_PIPE.get())
                .add(ModBlocks.FLUID_TANK.get())
                .add(ModBlocks.ISOTOPE_SEPARATOR.get())
                .add(ModBlocks.TRITIUM_BREEDER.get())
                .add(ModBlocks.PELLET_PRESS.get())
                .add(ModBlocks.ORE_PURIFIER.get())
                .add(ModBlocks.REACTOR_CASING.get())
                .add(ModBlocks.REACTOR_GLASS.get())
                .add(ModBlocks.REACTOR_PORT.get())
                .add(ModBlocks.REACTOR_CONTROLLER.get())
                .add(ModBlocks.FUSION_CABLE.get())
                .add(ModBlocks.FUSION_ENERGY_BATTERY.get())
                .add(ModBlocks.CONTAINMENT_CELL.get())
                .add(ModBlocks.MAGNETIC_CONDUIT.get())
                .add(ModBlocks.ACCELERATOR_SEGMENT.get())
                .add(ModBlocks.ACCELERATOR_PORT.get())
                .add(ModBlocks.ACCELERATOR_CONTROLLER.get())
                .add(ModBlocks.ANTIMATTER_GRANULATOR.get())
                .add(ModBlocks.ANTIMATTER_SMELTER.get())
                .add(ModBlocks.FROTH_FLOTATION_CELL.get())
                .add(ModBlocks.ANTIMATTER_WASHER.get())
                .add(ModBlocks.ANTIMATTER_PURIFIER.get())
                .add(ModBlocks.ANNIHILATION_GENERATOR.get())
                .add(ModBlocks.ANTIMATTER_CABLE.get())
                .add(ModBlocks.ANTIMATTER_ENERGY_BATTERY.get())
                .add(ModBlocks.CONTAINMENT_FRAME.get())
                .add(ModBlocks.HORIZON_CONTROLLER.get())
                .add(ModBlocks.HORIZON_PORT.get())
                .add(ModBlocks.SINGULARITY_PROCESSOR.get())
                .add(ModBlocks.SINGULARITY_CABLE.get())
                .add(ModBlocks.SINGULARITY_ENERGY_BATTERY.get())
                .add(ModBlocks.ELECTRIC_ORE_MINER.get())
                .add(ModBlocks.PLASMA_ORE_MINER.get())
                .add(ModBlocks.FUSION_ORE_MINER.get())
                .add(ModBlocks.ANTIMATTER_ORE_MINER.get())
                .add(ModBlocks.SINGULARITY_ORE_MINER.get())
                .add(ModBlocks.ELECTRIC_SMELTING_FACTORY.get())
                .add(ModBlocks.PLASMA_GRANULATING_FACTORY.get())
                .add(ModBlocks.PLASMA_SMELTING_FACTORY.get())
                .add(ModBlocks.PURIFYING_FACTORY.get())
                .add(ModBlocks.ANTIMATTER_WASHING_FACTORY.get())
                .add(ModBlocks.ANTIMATTER_PURIFYING_FACTORY.get())
                .add(ModBlocks.ANTIMATTER_GRANULATING_FACTORY.get())
                .add(ModBlocks.ANTIMATTER_SMELTING_FACTORY.get())
                .add(ModBlocks.ITEM_PIPE.get())
                .add(ModBlocks.FUSION_ITEM_PIPE.get())
                .add(ModBlocks.CREATIVE_ENERGY_BATTERY.get())
                .add(ModBlocks.CREATIVE_FLUID_TANK.get())
                .add(ModBlocks.CREATIVE_CHEST.get());
    }
}
