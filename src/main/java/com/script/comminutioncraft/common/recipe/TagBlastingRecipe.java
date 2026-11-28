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
import net.minecraft.world.item.crafting.BlastingRecipe;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

/** Blast furnace twin of {@link TagSmeltingRecipe} (type minecraft:blasting, JSON type comminutioncraft:tag_blasting). */
public class TagBlastingRecipe extends BlastingRecipe {
    public static final MapCodec<TagBlastingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(TagBlastingRecipe::getGroup),
            CookingBookCategory.CODEC.fieldOf("category").orElse(CookingBookCategory.MISC).forGetter(TagBlastingRecipe::category),
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(o -> o.ingredient),
            TagResult.CODEC.fieldOf("result").forGetter(TagBlastingRecipe::tagResult),
            Codec.FLOAT.fieldOf("experience").orElse(0.0F).forGetter(TagBlastingRecipe::getExperience),
            Codec.INT.fieldOf("cookingtime").orElse(100).forGetter(TagBlastingRecipe::getCookingTime)
    ).apply(i, TagBlastingRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, TagBlastingRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, TagBlastingRecipe::getGroup,
            NeoForgeStreamCodecs.enumCodec(CookingBookCategory.class), TagBlastingRecipe::category,
            Ingredient.CONTENTS_STREAM_CODEC, o -> o.ingredient,
            TagResult.STREAM_CODEC, TagBlastingRecipe::tagResult,
            ByteBufCodecs.FLOAT, TagBlastingRecipe::getExperience,
            ByteBufCodecs.INT, TagBlastingRecipe::getCookingTime,
            TagBlastingRecipe::new);

    private final TagResult tagResult;

    public TagBlastingRecipe(String group, CookingBookCategory category, Ingredient ingredient, TagResult result,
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
        return ModRecipes.TAG_BLASTING_SERIALIZER.get();
    }
}
