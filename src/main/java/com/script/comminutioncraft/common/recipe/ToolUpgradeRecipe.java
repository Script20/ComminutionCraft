package com.script.comminutioncraft.common.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.script.comminutioncraft.common.item.tool.PoweredTool;
import com.script.comminutioncraft.common.registry.ModDataComponents;
import com.script.comminutioncraft.common.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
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
 * A shaped recipe that upgrades a drill or chainsaw to the next tier: the result keeps the FE the old tool held
 * (up to its own capacity). Same JSON as {@code minecraft:crafting_shaped}, type {@code comminutioncraft:tool_upgrade}.
 */
public class ToolUpgradeRecipe extends ShapedRecipe {
    public static final MapCodec<ToolUpgradeRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(ShapedRecipe::getGroup),
            CraftingBookCategory.CODEC.fieldOf("category").orElse(CraftingBookCategory.MISC).forGetter(ShapedRecipe::category),
            ShapedRecipePattern.MAP_CODEC.forGetter(o -> o.pattern),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(o -> o.upgraded),
            Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(ShapedRecipe::showNotification)
    ).apply(i, ToolUpgradeRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ToolUpgradeRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, ShapedRecipe::getGroup,
            NeoForgeStreamCodecs.enumCodec(CraftingBookCategory.class), ShapedRecipe::category,
            ShapedRecipePattern.STREAM_CODEC, o -> o.pattern,
            ItemStack.STREAM_CODEC, o -> o.upgraded,
            ByteBufCodecs.BOOL, ShapedRecipe::showNotification,
            ToolUpgradeRecipe::new);

    private final ItemStack upgraded;

    public ToolUpgradeRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result,
                             boolean showNotification) {
        super(group, category, pattern, result, showNotification);
        this.upgraded = result;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack result = super.assemble(input, registries);
        for (int i = 0; i < input.size(); i++) {
            ItemStack old = input.getItem(i);
            if (old.getItem() instanceof PoweredTool && result.getItem() instanceof PoweredTool tool) {
                int energy = Math.min(PoweredTool.energy(old), tool.tier().capacity());
                if (energy > 0) {
                    result.set(ModDataComponents.STORED_ENERGY.get(), energy);
                }
                break;
            }
        }
        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.TOOL_UPGRADE_SERIALIZER.get();
    }
}
