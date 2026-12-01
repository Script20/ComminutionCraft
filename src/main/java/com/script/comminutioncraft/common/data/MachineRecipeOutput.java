package com.script.comminutioncraft.common.data;

import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import com.script.comminutioncraft.common.machine.MachineBlock;
import com.script.comminutioncraft.common.recipe.MachineShapedRecipe;
import com.script.comminutioncraft.common.recipe.MachineShapelessRecipe;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.jspecify.annotations.Nullable;

/**
 * Wraps the recipe output: a plain shaped / shapeless recipe with one of our machines among its ingredients is written
 * as {@link MachineShapedRecipe} / {@link MachineShapelessRecipe} instead (same JSON, own type), so crafting it gives
 * the machine's upgrade cards back. Every other recipe passes through untouched.
 */
final class MachineRecipeOutput implements RecipeOutput {
    private final RecipeOutput output;
    private final DynamicOps<JsonElement> ops;

    MachineRecipeOutput(RecipeOutput output, HolderLookup.Provider registries) {
        this.output = output;
        this.ops = registries.createSerializationContext(JsonOps.INSTANCE);
    }

    @Override
    public void accept(ResourceKey<Recipe<?>> key, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions) {
        output.accept(key, convert(recipe), advancement, conditions);
    }

    @Override
    public Advancement.Builder advancement() {
        return output.advancement();
    }

    @Override
    public void includeRootAdvancement() {
        output.includeRootAdvancement();
    }

    /**
     * Rebuilt from the original's parts, not by decoding its JSON: datagen can't resolve tag ingredients (#c:ingots/iron)
     * back into holder sets. The JSON (encoding works) tells whether a machine is in it and gives the result.
     */
    private Recipe<?> convert(Recipe<?> recipe) {
        if (recipe.getClass() == ShapedRecipe.class) {
            ShapedRecipe shaped = (ShapedRecipe) recipe;
            JsonElement json = ShapedRecipe.MAP_CODEC.codec().encodeStart(ops, shaped).getOrThrow();
            return usesMachine(json) ? new MachineShapedRecipe(commonInfo(shaped), bookInfo(shaped), shaped.pattern, result(json)) : recipe;
        }
        if (recipe.getClass() == ShapelessRecipe.class) {
            ShapelessRecipe shapeless = (ShapelessRecipe) recipe;
            JsonElement json = ShapelessRecipe.MAP_CODEC.codec().encodeStart(ops, shapeless).getOrThrow();
            return usesMachine(json) ? new MachineShapelessRecipe(commonInfo(shapeless), bookInfo(shapeless), result(json),
                    shapeless.placementInfo().ingredients()) : recipe;
        }
        return recipe;
    }

    private static Recipe.CommonInfo commonInfo(CraftingRecipe recipe) {
        return new Recipe.CommonInfo(recipe.showNotification());
    }

    private static CraftingRecipe.CraftingBookInfo bookInfo(CraftingRecipe recipe) {
        return new CraftingRecipe.CraftingBookInfo(recipe.category(), recipe.group());
    }

    private ItemStackTemplate result(JsonElement recipe) {
        return ItemStackTemplate.CODEC.parse(ops, recipe.getAsJsonObject().get("result")).getOrThrow();
    }

    /** Whether any item named in the recipe's ingredients (not the result) is one of our machine blocks. */
    private static boolean usesMachine(JsonElement recipe) {
        var object = recipe.getAsJsonObject();
        JsonElement ingredients = object.has("key") ? object.get("key") : object.get("ingredients");
        return ingredients != null && namesMachine(ingredients);
    }

    private static boolean namesMachine(JsonElement json) {
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isString()) {
            Identifier id = Identifier.tryParse(json.getAsString());
            return id != null && BuiltInRegistries.ITEM.getValue(id) instanceof BlockItem item && item.getBlock() instanceof MachineBlock;
        }
        if (json.isJsonArray()) {
            for (JsonElement element : json.getAsJsonArray()) {
                if (namesMachine(element)) {
                    return true;
                }
            }
        }
        if (json.isJsonObject()) {
            for (var entry : json.getAsJsonObject().entrySet()) {
                if (namesMachine(entry.getValue())) {
                    return true;
                }
            }
        }
        return false;
    }
}
