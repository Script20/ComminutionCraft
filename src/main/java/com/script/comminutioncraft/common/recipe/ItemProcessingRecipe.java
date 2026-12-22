package com.script.comminutioncraft.common.recipe;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

/**
 * One item in, a stack out — the shape of every machine recipe here (granulating, assembling, washing). JSON:
 * <pre>
 * { "type": "comminutioncraft:...", "ingredient": "#c:raw_materials/iron", "result": { "id": "...", "count": 2 } }
 * </pre>
 * Time, FE and fluids come from the machine, not the recipe, so every recipe runs at the same flat rate per machine. An
 * optional {@code "operations"} (default 1) makes one item count as that many: a block of raw ore is 9, so it takes the
 * time, FE and fluids of nine raw ores.
 */
public abstract class ItemProcessingRecipe implements Recipe<SingleRecipeInput> {
    private final Ingredient ingredient;
    private final ItemStack result;
    private final int operations;

    protected ItemProcessingRecipe(Ingredient ingredient, ItemStack result) {
        this(ingredient, result, 1);
    }

    protected ItemProcessingRecipe(Ingredient ingredient, ItemStack result, int operations) {
        this.ingredient = ingredient;
        this.result = result;
        this.operations = operations;
    }

    protected static <R extends ItemProcessingRecipe> RecordCodecBuilder<R, Integer> operationsField() {
        return ExtraCodecs.POSITIVE_INT.optionalFieldOf("operations", 1).forGetter(ItemProcessingRecipe::getOperations);
    }

    protected static <R extends ItemProcessingRecipe> MapCodec<R> codec(Function3<Ingredient, ItemStack, Integer, R> factory) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(ItemProcessingRecipe::getIngredient),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(ItemProcessingRecipe::getResult),
                operationsField()
        ).apply(instance, factory));
    }

    protected static <R extends ItemProcessingRecipe> StreamCodec<RegistryFriendlyByteBuf, R> streamCodec(MapCodec<R> codec) {
        return ByteBufCodecs.fromCodecWithRegistries(codec.codec());
    }

    public Ingredient getIngredient() {
        return ingredient;
    }

    public ItemStack getResult() {
        return result;
    }

    /** How many normal operations one item takes (time, FE and fluids). */
    public int getOperations() {
        return operations;
    }

    /** {@link #getOperations()} of any recipe a machine runs (a smelting recipe is always one). */
    public static int operationsOf(Recipe<?> recipe) {
        return recipe instanceof ItemProcessingRecipe processing ? processing.getOperations() : 1;
    }

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredient);
    }

    // Our machines have no recipe book, so keep these recipes out of it.
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }
}
