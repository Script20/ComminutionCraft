package com.script.comminutioncraft.common.data;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.block.StoneSet;
import com.script.comminutioncraft.common.machine.Factories;
import com.script.comminutioncraft.common.recipe.AssemblingRecipe;
import com.script.comminutioncraft.common.recipe.DrillBitRecipe;
import com.script.comminutioncraft.common.recipe.FlotationRecipe;
import com.script.comminutioncraft.common.recipe.GranulatingRecipe;
import com.script.comminutioncraft.common.recipe.PressingRecipe;
import com.script.comminutioncraft.common.recipe.PurifyingRecipe;
import com.script.comminutioncraft.common.recipe.SingularityRecipe;
import com.script.comminutioncraft.common.recipe.TagBlastingRecipe;
import com.script.comminutioncraft.common.recipe.TagResult;
import com.script.comminutioncraft.common.recipe.TagSmeltingRecipe;
import com.script.comminutioncraft.common.recipe.ToolUpgradeRecipe;
import com.script.comminutioncraft.common.recipe.WashingRecipe;
import com.script.comminutioncraft.common.registry.ModBlocks;
import com.script.comminutioncraft.common.registry.ModItems;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.data.recipes.SpecialRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.neoforged.neoforge.common.conditions.AndCondition;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.NotCondition;
import net.neoforged.neoforge.common.conditions.TagEmptyCondition;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Crafting, machine and smelting recipes.
 */
public class ModRecipeProvider extends RecipeProvider {
    private static final int SMELTING_TIME = 200;
    private static final int BLASTING_TIME = 100;

    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    /** Chance per operation of the Ore Purifier's by-product. */
    private static final float BYPRODUCT_CHANCE = 0.2F;
    private static final int RAW_PER_BLOCK = 9;

    /**
     * Washed -> purified ore, sometimes with 1 purified ore of the by-product metal (owner, 2026-11-18: purified ore, not
     * nuggets). A by-product from another mod only counts when that mod is installed; without it the recipe gives a
     * vanilla metal's purified ore instead (Purified Gold with iron, Purified Iron otherwise). Exactly one version loads.
     */
    private void purifying(RecipeOutput out, ProcessedMetal metal) {
        ProcessedMetal partner = ProcessedMetal.byName(metal.byproduct());
        ItemStack result = new ItemStack(metal.purified().get());
        Ingredient washed = Ingredient.of(metal.washed().get());
        ItemStack partnerByproduct = new ItemStack(partner.purified().get());
        if (!partner.fromOtherMods()) {
            out.accept(key("purifying/" + metal.name()), new PurifyingRecipe(washed, result, partnerByproduct, BYPRODUCT_CHANCE), null);
            return;
        }
        ICondition partnerAvailable = new AndCondition(List.of(
                new NotCondition(new TagEmptyCondition(partner.rawTag())),
                new NotCondition(new TagEmptyCondition(partner.ingotTag()))));
        out.withConditions(partnerAvailable).accept(key("purifying/" + metal.name()),
                new PurifyingRecipe(washed, result, partnerByproduct, BYPRODUCT_CHANCE), null);
        ItemStack fallback = new ItemStack(ProcessedMetal.byName(metal.name().equals("iron") ? "gold" : "iron").purified().get());
        out.withConditions(new NotCondition(partnerAvailable)).accept(key("purifying/" + metal.name() + "_without_" + partner.name()),
                new PurifyingRecipe(washed, result, fallback, BYPRODUCT_CHANCE), null);
    }

