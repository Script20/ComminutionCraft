package com.script.comminutioncraft.common.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.script.comminutioncraft.common.registry.ModRecipes;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

/**
 * A shapeless recipe that uses a machine (a machine + Factory Upgrade Kit = the factory): the machine's upgrade cards
 * come back in the grid ({@link UpgradeCards}). Same JSON as {@code minecraft:crafting_shapeless}, type
 * {@code comminutioncraft:machine_shapeless}.
 */
public class MachineShapelessRecipe extends ShapelessRecipe {
    public static final MapCodec<MachineShapelessRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(ShapelessRecipe::getGroup),
            CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(ShapelessRecipe::category),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(o -> o.made),
            Ingredient.CODEC_NONEMPTY.listOf(1, 9).fieldOf("ingredients").forGetter(ShapelessRecipe::getIngredients)
    ).apply(i, MachineShapelessRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, MachineShapelessRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ShapelessRecipe::getGroup,
            NeoForgeStreamCodecs.enumCodec(CraftingBookCategory.class), ShapelessRecipe::category,
            ItemStack.STREAM_CODEC, o -> o.made,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list()), ShapelessRecipe::getIngredients,
            MachineShapelessRecipe::new);

    private final ItemStack made;

    public MachineShapelessRecipe(String group, CraftingBookCategory category, ItemStack result, List<Ingredient> ingredients) {
        super(group, category, result, NonNullList.of(Ingredient.EMPTY, ingredients.toArray(Ingredient[]::new)));
        this.made = result;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        return UpgradeCards.giveBack(input, super.getRemainingItems(input));
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.MACHINE_SHAPELESS_SERIALIZER.get();
    }
}
