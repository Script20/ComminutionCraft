package com.script.comminutioncraft.common.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.script.comminutioncraft.common.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

/**
 * A normal furnace recipe (type minecraft:smelting, so furnaces, our smelters and JEI all use it)
 * whose result is an item tag. JSON type {@code comminutioncraft:tag_smelting}; same fields as vanilla
 * smelting, except {@code "result": {"tag": "c:ingots/tin", "count": 1}}.
 */
public class TagSmeltingRecipe extends SmeltingRecipe {
    public static final MapCodec<TagSmeltingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(TagSmeltingRecipe::getGroup),
            CookingBookCategory.CODEC.fieldOf("category").orElse(CookingBookCategory.MISC).forGetter(TagSmeltingRecipe::category),
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(o -> o.ingredient),
            TagResult.CODEC.fieldOf("result").forGetter(TagSmeltingRecipe::tagResult),
            Codec.FLOAT.fieldOf("experience").orElse(0.0F).forGetter(TagSmeltingRecipe::getExperience),
            Codec.INT.fieldOf("cookingtime").orElse(200).forGetter(TagSmeltingRecipe::getCookingTime)
    ).apply(i, TagSmeltingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, TagSmeltingRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, TagSmeltingRecipe::getGroup,
            NeoForgeStreamCodecs.enumCodec(CookingBookCategory.class), TagSmeltingRecipe::category,
            Ingredient.CONTENTS_STREAM_CODEC, o -> o.ingredient,
            TagResult.STREAM_CODEC, TagSmeltingRecipe::tagResult,
            ByteBufCodecs.FLOAT, TagSmeltingRecipe::getExperience,
            ByteBufCodecs.INT, TagSmeltingRecipe::getCookingTime,
            TagSmeltingRecipe::new);

    private final TagResult tagResult;

    public TagSmeltingRecipe(String group, CookingBookCategory category, Ingredient ingredient, TagResult result,
                             float experience, int cookingTime) {
        super(group, category, ingredient, TagResult.PLACEHOLDER, experience, cookingTime);
        this.tagResult = result;
    }

    public TagResult tagResult() {
        return tagResult;
    }

    /** Used by vanilla for the recipe book display, JEI and {@link #assemble}. */
    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return tagResult.resolve();
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return tagResult.resolve();
    }

    // Vanilla types this as RecipeSerializer<?>; ours only ever encodes this class.
    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.TAG_SMELTING_SERIALIZER.get();
    }
}
