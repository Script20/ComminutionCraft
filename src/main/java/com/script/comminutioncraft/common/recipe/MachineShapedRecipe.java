package com.script.comminutioncraft.common.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.script.comminutioncraft.common.registry.ModRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;

/**
 * A shaped recipe that uses a machine (e.g. the Plasma Granulator from an Electric Granulator): the machine's upgrade
 * cards come back in the grid ({@link UpgradeCards}). Same JSON as {@code minecraft:crafting_shaped}, type
 * {@code comminutioncraft:machine_shaped}; datagen picks it for every shaped recipe with a machine in it.
 */
public class MachineShapedRecipe extends ShapedRecipe {
    public static final MapCodec<MachineShapedRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(ShapedRecipe::getGroup),
            CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(ShapedRecipe::category),
            ShapedRecipePattern.MAP_CODEC.forGetter(o -> o.pattern),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(o -> o.made),
            Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(ShapedRecipe::showNotification)
    ).apply(i, MachineShapedRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, MachineShapedRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ShapedRecipe::getGroup,
            NeoForgeStreamCodecs.enumCodec(CraftingBookCategory.class), ShapedRecipe::category,
            ShapedRecipePattern.STREAM_CODEC, o -> o.pattern,
            ItemStack.STREAM_CODEC, o -> o.made,
            ByteBufCodecs.BOOL, ShapedRecipe::showNotification,
            MachineShapedRecipe::new);

    private final ItemStack made;

    public MachineShapedRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result,
                               boolean showNotification) {
        super(group, category, pattern, result, showNotification);
        this.made = result;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        return UpgradeCards.giveBack(input, super.getRemainingItems(input));
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.MACHINE_SHAPED_SERIALIZER.get();
    }
}