    private static void factoryKit(RecipeOutput output, Item kit, Item circuit, ItemLike core) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, kit)
                .pattern("GCG")
                .pattern("SBS")
                .pattern("GCG")
                .define('G', ProcessedMetal.commonItemTag("ingots/gold"))
                .define('C', circuit)
                .define('S', ModItems.SPEED_UPGRADE.get())
                .define('B', core)
                .unlockedBy("has_circuit", has(circuit))
                .save(output, key(BuiltInRegistries.ITEM.getKey(kit).getPath()));
    }

    /** A block of raw ore wherever raw ore goes: nine times the result, for nine times the time, FE and fluids. */
    private static void rawBlock(RecipeOutput out, ProcessedMetal metal) {
        Ingredient block = Ingredient.of(metal.rawBlockTag());
        String name = "raw_" + metal.name() + "_block";
        out.accept(key("granulating/" + name),
                new GranulatingRecipe(block, new ItemStack(metal.granulated().get(), 2 * RAW_PER_BLOCK), 1, RAW_PER_BLOCK), null);
        out.accept(key("washing/" + name),
                new WashingRecipe(block, new ItemStack(metal.washed().get(), 3 * RAW_PER_BLOCK), RAW_PER_BLOCK), null);
        out.accept(key("flotation/" + name),
                new FlotationRecipe(block, new ItemStack(metal.concentrate().get(), 4 * RAW_PER_BLOCK), RAW_PER_BLOCK), null);
        out.accept(key("singularity/" + name),
                new SingularityRecipe(block, new TagResult(metal.ingotTag(), 5 * RAW_PER_BLOCK), singularityByproducts(), RAW_PER_BLOCK), null);
    }

    /** The Singularity Processor's rare by-products (each rolled on its own chance per operation). */
    private static List<SingularityRecipe.Byproduct> singularityByproducts() {
        return List.of(
                new SingularityRecipe.Byproduct(new ItemStack(Items.DIAMOND), 0.03F),
                new SingularityRecipe.Byproduct(new ItemStack(Items.EMERALD), 0.02F),
                new SingularityRecipe.Byproduct(new ItemStack(ModItems.SINGULARITY_SHARD.get()), 0.02F),
                new SingularityRecipe.Byproduct(new ItemStack(Items.NETHERITE_SCRAP), 0.005F),
                new SingularityRecipe.Byproduct(new ItemStack(Items.NETHER_STAR), 0.0005F));
    }

    /** {@code PAP / DMD / PAP}: plating, Antimatter Circuits, diamonds round the machine it upgrades. */
    private static void antimatterMachine(RecipeOutput output, Item result, Item base) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                .pattern("PAP")
                .pattern("DMD")
                .pattern("PAP")
                .define('P', ModItems.REACTOR_PLATING.get())
                .define('A', ModItems.ANTIMATTER_CIRCUIT.get())
                .define('D', ProcessedMetal.commonItemTag("gems/diamond"))
                .define('M', base)
                .unlockedBy("has_antimatter_circuit", has(ModItems.ANTIMATTER_CIRCUIT.get()))
                .save(output, key(BuiltInRegistries.ITEM.getKey(result).getPath()));
    }

    @Override
    protected void buildRecipes(RecipeOutput plainOutput) {
        RecipeOutput output = new MachineRecipeOutput(plainOutput); // recipes with a machine in them give its upgrade cards back
        for (ProcessedMetal metal : ProcessedMetal.ALL) {
            // Other mods' metals: only load when some mod provides both the raw ore and the ingot.
            RecipeOutput out = metal.fromOtherMods()
                    ? output.withConditions(
                            new NotCondition(new TagEmptyCondition(metal.rawTag())),
                            new NotCondition(new TagEmptyCondition(metal.ingotTag())))
                    : output;

            // raw ore -> 2 granulated ore
            out.accept(key("granulating/raw_" + metal.name()),
                    new GranulatingRecipe(Ingredient.of(metal.rawTag()), new ItemStack(metal.granulated().get(), 2)),
                    null);
            // washed ore -> 1 granulated ore, Electric and Plasma Granulators only (tier 2+); purified ore the same
            // raw ore or ore block -> 3 washed ore (Ore Washer); ore blocks only count when some mod has them
            out.accept(key("washing/raw_" + metal.name()),
                    new WashingRecipe(Ingredient.of(metal.rawTag()), new ItemStack(metal.washed().get(), 3)),
                    null);
            out.withConditions(new NotCondition(new TagEmptyCondition(metal.oreTag()))).accept(key("washing/ore_" + metal.name()),
                    new WashingRecipe(Ingredient.of(metal.oreTag()), new ItemStack(metal.washed().get(), 3)),
                    null);
            purifying(out, metal);
            // tier 5, the 4x step: raw ore or ore block -> 4 Ore Concentrate (Froth Flotation Cell); 1 concentrate -> 1 washed (Ore Washer)
            out.accept(key("flotation/raw_" + metal.name()),
                    new FlotationRecipe(Ingredient.of(metal.rawTag()), new ItemStack(metal.concentrate().get(), 4)),
                    null);
            out.withConditions(new NotCondition(new TagEmptyCondition(metal.oreTag()))).accept(key("flotation/ore_" + metal.name()),
                    new FlotationRecipe(Ingredient.of(metal.oreTag()), new ItemStack(metal.concentrate().get(), 4)),
                    null);
            out.accept(key("washing/concentrate_" + metal.name()),
                    new WashingRecipe(Ingredient.of(metal.concentrate().get()), new ItemStack(metal.washed().get())),
                    null);
            // tier 6, the 5x step: raw ore or ore block -> 5 ingots (Singularity Processor), with rare by-products
            out.accept(key("singularity/raw_" + metal.name()),
                    new SingularityRecipe(Ingredient.of(metal.rawTag()), new TagResult(metal.ingotTag(), 5), singularityByproducts()),
                    null);
            out.withConditions(new NotCondition(new TagEmptyCondition(metal.oreTag()))).accept(key("singularity/ore_" + metal.name()),
                    new SingularityRecipe(Ingredient.of(metal.oreTag()), new TagResult(metal.ingotTag(), 5), singularityByproducts()),
                    null);
            out.accept(key("granulating/washed_" + metal.name()),
                    new GranulatingRecipe(Ingredient.of(metal.washed().get()), new ItemStack(metal.granulated().get()), 2, 1),
                    null);
            out.accept(key("granulating/purified_" + metal.name()),
                    new GranulatingRecipe(Ingredient.of(metal.purified().get()), new ItemStack(metal.granulated().get()), 2, 1),
                    null);
            rawBlock(out.withConditions(new NotCondition(new TagEmptyCondition(metal.rawBlockTag()))), metal);

            // granulated ore -> ingot (vanilla furnace, Coal/Electric Smelter, blast furnace)
            Ingredient granulated = Ingredient.of(metal.granulated().get());
            ResourceLocation smeltingKey = key("smelting/" + metal.name() + "_ingot_from_granulated");
            ResourceLocation blastingKey = key("blasting/" + metal.name() + "_ingot_from_granulated");
            if (metal.fromOtherMods()) {
                TagResult ingot = new TagResult(metal.ingotTag(), 1);
                out.accept(smeltingKey, new TagSmeltingRecipe("", CookingBookCategory.MISC, granulated, ingot, metal.experience(), SMELTING_TIME), null);
                out.accept(blastingKey, new TagBlastingRecipe("", CookingBookCategory.MISC, granulated, ingot, metal.experience(), BLASTING_TIME), null);
            } else {
                ItemStack ingot = new ItemStack(metal.ingot());
                out.accept(smeltingKey, new SmeltingRecipe("", CookingBookCategory.MISC, granulated, ingot, metal.experience(), SMELTING_TIME), null);
                out.accept(blastingKey, new BlastingRecipe("", CookingBookCategory.MISC, granulated, ingot.copy(), metal.experience(), BLASTING_TIME), null);
            }
        }

        // ---- Tier 1 ----

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COAL_GRANULATOR.get())
                .pattern("FIF")
                .pattern("CXC")
                .pattern("CCC")
                .define('F', Items.FLINT)
                .define('I', ProcessedMetal.commonItemTag("ingots/iron"))
                .define('C', ProcessedMetal.commonItemTag("cobblestones"))
                .define('X', Items.FURNACE)
                .unlockedBy("has_furnace", has(Items.FURNACE))
                .save(output, key("coal_granulator"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COAL_SMELTER.get())
                .pattern("BBB")
                .pattern("BXB")
                .pattern("CCC")
                .define('B', Items.BRICK)
                .define('C', ProcessedMetal.commonItemTag("cobblestones"))
                .define('X', Items.FURNACE)
                .unlockedBy("has_furnace", has(Items.FURNACE))
                .save(output, key("coal_smelter"));

        // ---- Tier 2 ----

        // The Electronic Circuit unlocks tier 2: every electric block except the cable needs one.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ELECTRONIC_CIRCUIT.get())
                .pattern(" R ")
                .pattern("CCC")
                .pattern(" R ")
                .define('R', ProcessedMetal.commonItemTag("dusts/redstone"))
                .define('C', ProcessedMetal.commonItemTag("ingots/copper"))
                .unlockedBy("has_redstone", has(Items.REDSTONE))
                .save(output, key("electronic_circuit"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ELECTRIC_GENERATOR.get())
                .pattern("IEI")
                .pattern("IFI")
                .pattern("CRC")
                .define('I', ProcessedMetal.commonItemTag("ingots/iron"))
                .define('F', Items.FURNACE)
                .define('C', ProcessedMetal.commonItemTag("ingots/copper"))
                .define('E', ModItems.ELECTRONIC_CIRCUIT.get())
                .define('R', ProcessedMetal.commonItemTag("dusts/redstone"))
                .unlockedBy("has_electronic_circuit", has(ModItems.ELECTRONIC_CIRCUIT.get()))
                .save(output, key("electric_generator"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ENERGY_BATTERY.get())
                .pattern("IRI")
                .pattern("CEC")
                .pattern("IRI")
                .define('I', ProcessedMetal.commonItemTag("ingots/iron"))
                .define('R', ProcessedMetal.commonItemTag("storage_blocks/redstone"))
                .define('C', ProcessedMetal.commonItemTag("ingots/copper"))
                .define('E', ModItems.ELECTRONIC_CIRCUIT.get())
                .unlockedBy("has_electronic_circuit", has(ModItems.ELECTRONIC_CIRCUIT.get()))
                .save(output, key("energy_battery"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ENERGY_CABLE.get(), 8)
                .pattern("CCC")
                .pattern("RRR")
                .pattern("CCC")
                .define('C', ProcessedMetal.commonItemTag("ingots/copper"))
                .define('R', ProcessedMetal.commonItemTag("dusts/redstone"))
                .unlockedBy("has_redstone", has(Items.REDSTONE))
                .save(output, key("energy_cable"));

        // Electric machines are upgrades of the coal ones
        electricMachine(output, ModItems.ELECTRIC_GRANULATOR.get(), ModItems.COAL_GRANULATOR.get(), "has_coal_granulator");
        electricMachine(output, ModItems.ELECTRIC_SMELTER.get(), ModItems.COAL_SMELTER.get(), "has_coal_smelter");

        // ---- Tier 3 ----

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLASMA_GENERATOR.get())
                .pattern("IGI")
                .pattern("EXE")
                .pattern("ICI")
                .define('I', ProcessedMetal.commonItemTag("ingots/iron"))
                .define('G', ProcessedMetal.commonItemTag("glass_blocks"))
                .define('E', ModItems.ELECTRONIC_CIRCUIT.get())
                .define('X', ModItems.ELECTRIC_GENERATOR.get())
                .define('C', ProcessedMetal.commonItemTag("ingots/copper"))
                .unlockedBy("has_electric_generator", has(ModItems.ELECTRIC_GENERATOR.get()))
                .save(output, key("plasma_generator"));

        // The power chain. Everything up to the plasma is buildable with Electronic Circuits (an Electric Generator
        // powers it at first); the MHD Generator, which pays it back, needs Plasma Circuits.
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ATMOSPHERIC_WATER_GENERATOR.get())
                .pattern("IGI")
                .pattern("EBE")
                .pattern("ICI")
                .define('I', ProcessedMetal.commonItemTag("ingots/iron"))
                .define('G', ProcessedMetal.commonItemTag("glass_blocks"))
                .define('E', ModItems.ELECTRONIC_CIRCUIT.get())
                .define('B', Items.BUCKET)
                .define('C', ProcessedMetal.commonItemTag("ingots/copper"))
                .unlockedBy("has_electronic_circuit", has(ModItems.ELECTRONIC_CIRCUIT.get()))
                .save(output, key("atmospheric_water_generator"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ELECTROLYSER.get())
                .pattern("IEI")
                .pattern("CWC")
                .pattern("IGI")
                .define('I', ProcessedMetal.commonItemTag("ingots/iron"))
                .define('E', ModItems.ELECTRONIC_CIRCUIT.get())
                .define('C', ProcessedMetal.commonItemTag("ingots/copper"))
                .define('W', Items.WATER_BUCKET)
                .define('G', ProcessedMetal.commonItemTag("glass_blocks"))
                .unlockedBy("has_electronic_circuit", has(ModItems.ELECTRONIC_CIRCUIT.get()))
                .save(output, key("electrolyser"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MHD_GENERATOR.get())
                .pattern("IPI")
                .pattern("CXC")
                .pattern("IPI")
                .define('I', ProcessedMetal.commonItemTag("ingots/iron"))
                .define('P', ModItems.PLASMA_CIRCUIT.get())
                .define('C', ProcessedMetal.commonItemTag("storage_blocks/copper"))
                .define('X', ModItems.ELECTRIC_GENERATOR.get())
                .unlockedBy("has_plasma_circuit", has(ModItems.PLASMA_CIRCUIT.get()))
                .save(output, key("mhd_generator"));

        // ---- Tier 4 ----

        // The "plasma-forged parts": the Assembler forges plating and fusion circuits with plasma.
        output.accept(key("assembling/reactor_plating"),
                new AssemblingRecipe(Ingredient.of(ProcessedMetal.commonItemTag("storage_blocks/iron")), new ItemStack(ModItems.REACTOR_PLATING.get(), 2)),
                null);
        output.accept(key("assembling/fusion_circuit"),
                new AssemblingRecipe(Ingredient.of(ModItems.PLASMA_CIRCUIT.get()), new ItemStack(ModItems.FUSION_CIRCUIT.get())),
                null);
        // A fuel pellet is an iron-nugget casing filled with deuterium and tritium in the Pellet Press.
        output.accept(key("pressing/fusion_fuel_pellet"),
                new PressingRecipe(Ingredient.of(ProcessedMetal.commonItemTag("nuggets/iron")), new ItemStack(ModItems.FUSION_FUEL_PELLET.get())),
                null);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ISOTOPE_SEPARATOR.get())
                .pattern("RPR")
                .pattern("GEG")
                .pattern("RPR")
                .define('R', ModItems.REACTOR_PLATING.get())
                .define('P', ModItems.PLASMA_CIRCUIT.get())
                .define('G', ProcessedMetal.commonItemTag("glass_blocks"))
                .define('E', ModItems.ELECTROLYSER.get())
                .unlockedBy("has_reactor_plating", has(ModItems.REACTOR_PLATING.get()))
                .save(output, key("isotope_separator"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TRITIUM_BREEDER.get())
                .pattern("RFR")
                .pattern("PXP")
                .pattern("RFR")
                .define('R', ModItems.REACTOR_PLATING.get())
                .define('F', ModItems.FUSION_CIRCUIT.get())
                .define('P', ModItems.PLASMA_CIRCUIT.get())
                .define('X', ModItems.PLASMA_GENERATOR.get())
                .unlockedBy("has_fusion_circuit", has(ModItems.FUSION_CIRCUIT.get()))
                .save(output, key("tritium_breeder"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PELLET_PRESS.get())
                .pattern("RFR")
                .pattern("PXP")
                .pattern("RFR")
                .define('R', ModItems.REACTOR_PLATING.get())
                .define('F', ModItems.FUSION_CIRCUIT.get())
                .define('P', Items.PISTON)
                .define('X', ModItems.CIRCUIT_ASSEMBLER.get())
                .unlockedBy("has_fusion_circuit", has(ModItems.FUSION_CIRCUIT.get()))
                .save(output, key("pellet_press"));

        // The Fusion Reactor and the fast power blocks
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ORE_PURIFIER.get())
                .pattern("RFR")
                .pattern("GWG")
                .pattern("RFR")
                .define('R', ModItems.REACTOR_PLATING.get())
                .define('F', ModItems.FUSION_CIRCUIT.get())
                .define('G', ProcessedMetal.commonItemTag("glass_blocks"))
                .define('W', ModItems.ORE_WASHER.get())
                .unlockedBy("has_fusion_circuit", has(ModItems.FUSION_CIRCUIT.get()))
                .save(output, key("ore_purifier"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.REACTOR_CASING.get(), 2)
                .pattern("PP")
                .pattern("PP")
                .define('P', ModItems.REACTOR_PLATING.get())
                .unlockedBy("has_reactor_plating", has(ModItems.REACTOR_PLATING.get()))
                .save(output, key("reactor_casing"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.REACTOR_GLASS.get(), 2)
                .pattern("GPG")
                .define('G', ProcessedMetal.commonItemTag("glass_blocks"))
                .define('P', ModItems.REACTOR_PLATING.get())
                .unlockedBy("has_reactor_plating", has(ModItems.REACTOR_PLATING.get()))
                .save(output, key("reactor_glass"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.REACTOR_PORT.get())
                .pattern(" H ")
                .pattern("FCF")
                .pattern(" B ")
                .define('H', Items.HOPPER)
                .define('F', ModItems.FUSION_CIRCUIT.get())
                .define('C', ModItems.REACTOR_CASING.get())
                .define('B', Items.BUCKET)
                .unlockedBy("has_reactor_casing", has(ModItems.REACTOR_CASING.get()))
                .save(output, key("reactor_port"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.REACTOR_CONTROLLER.get())
                .pattern("CFC")
                .pattern("FMF")
                .pattern("CFC")
                .define('C', ModItems.REACTOR_CASING.get())
                .define('F', ModItems.FUSION_CIRCUIT.get())
                .define('M', ModItems.MHD_GENERATOR.get())
                .unlockedBy("has_reactor_casing", has(ModItems.REACTOR_CASING.get()))
                .save(output, key("reactor_controller"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FUSION_CABLE.get(), 8)
                .pattern("CCC")
                .pattern("CFC")
                .pattern("CCC")
                .define('C', ModItems.ENERGY_CABLE.get())
                .define('F', ModItems.FUSION_CIRCUIT.get())
                .unlockedBy("has_fusion_circuit", has(ModItems.FUSION_CIRCUIT.get()))
                .save(output, key("fusion_cable"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FUSION_ENERGY_BATTERY.get())
                .pattern("BFB")
                .pattern("RXR")
                .pattern("BFB")
                .define('R', ModItems.PLASMA_ENERGY_BATTERY.get())
                .define('F', ModItems.FUSION_CIRCUIT.get())
                .define('B', ModItems.REACTOR_PLATING.get())
                .define('X', ProcessedMetal.commonItemTag("storage_blocks/redstone"))
                .unlockedBy("has_fusion_circuit", has(ModItems.FUSION_CIRCUIT.get()))
                .save(output, key("fusion_energy_battery"));

        // ---- Tier 5 ----

        // a Fusion Circuit + 10 mB antimatter -> Antimatter Circuit
        output.accept(key("assembling/antimatter_circuit"),
                new AssemblingRecipe(Ingredient.of(ModItems.FUSION_CIRCUIT.get()), new ItemStack(ModItems.ANTIMATTER_CIRCUIT.get()), 10),
                null);

        // Containment: copper magnet coils round fusion-tier parts
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CONTAINMENT_CELL.get())
                .pattern("PCP")
                .pattern("FTF")
                .pattern("PCP")
                .define('P', ModItems.REACTOR_PLATING.get())
                .define('C', ProcessedMetal.commonItemTag("storage_blocks/copper"))
                .define('F', ModItems.FUSION_CIRCUIT.get())
                .define('T', ModItems.FLUID_TANK.get())
                .unlockedBy("has_fusion_circuit", has(ModItems.FUSION_CIRCUIT.get()))
                .save(output, key("containment_cell"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MAGNETIC_CONDUIT.get(), 8)
                .pattern("PPP")
                .pattern("PFP")
                .pattern("PPP")
                .define('P', ModItems.FLUID_PIPE.get())
                .define('F', ModItems.FUSION_CIRCUIT.get())
                .unlockedBy("has_fusion_circuit", has(ModItems.FUSION_CIRCUIT.get()))
                .save(output, key("magnetic_conduit"));

        // The Particle Accelerator: magnet coils (copper blocks) round a Magnetic Conduit beam tube
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ACCELERATOR_SEGMENT.get(), 8)
                .pattern("PCP")
                .pattern("CMC")
                .pattern("PCP")
                .define('P', ModItems.REACTOR_PLATING.get())
                .define('C', ProcessedMetal.commonItemTag("storage_blocks/copper"))
                .define('M', ModItems.MAGNETIC_CONDUIT.get())
                .unlockedBy("has_magnetic_conduit", has(ModItems.MAGNETIC_CONDUIT.get()))
                .save(output, key("accelerator_segment"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ACCELERATOR_PORT.get())
                .pattern(" F ")
                .pattern("PSC")
                .pattern(" F ")
                .define('F', ModItems.FUSION_CIRCUIT.get())
                .define('P', ModItems.FLUID_PIPE.get())
                .define('S', ModItems.ACCELERATOR_SEGMENT.get())
                .define('C', ModItems.FUSION_CABLE.get())
                .unlockedBy("has_accelerator_segment", has(ModItems.ACCELERATOR_SEGMENT.get()))
                .save(output, key("accelerator_port"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ACCELERATOR_CONTROLLER.get())
                .pattern("FSF")
                .pattern("SXS")
                .pattern("FSF")
                .define('F', ModItems.FUSION_CIRCUIT.get())
                .define('S', ModItems.ACCELERATOR_SEGMENT.get())
                .define('X', ModItems.CONTAINMENT_CELL.get())
                .unlockedBy("has_accelerator_segment", has(ModItems.ACCELERATOR_SEGMENT.get()))
                .save(output, key("accelerator_controller"));

        // Power: the Annihilation Generator, Antimatter Cable and Antimatter Energy Battery
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ANNIHILATION_GENERATOR.get())
                .pattern("PAP")
                .pattern("CMC")
                .pattern("PAP")
                .define('P', ModItems.REACTOR_PLATING.get())
                .define('A', ModItems.ANTIMATTER_CIRCUIT.get())
                .define('C', ModItems.CONTAINMENT_CELL.get())
                .define('M', ModItems.MHD_GENERATOR.get())
                .unlockedBy("has_antimatter_circuit", has(ModItems.ANTIMATTER_CIRCUIT.get()))
                .save(output, key("annihilation_generator"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ANTIMATTER_CABLE.get(), 8)
                .pattern("CCC")
                .pattern("CAC")
                .pattern("CCC")
                .define('C', ModItems.FUSION_CABLE.get())
                .define('A', ModItems.ANTIMATTER_CIRCUIT.get())
                .unlockedBy("has_antimatter_circuit", has(ModItems.ANTIMATTER_CIRCUIT.get()))
                .save(output, key("antimatter_cable"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ANTIMATTER_ENERGY_BATTERY.get())
                .pattern("BAB")
                .pattern("DCD")
                .pattern("BAB")
                .define('D', ModItems.FUSION_ENERGY_BATTERY.get())
                .define('A', ModItems.ANTIMATTER_CIRCUIT.get())
                .define('B', ProcessedMetal.commonItemTag("storage_blocks/diamond"))
                .define('C', ModItems.CONTAINMENT_CELL.get())
                .unlockedBy("has_antimatter_circuit", has(ModItems.ANTIMATTER_CIRCUIT.get()))
                .save(output, key("antimatter_energy_battery"));

        // The 4x step and the machines: each is its tier-3/4 machine wrapped in reactor plating with Antimatter Circuits
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FROTH_FLOTATION_CELL.get())
                .pattern("PAP")
                .pattern("GWG")
                .pattern("PAP")
                .define('P', ModItems.REACTOR_PLATING.get())
                .define('A', ModItems.ANTIMATTER_CIRCUIT.get())
                .define('G', ProcessedMetal.commonItemTag("glass_blocks"))
                .define('W', ModItems.ORE_WASHER.get())
                .unlockedBy("has_antimatter_circuit", has(ModItems.ANTIMATTER_CIRCUIT.get()))
                .save(output, key("froth_flotation_cell"));
        antimatterMachine(output, ModItems.ANTIMATTER_GRANULATOR.get(), ModItems.PLASMA_GRANULATOR.get());
        antimatterMachine(output, ModItems.ANTIMATTER_SMELTER.get(), ModItems.PLASMA_SMELTER.get());
        antimatterMachine(output, ModItems.ANTIMATTER_WASHER.get(), ModItems.ORE_WASHER.get());
        antimatterMachine(output, ModItems.ANTIMATTER_PURIFIER.get(), ModItems.ORE_PURIFIER.get());
        antimatterMachine(output, ModItems.ANTIMATTER_ELECTROLYSER.get(), ModItems.ELECTROLYSER.get());

        // Item Pipe (owner): iron top and bottom, glass either side of an Electronic Circuit
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ITEM_PIPE.get(), 8)
                .pattern("III")
                .pattern("GCG")
                .pattern("III")
                .define('I', ProcessedMetal.commonItemTag("ingots/iron"))
                .define('G', ProcessedMetal.commonItemTag("glass_blocks"))
                .define('C', ModItems.ELECTRONIC_CIRCUIT.get())
                .unlockedBy("has_electronic_circuit", has(ModItems.ELECTRONIC_CIRCUIT.get()))
                .save(output, key("item_pipe"));

        // Fusion Item Pipe: 8 Item Pipes round a Fusion Circuit
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FUSION_ITEM_PIPE.get(), 8)
                .pattern("PPP")
                .pattern("PFP")
                .pattern("PPP")
                .define('P', ModItems.ITEM_PIPE.get())
                .define('F', ModItems.FUSION_CIRCUIT.get())
                .unlockedBy("has_fusion_circuit", has(ModItems.FUSION_CIRCUIT.get()))
                .save(output, key("fusion_item_pipe"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SOARYN_CHEST.get())
                .requires(Items.CHEST)
                .requires(Items.HOPPER)
                .unlockedBy("has_hopper", has(Items.HOPPER))
                .save(output, key("soaryn_chest"));

        // Factory Upgrade Kits: Speed Upgrades and the tier's circuits round a block; kit + machine also crafts the factory
        factoryKit(output, ModItems.ELECTRIC_FACTORY_KIT.get(), ModItems.ELECTRONIC_CIRCUIT.get(), Items.IRON_BLOCK);
        factoryKit(output, ModItems.PLASMA_FACTORY_KIT.get(), ModItems.PLASMA_CIRCUIT.get(), Items.GOLD_BLOCK);
        factoryKit(output, ModItems.FUSION_FACTORY_KIT.get(), ModItems.FUSION_CIRCUIT.get(), ModItems.REACTOR_PLATING.get());
        factoryKit(output, ModItems.ANTIMATTER_FACTORY_KIT.get(), ModItems.ANTIMATTER_CIRCUIT.get(), Items.DIAMOND_BLOCK);
        for (Factories.Factory factory : Factories.ALL) {
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, factory.factory().get())
                    .requires(factory.machine().get())
                    .requires(factory.kit().get())
                    .unlockedBy("has_kit", has(factory.kit().get()))
                    .save(output, key(factory.factory().getId().getPath()));
        }

        // Ore Miners: an Electric one from a diamond pickaxe, then each tier from the one below
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ELECTRIC_ORE_MINER.get())
                .pattern("ICI")
                .pattern("DPD")
                .pattern("ICI")
                .define('I', ProcessedMetal.commonItemTag("ingots/iron"))
                .define('C', ModItems.ELECTRONIC_CIRCUIT.get())
                .define('D', ProcessedMetal.commonItemTag("gems/diamond"))
                .define('P', Items.DIAMOND_PICKAXE)
                .unlockedBy("has_electronic_circuit", has(ModItems.ELECTRONIC_CIRCUIT.get()))
                .save(output, key("electric_ore_miner"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLASMA_ORE_MINER.get())
                .pattern("IPI")
                .pattern("GMG")
                .pattern("IPI")
                .define('I', ProcessedMetal.commonItemTag("ingots/iron"))
                .define('P', ModItems.PLASMA_CIRCUIT.get())
                .define('G', ProcessedMetal.commonItemTag("ingots/gold"))
                .define('M', ModItems.ELECTRIC_ORE_MINER.get())
                .unlockedBy("has_plasma_circuit", has(ModItems.PLASMA_CIRCUIT.get()))
                .save(output, key("plasma_ore_miner"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FUSION_ORE_MINER.get())
                .pattern("RFR")
                .pattern("FMF")
                .pattern("RFR")
                .define('R', ModItems.REACTOR_PLATING.get())
                .define('F', ModItems.FUSION_CIRCUIT.get())
                .define('M', ModItems.PLASMA_ORE_MINER.get())
                .unlockedBy("has_fusion_circuit", has(ModItems.FUSION_CIRCUIT.get()))
                .save(output, key("fusion_ore_miner"));
        antimatterMachine(output, ModItems.ANTIMATTER_ORE_MINER.get(), ModItems.FUSION_ORE_MINER.get());
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SINGULARITY_ORE_MINER.get())
                .pattern("FSF")
                .pattern("GMG")
                .pattern("FSF")
                .define('F', ModItems.CONTAINMENT_FRAME.get())
                .define('S', ModItems.SINGULARITY_CIRCUIT.get())
                .define('G', ProcessedMetal.commonItemTag("storage_blocks/gold"))
                .define('M', ModItems.ANTIMATTER_ORE_MINER.get())
                .unlockedBy("has_singularity_circuit", has(ModItems.SINGULARITY_CIRCUIT.get()))
                .save(output, key("singularity_ore_miner"));

        // ---- Tier 6 ----

        // The Event Horizon Reactor
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CONTAINMENT_FRAME.get(), 8)
                .pattern("PGP")
                .pattern("GAG")
                .pattern("PGP")
                .define('P', ModItems.REACTOR_PLATING.get())
                .define('G', ProcessedMetal.commonItemTag("ingots/gold"))
                .define('A', ModItems.ANTIMATTER_CIRCUIT.get())
                .unlockedBy("has_antimatter_circuit", has(ModItems.ANTIMATTER_CIRCUIT.get()))
                .save(output, key("containment_frame"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.HORIZON_CONTROLLER.get())
                .pattern("FAF")
                .pattern("AXA")
                .pattern("FAF")
                .define('F', ModItems.CONTAINMENT_FRAME.get())
                .define('A', ModItems.ANTIMATTER_CIRCUIT.get())
                .define('X', ModItems.ANNIHILATION_GENERATOR.get())
                .unlockedBy("has_containment_frame", has(ModItems.CONTAINMENT_FRAME.get()))
                .save(output, key("horizon_controller"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.HORIZON_PORT.get())
                .pattern(" A ")
                .pattern("MFC")
                .pattern(" A ")
                .define('A', ModItems.ANTIMATTER_CIRCUIT.get())
                .define('M', ModItems.MAGNETIC_CONDUIT.get())
                .define('F', ModItems.CONTAINMENT_FRAME.get())
                .define('C', ModItems.ANTIMATTER_CABLE.get())
                .unlockedBy("has_containment_frame", has(ModItems.CONTAINMENT_FRAME.get()))
                .save(output, key("horizon_port"));

        // The Singularity Processor, Cable and Energy Battery (the last two need Singularity Shards)
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SINGULARITY_PROCESSOR.get())
                .pattern("FSF")
                .pattern("GXG")
                .pattern("FSF")
                .define('F', ModItems.CONTAINMENT_FRAME.get())
                .define('S', ModItems.SINGULARITY_CIRCUIT.get())
                .define('G', ProcessedMetal.commonItemTag("storage_blocks/gold"))
                .define('X', ModItems.ANTIMATTER_GRANULATOR.get())
                .unlockedBy("has_singularity_circuit", has(ModItems.SINGULARITY_CIRCUIT.get()))
                .save(output, key("singularity_processor"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SINGULARITY_CABLE.get(), 8)
                .pattern("CCC")
                .pattern("CSC")
                .pattern("CCC")
                .define('C', ModItems.ANTIMATTER_CABLE.get())
                .define('S', ModItems.SINGULARITY_CIRCUIT.get())
                .unlockedBy("has_singularity_shard", has(ModItems.SINGULARITY_SHARD.get()))
                .save(output, key("singularity_cable"));
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SINGULARITY_ENERGY_BATTERY.get())
                .pattern("BHB")
                .pattern("SFS")
                .pattern("BHB")
                .define('S', ModItems.ANTIMATTER_ENERGY_BATTERY.get())
                .define('H', ModItems.SINGULARITY_SHARD.get())
                .define('B', ModItems.SINGULARITY_CIRCUIT.get())
                .define('F', ModItems.CONTAINMENT_FRAME.get())
                .unlockedBy("has_singularity_shard", has(ModItems.SINGULARITY_SHARD.get()))
                .save(output, key("singularity_energy_battery"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CIRCUIT_ASSEMBLER.get())
                .pattern("IPI")
                .pattern("EXE")
                .pattern("IGI")
                .define('I', ProcessedMetal.commonItemTag("ingots/iron"))
                .define('P', Items.PISTON)
                .define('E', ModItems.ELECTRONIC_CIRCUIT.get())
                .define('X', Items.CRAFTING_TABLE)
                .define('G', ProcessedMetal.commonItemTag("glass_blocks"))
                .unlockedBy("has_plasma_generator", has(ModItems.PLASMA_GENERATOR.get()))
                .save(output, key("circuit_assembler"));

        // The Assembler makes Plasma Circuits, so it can't need one itself.
        output.accept(key("assembling/plasma_circuit"),
                new AssemblingRecipe(Ingredient.of(ModItems.ELECTRONIC_CIRCUIT.get()), new ItemStack(ModItems.PLASMA_CIRCUIT.get())),
                null);
        // an Antimatter Circuit + 50 mB antimatter -> Singularity Circuit
        output.accept(key("assembling/singularity_circuit"),
                new AssemblingRecipe(Ingredient.of(ModItems.ANTIMATTER_CIRCUIT.get()), new ItemStack(ModItems.SINGULARITY_CIRCUIT.get()), 50),
                null);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ORE_WASHER.get())
                .pattern("IBI")
                .pattern("PMP")
                .pattern("III")
                .define('I', ProcessedMetal.commonItemTag("ingots/iron"))
                .define('B', Items.WATER_BUCKET)
                .define('P', ModItems.PLASMA_CIRCUIT.get())
                .define('M', ModItems.PLASMA_GRANULATOR.get())
                .unlockedBy("has_plasma_granulator", has(ModItems.PLASMA_GRANULATOR.get()))
                .save(output, key("ore_washer"));

        plasmaMachine(output, ModItems.PLASMA_GRANULATOR.get(), ModItems.ELECTRIC_GRANULATOR.get());
        plasmaMachine(output, ModItems.PLASMA_SMELTER.get(), ModItems.ELECTRIC_SMELTER.get());

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLASMA_ENERGY_BATTERY.get())
                .pattern("BPB")
                .pattern("DXD")
                .pattern("BPB")
                .define('D', ModItems.ENERGY_BATTERY.get())
                .define('P', ModItems.PLASMA_CIRCUIT.get())
                .define('B', ProcessedMetal.commonItemTag("gems/diamond"))
                .define('X', ProcessedMetal.commonItemTag("storage_blocks/redstone"))
                .unlockedBy("has_plasma_circuit", has(ModItems.PLASMA_CIRCUIT.get()))
                .save(output, key("plasma_energy_battery"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PLASMA_CABLE.get(), 8)
                .pattern("CCC")
                .pattern("CPC")
                .pattern("CCC")
                .define('C', ModItems.FLUID_PIPE.get())
                .define('P', ModItems.PLASMA_CIRCUIT.get())
                .unlockedBy("has_plasma_circuit", has(ModItems.PLASMA_CIRCUIT.get()))
                .save(output, key("plasma_cable"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.AIR_FILTER.get())
                .pattern(" P ")
                .pattern("PCP")
                .pattern(" P ")
                .define('P', Items.PAPER)
                .define('C', Items.CHARCOAL)
                .unlockedBy("has_charcoal", has(Items.CHARCOAL))
                .save(output, key("air_filter"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLUID_PIPE.get(), 8)
                .pattern("III")
                .pattern("GGG")
                .pattern("III")
                .define('I', ProcessedMetal.commonItemTag("ingots/iron"))
                .define('G', ProcessedMetal.commonItemTag("glass_blocks"))
                .unlockedBy("has_plasma_generator", has(ModItems.PLASMA_GENERATOR.get()))
                .save(output, key("fluid_pipe"));

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLUID_TANK.get())
                .pattern("IGI")
                .pattern("GBG")
                .pattern("IGI")
                .define('I', ProcessedMetal.commonItemTag("ingots/iron"))
                .define('G', ProcessedMetal.commonItemTag("glass_blocks"))
                .define('B', Items.BUCKET)
                .unlockedBy("has_bucket", has(Items.BUCKET))
                .save(output, key("fluid_tank"));

        // ---- Parts and tools ----

        upgrade(output, ModItems.SPEED_UPGRADE.get(), Items.SUGAR, "speed_upgrade");
        upgrade(output, ModItems.ENERGY_UPGRADE.get(), Items.GOLD_INGOT, "energy_upgrade");
        upgrade(output, ModItems.GAS_UPGRADE.get(), Items.GLASS_BOTTLE, "gas_upgrade");
        upgrade(output, ModItems.LIQUID_UPGRADE.get(), Items.LAPIS_LAZULI, "liquid_upgrade");

        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.WRENCH.get())
                .pattern("I I")
                .pattern(" C ")
                .pattern(" I ")
                .define('I', ProcessedMetal.commonItemTag("ingots/iron"))
                .define('C', ProcessedMetal.commonItemTag("ingots/copper"))
                .unlockedBy("has_iron", has(Items.IRON_INGOT))
                .save(output, key("wrench"));

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.TINY_COAL.get(), 8)
                .requires(Items.COAL)
                .unlockedBy("has_coal", has(Items.COAL))
                .save(output, key("tiny_coal"));
        toolRecipes(output);
        ModBlocks.STONE_SETS.forEach(set -> stoneRecipes(output, set));
        purpleheartRecipes(output);
    }

    // ---- Purpleheart (vanilla's oak recipes) ----

    private void purpleheartRecipes(RecipeOutput output) {
        var wood = ModBlocks.PURPLEHEART;
        planksFromLogs(output, wood.planks.get(), WoodFamily.logsItemTag(wood), 4);
        woodFromLogs(output, wood.wood.get(), wood.log.get());
        woodFromLogs(output, wood.strippedWood.get(), wood.strippedLog.get());
        hangingSign(output, ModItems.PURPLEHEART_HANGING_SIGN.get(), wood.strippedLog.get());
        woodenBoat(output, ModItems.PURPLEHEART_BOAT.get(), wood.planks.get());
        chestBoat(output, ModItems.PURPLEHEART_CHEST_BOAT.get(), ModItems.PURPLEHEART_BOAT.get());
        // stairs, slab, fence, fence gate, door, trapdoor, pressure plate, button, sign
        generateRecipes(output, WoodFamily.of(wood), FeatureFlags.VANILLA_SET);
    }

    // ---- Decorative stone (same recipes as vanilla stone / granite / deepslate) ----

    private void stoneRecipes(RecipeOutput output, StoneSet set) {
        // Stairs, slabs, walls, button, polished (2x2 stone), chiseled (2 brick slabs),
        // cracked bricks (smelt bricks). Ids come from the result item, so they land in our namespace.
        StoneFamilies.of(set).all().forEach(family -> generateRecipes(output, family, FeatureFlags.VANILLA_SET));

        smeltingResultFromBase(output, set.stone.get(), set.cobbled.get());
        smeltingResultFromBase(output, set.smooth.get(), set.stone.get());

        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, set.bricks.get(), 4)
                .define('#', set.polished.get())
                .pattern("##")
                .pattern("##")
                .unlockedBy(getHasName(set.polished.get()), has(set.polished.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, set.pillar.get(), 2)
                .define('#', set.polished.get())
                .pattern("#")
                .pattern("#")
                .unlockedBy(getHasName(set.polished.get()), has(set.polished.get()))
                .save(output);

        mossy(output, set.mossyCobbled.get(), set.cobbled.get());
        mossy(output, set.mossyBricks.get(), set.bricks.get());

        // Stonecutter: every worked form can be cut from the rougher forms above it.
        stonecutting(output, set.stone.get(), set.stairs.get(), set.slab.get(),
                set.polished.get(), set.polishedStairs.get(), set.polishedSlab.get(),
                set.bricks.get(), set.brickStairs.get(), set.brickSlab.get(), set.brickWall.get(),
                set.chiseled.get(), set.pillar.get());
        stonecutting(output, set.polished.get(), set.polishedStairs.get(), set.polishedSlab.get(),
                set.bricks.get(), set.brickStairs.get(), set.brickSlab.get(), set.brickWall.get(),
                set.chiseled.get(), set.pillar.get());
        stonecutting(output, set.bricks.get(), set.brickStairs.get(), set.brickSlab.get(), set.brickWall.get(), set.chiseled.get());
        stonecutting(output, set.cobbled.get(), set.cobbledStairs.get(), set.cobbledSlab.get(), set.cobbledWall.get());
        stonecutting(output, set.mossyCobbled.get(), set.mossyCobbledStairs.get(), set.mossyCobbledSlab.get(), set.mossyCobbledWall.get());
        stonecutting(output, set.mossyBricks.get(), set.mossyBrickStairs.get(), set.mossyBrickSlab.get(), set.mossyBrickWall.get());
        stonecutting(output, set.smooth.get(), set.smoothSlab.get());
    }

    /** Mossy variant from the plain block plus a vine or a moss block (like vanilla's mossy cobblestone). */
    private static void mossy(RecipeOutput output, Block result, Block base) {
        for (ItemLike moss : new ItemLike[] {Items.VINE, Items.MOSS_BLOCK}) {
            ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, result)
                    .requires(base)
                    .requires(moss)
                    .group(getItemName(result))
                    .unlockedBy(getHasName(moss), has(moss))
                    .save(output, key(getItemName(result) + "_from_" + getItemName(moss)));
        }
    }

    /** One stonecutter recipe per result (2 for slabs). Vanilla's helper would put these in the minecraft namespace. */
    private static void stonecutting(RecipeOutput output, Block base, Block... results) {
        for (Block result : results) {
            SingleItemRecipeBuilder.stonecutting(Ingredient.of(base), RecipeCategory.BUILDING_BLOCKS, result,
                            result instanceof SlabBlock ? 2 : 1)
                    .unlockedBy(getHasName(base), has(base))
                    .save(output, key(getConversionRecipeName(result, base) + "_stonecutting"));
        }
    }

    // ---- Tools (owner, 2026-11-16) ----

    private static void toolRecipes(RecipeOutput output) {
        Ingredient iron = Ingredient.of(ProcessedMetal.commonItemTag("ingots/iron"));
        Ingredient stick = Ingredient.of(Items.STICK);
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.ORE_HAMMER.get())
                .pattern("IBI").pattern(" S ").pattern(" S ")
                .define('I', iron).define('B', ProcessedMetal.commonItemTag("storage_blocks/iron")).define('S', stick)
                .unlockedBy("has_iron", has(Items.IRON_INGOT))
                .save(output, key("ore_hammer"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.DRILL_BIT.get())
                .pattern(" I ").pattern("IFI").pattern(" I ")
                .define('I', iron).define('F', Items.FLINT)
                .unlockedBy("has_iron", has(Items.IRON_INGOT))
                .save(output, key("drill_bit"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.COAL_DRILL.get())
                .pattern(" IB").pattern("IPI").pattern("SI ")
                .define('I', iron).define('B', ModItems.DRILL_BIT.get()).define('P', Items.PISTON).define('S', stick)
                .unlockedBy("has_drill_bit", has(ModItems.DRILL_BIT.get()))
                .save(output, key("coal_drill"));
        SpecialRecipeBuilder.special(DrillBitRecipe::new).save(output, key("coal_drill_new_bit"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, ModItems.PLASMA_CHAINSAW.get())
                .pattern(" IP").pattern("IXI").pattern("GI ")
                .define('I', iron).define('P', ModItems.PLASMA_CIRCUIT.get()).define('X', Items.IRON_AXE)
                .define('G', ProcessedMetal.commonItemTag("ingots/gold"))
                .unlockedBy("has_plasma_circuit", has(ModItems.PLASMA_CIRCUIT.get()))
                .save(output, key("plasma_chainsaw"));

        // each tier: the tool below in the middle, that tier's circuit and parts round it (FE carries over)
        Ingredient electronic = Ingredient.of(ModItems.ELECTRONIC_CIRCUIT.get());
        Ingredient plasma = Ingredient.of(ModItems.PLASMA_CIRCUIT.get());
        Ingredient fusion = Ingredient.of(ModItems.FUSION_CIRCUIT.get());
        Ingredient antimatter = Ingredient.of(ModItems.ANTIMATTER_CIRCUIT.get());
        Ingredient singularity = Ingredient.of(ModItems.SINGULARITY_CIRCUIT.get());
        Ingredient plating = Ingredient.of(ModItems.REACTOR_PLATING.get());
        Ingredient diamondBlock = Ingredient.of(ProcessedMetal.commonItemTag("storage_blocks/diamond"));
        Ingredient shard = Ingredient.of(ModItems.SINGULARITY_SHARD.get());
        toolUpgrade(output, ModItems.ELECTRIC_DRILL.get(), ModItems.COAL_DRILL.get(), Map.of('E', electronic,
                'C', Ingredient.of(ProcessedMetal.commonItemTag("ingots/copper")),
                'R', Ingredient.of(ProcessedMetal.commonItemTag("storage_blocks/redstone"))),
                " E ", "CDC", " R ");
        toolUpgrade(output, ModItems.PLASMA_DRILL.get(), ModItems.ELECTRIC_DRILL.get(), Map.of('P', plasma,
                'G', Ingredient.of(ProcessedMetal.commonItemTag("ingots/gold")), 'X', Ingredient.of(ProcessedMetal.commonItemTag("gems/diamond"))),
                " P ", "GDG", " X ");
        for (var pair : List.of(List.of(ModItems.FUSION_DRILL, ModItems.PLASMA_DRILL), List.of(ModItems.FUSION_CHAINSAW, ModItems.PLASMA_CHAINSAW))) {
            toolUpgrade(output, pair.get(0).get(), pair.get(1).get(), Map.of('R', plating, 'F', fusion), "RFR", "FDF", "RFR");
        }
        for (var pair : List.of(List.of(ModItems.ANTIMATTER_DRILL, ModItems.FUSION_DRILL), List.of(ModItems.ANTIMATTER_CHAINSAW, ModItems.FUSION_CHAINSAW))) {
            toolUpgrade(output, pair.get(0).get(), pair.get(1).get(), Map.of('X', diamondBlock, 'A', antimatter), "XAX", "ADA", "XAX");
        }
        for (var pair : List.of(List.of(ModItems.SINGULARITY_DRILL, ModItems.ANTIMATTER_DRILL),
                List.of(ModItems.SINGULARITY_CHAINSAW, ModItems.ANTIMATTER_CHAINSAW))) {
            toolUpgrade(output, pair.get(0).get(), pair.get(1).get(), Map.of('H', shard, 'S', singularity), "HSH", "SDS", "HSH");
        }

        // Reactor Plating tools: the vanilla shapes; the paxel from the four tools
        ModItems.ToolSet set = ModItems.REACTOR_PLATING_TOOLS;
        Item platingItem = ModItems.REACTOR_PLATING.get();
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, set.pickaxe().get()).pattern("XXX").pattern(" S ").pattern(" S ")
                .define('X', plating).define('S', stick).unlockedBy("has_reactor_plating", has(platingItem))
                .save(output, key("reactor_plating_pickaxe"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, set.axe().get()).pattern("XX").pattern("XS").pattern(" S")
                .define('X', plating).define('S', stick).unlockedBy("has_reactor_plating", has(platingItem))
                .save(output, key("reactor_plating_axe"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, set.shovel().get()).pattern("X").pattern("S").pattern("S")
                .define('X', plating).define('S', stick).unlockedBy("has_reactor_plating", has(platingItem))
                .save(output, key("reactor_plating_shovel"));
        ShapedRecipeBuilder.shaped(RecipeCategory.TOOLS, set.hoe().get()).pattern("XX").pattern(" S").pattern(" S")
                .define('X', plating).define('S', stick).unlockedBy("has_reactor_plating", has(platingItem))
                .save(output, key("reactor_plating_hoe"));
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, set.sword().get()).pattern("X").pattern("X").pattern("S")
                .define('X', plating).define('S', stick).unlockedBy("has_reactor_plating", has(platingItem))
                .save(output, key("reactor_plating_sword"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.TOOLS, set.paxel().get())
                .requires(set.pickaxe().get()).requires(set.axe().get()).requires(set.shovel().get()).requires(set.hoe().get())
                .unlockedBy("has_reactor_plating", has(platingItem))
                .save(output, key("reactor_plating_paxel"));

        // Singularity tools: a Reactor Plating tool + a Singularity Shard in a smithing table, no template (keeps its enchantments)
        List<DeferredItem<? extends Item>> from = ModItems.REACTOR_PLATING_TOOLS.all();
        List<DeferredItem<? extends Item>> to = ModItems.SINGULARITY_TOOLS.all();
        for (int i = 0; i < from.size(); i++) {
            String name = to.get(i).getId().getPath();
            output.accept(key(name + "_smithing"), new SmithingTransformRecipe(Ingredient.EMPTY, Ingredient.of(from.get(i).get()),
                    shard, new ItemStack(to.get(i).get())), null);
        }
    }

    /** A {@link ToolUpgradeRecipe}: shaped, 'D' = the tool below; the result keeps its FE. */
    private static void toolUpgrade(RecipeOutput output, Item result, Item previous, Map<Character, Ingredient> key, String... rows) {
        Map<Character, Ingredient> all = new HashMap<>(key);
        all.put('D', Ingredient.of(previous));
        output.accept(key(BuiltInRegistries.ITEM.getKey(result).getPath()), new ToolUpgradeRecipe("", CraftingBookCategory.EQUIPMENT,
                ShapedRecipePattern.of(all, rows), new ItemStack(result), true), null);
    }

    /** IEI / CMC / IRI: iron, an Electronic Circuit, copper, the coal machine, redstone dust. */
    private static void electricMachine(RecipeOutput output, Item result, Item coalMachine, String criterion) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                .pattern("IEI")
                .pattern("CMC")
                .pattern("IRI")
                .define('I', ProcessedMetal.commonItemTag("ingots/iron"))
                .define('E', ModItems.ELECTRONIC_CIRCUIT.get())
                .define('C', ProcessedMetal.commonItemTag("ingots/copper"))
                .define('M', coalMachine)
                .define('R', ProcessedMetal.commonItemTag("dusts/redstone"))
                .unlockedBy(criterion, has(coalMachine))
                .save(output, key(BuiltInRegistries.ITEM.getKey(result).getPath()));
    }

    /** IPI / GMG / IPI: iron, Plasma Circuits, gold, the electric machine. */
    private static void plasmaMachine(RecipeOutput output, Item result, Item electricMachine) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, result)
                .pattern("IPI")
                .pattern("GMG")
                .pattern("IPI")
                .define('I', ProcessedMetal.commonItemTag("ingots/iron"))
                .define('P', ModItems.PLASMA_CIRCUIT.get())
                .define('G', ProcessedMetal.commonItemTag("ingots/gold"))
                .define('M', electricMachine)
                .unlockedBy("has_plasma_circuit", has(ModItems.PLASMA_CIRCUIT.get()))
                .save(output, key(BuiltInRegistries.ITEM.getKey(result).getPath()));
    }

    /** A machine upgrade: RXR / XCX / RXR (redstone, the upgrade's ingredient, an Electronic Circuit). */
    private static void upgrade(RecipeOutput out, Item upgrade, ItemLike ingredient, String name) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, upgrade)
                .pattern("RXR")
                .pattern("XCX")
                .pattern("RXR")
                .define('R', Items.REDSTONE)
                .define('X', ingredient)
                .define('C', ModItems.ELECTRONIC_CIRCUIT.get())
                .unlockedBy("has_electronic_circuit", has(ModItems.ELECTRONIC_CIRCUIT.get()))
                .save(out, key(name));
    }

    private static ResourceLocation key(String path) {
        return ComminutionCraft.id(path);
    }
}
