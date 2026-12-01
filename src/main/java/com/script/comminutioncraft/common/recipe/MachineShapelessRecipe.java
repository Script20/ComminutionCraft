package com.script.comminutioncraft.common.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.script.comminutioncraft.common.registry.ModRecipes;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * A shapeless recipe that uses a machine (a machine + Factory Upgrade Kit = the factory): the machine's upgrade cards
 * come back in the grid ({@link UpgradeCards}). Same JSON as {@code minecraft:crafting_shapeless}, type
 * {@code comminutioncraft:machine_shapeless}.
 */
public class MachineShapelessRecipe extends ShapelessRecipe {
    public static final MapCodec<MachineShapelessRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Recipe.CommonInfo.MAP_CODEC.forGetter(o -> o.commonInfo),
            CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(o -> o.bookInfo),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(o -> o.made),
            Ingredient.CODEC.listOf(1, 9).fieldOf("ingredients").forGetter(o -> o.uses)
    ).apply(i, MachineShapelessRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, MachineShapelessRecipe> STREAM_CODEC = StreamCodec.composite(
            Recipe.CommonInfo.STREAM_CODEC, o -> o.commonInfo,
            CraftingRecipe.CraftingBookInfo.STREAM_CODEC, o -> o.bookInfo,
            ItemStackTemplate.STREAM_CODEC, o -> o.made,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), o -> o.uses,
            MachineShapelessRecipe::new);

    private final ItemStackTemplate made;
    private final List<Ingredient> uses;

    public MachineShapelessRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo, ItemStackTemplate result,
                                  List<Ingredient> ingredients) {
        super(commonInfo, bookInfo, result, ingredients);
        this.made = result;
        this.uses = ingredients;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        return UpgradeCards.giveBack(input, super.getRemainingItems(input));
    }

    @Override
    @SuppressWarnings("unchecked")
    public RecipeSerializer<ShapelessRecipe> getSerializer() {
        return (RecipeSerializer<ShapelessRecipe>) (RecipeSerializer<?>) ModRecipes.MACHINE_SHAPELESS_SERIALIZER.get();
    }
}
