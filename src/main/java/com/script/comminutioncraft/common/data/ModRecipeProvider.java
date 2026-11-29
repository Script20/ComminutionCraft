package com.script.comminutioncraft.common.data;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.recipe.AssemblingRecipe;
import com.script.comminutioncraft.common.recipe.GranulatingRecipe;
import com.script.comminutioncraft.common.recipe.TagBlastingRecipe;
import com.script.comminutioncraft.common.recipe.TagResult;
import com.script.comminutioncraft.common.recipe.TagSmeltingRecipe;
import com.script.comminutioncraft.common.recipe.WashingRecipe;
import com.script.comminutioncraft.common.registry.ModItems;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.NotCondition;
import net.neoforged.neoforge.common.conditions.TagEmptyCondition;

/**
 * Crafting, machine and smelting recipes.
 * <p>PORT: flotation, singularity and purifying recipes per metal (stages 4-6), the tier 4-6 machines, the later
 * assembler and the press recipes, factory kits, Soaryn Chest, stone, wood and tools come back with their stages (from
 * {@code port/java/.../common/data/ModRecipeProvider.java}).
 */
public class ModRecipeProvider extends RecipeProvider {
    private static final int SMELTING_TIME = 200;
    private static final int BLASTING_TIME = 100;

    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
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
            // PORT (stages 4-6): purifying, flotation (+ concentrate -> washed) and singularity recipes per metal.
            out.accept(key("granulating/washed_" + metal.name()),
                    new GranulatingRecipe(Ingredient.of(metal.washed().get()), new ItemStack(metal.granulated().get()), 2),
                    null);
            out.accept(key("granulating/purified_" + metal.name()),
                    new GranulatingRecipe(Ingredient.of(metal.purified().get()), new ItemStack(metal.granulated().get()), 2),
                    null);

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

        // The Circuit Assembler makes Plasma Circuits, so it can't need one itself.
        output.accept(key("assembling/plasma_circuit"),
                new AssemblingRecipe(Ingredient.of(ModItems.ELECTRONIC_CIRCUIT.get()), new ItemStack(ModItems.PLASMA_CIRCUIT.get())),
                null);
        // PORT (stages 4-6): the assembler's Reactor Plating, Fusion / Antimatter / Singularity Circuit recipes.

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
