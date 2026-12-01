package com.script.comminutioncraft.common.data;

import com.script.comminutioncraft.common.machine.MachineBlock;
import com.script.comminutioncraft.common.recipe.MachineShapedRecipe;
import com.script.comminutioncraft.common.recipe.MachineShapelessRecipe;
import java.util.List;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.jetbrains.annotations.Nullable;

/**
 * Wraps the recipe output: a plain shaped / shapeless recipe with one of our machines among its ingredients is written
 * as {@link MachineShapedRecipe} / {@link MachineShapelessRecipe} instead (same JSON, own type), so crafting it gives
 * the machine's upgrade cards back. Every other recipe passes through untouched.
 */
final class MachineRecipeOutput implements RecipeOutput {
    private final RecipeOutput output;

    MachineRecipeOutput(RecipeOutput output) {
        this.output = output;
    }

    @Override
    public void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions) {
        output.accept(id, convert(recipe), advancement, conditions);
    }

    @Override
    public Advancement.Builder advancement() {
        return output.advancement();
    }

    private static Recipe<?> convert(Recipe<?> recipe) {
        if (recipe.getClass() == ShapedRecipe.class && usesMachine(recipe.getIngredients())) {
            ShapedRecipe shaped = (ShapedRecipe) recipe;
            return new MachineShapedRecipe(shaped.getGroup(), shaped.category(), shaped.pattern,
                    shaped.getResultItem(RegistryAccess.EMPTY), shaped.showNotification());
        }
        if (recipe.getClass() == ShapelessRecipe.class && usesMachine(recipe.getIngredients())) {
            ShapelessRecipe shapeless = (ShapelessRecipe) recipe;
            return new MachineShapelessRecipe(shapeless.getGroup(), shapeless.category(),
                    shapeless.getResultItem(RegistryAccess.EMPTY), shapeless.getIngredients());
        }
        return recipe;
    }

    /** Whether any plain item ingredient is one of our machines (tags never name one, and aren't bound in datagen). */
    private static boolean usesMachine(List<Ingredient> ingredients) {
        for (Ingredient ingredient : ingredients) {
            if (ingredient.isCustom()) {
                continue;
            }
            for (Ingredient.Value value : ingredient.getValues()) {
                if (value instanceof Ingredient.ItemValue item && item.item().getItem() instanceof BlockItem block
                        && block.getBlock() instanceof MachineBlock) {
                    return true;
                }
            }
        }
        return false;
    }
}
