package com.script.comminutioncraft.common.registry;

import com.mojang.serialization.MapCodec;
import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.recipe.AssemblingRecipe;
import com.script.comminutioncraft.common.recipe.DrillBitRecipe;
import com.script.comminutioncraft.common.recipe.FlotationRecipe;
import com.script.comminutioncraft.common.recipe.GranulatingRecipe;
import com.script.comminutioncraft.common.recipe.MachineShapedRecipe;
import com.script.comminutioncraft.common.recipe.MachineShapelessRecipe;
import com.script.comminutioncraft.common.recipe.PressingRecipe;
import com.script.comminutioncraft.common.recipe.PurifyingRecipe;
import com.script.comminutioncraft.common.recipe.SingularityRecipe;
import com.script.comminutioncraft.common.recipe.TagBlastingRecipe;
import com.script.comminutioncraft.common.recipe.TagSmeltingRecipe;
import com.script.comminutioncraft.common.recipe.ToolUpgradeRecipe;
import com.script.comminutioncraft.common.recipe.WashingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Recipe types and serializers: granulating, assembling, washing, pressing, purifying, flotation, singularity processing,
 * the tag smelting/blasting results, and the drill bit and tool upgrade crafting recipes.
 */
public final class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, ComminutionCraft.MODID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, ComminutionCraft.MODID);

    /** "comminutioncraft:granulating" — used by the Coal Granulator (and future granulators). */
    public static final DeferredHolder<RecipeType<?>, RecipeType<GranulatingRecipe>> GRANULATING_TYPE =
            RECIPE_TYPES.register("granulating", () -> RecipeType.simple(ComminutionCraft.id("granulating")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<GranulatingRecipe>> GRANULATING_SERIALIZER =
            RECIPE_SERIALIZERS.register("granulating", () -> serializer(GranulatingRecipe.CODEC, GranulatingRecipe.STREAM_CODEC));

    /** "comminutioncraft:drill_bit" — a Coal Drill + a Drill Bit = the drill with a fresh bit. */
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DrillBitRecipe>> DRILL_BIT_SERIALIZER =
            RECIPE_SERIALIZERS.register("drill_bit", () -> new SimpleCraftingRecipeSerializer<>(DrillBitRecipe::new));

    /** "comminutioncraft:tool_upgrade" — shaped; the next tier's drill / chainsaw keeps the old one's FE. */
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ToolUpgradeRecipe>> TOOL_UPGRADE_SERIALIZER =
            RECIPE_SERIALIZERS.register("tool_upgrade", () -> serializer(ToolUpgradeRecipe.MAP_CODEC, ToolUpgradeRecipe.STREAM_CODEC));

    /** "comminutioncraft:machine_shaped" / "machine_shapeless" — crafting with a machine in it; its upgrade cards come back. */
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MachineShapedRecipe>> MACHINE_SHAPED_SERIALIZER =
            RECIPE_SERIALIZERS.register("machine_shaped", () -> serializer(MachineShapedRecipe.MAP_CODEC, MachineShapedRecipe.STREAM_CODEC));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MachineShapelessRecipe>> MACHINE_SHAPELESS_SERIALIZER =
            RECIPE_SERIALIZERS.register("machine_shapeless", () -> serializer(MachineShapelessRecipe.MAP_CODEC, MachineShapelessRecipe.STREAM_CODEC));

    /** "comminutioncraft:assembling" — Circuit Assembler. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<AssemblingRecipe>> ASSEMBLING_TYPE =
            RECIPE_TYPES.register("assembling", () -> RecipeType.simple(ComminutionCraft.id("assembling")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AssemblingRecipe>> ASSEMBLING_SERIALIZER =
            RECIPE_SERIALIZERS.register("assembling", () -> serializer(AssemblingRecipe.CODEC, AssemblingRecipe.STREAM_CODEC));

    /** "comminutioncraft:washing" — Ore Washer (the 3x path). */
    public static final DeferredHolder<RecipeType<?>, RecipeType<WashingRecipe>> WASHING_TYPE =
            RECIPE_TYPES.register("washing", () -> RecipeType.simple(ComminutionCraft.id("washing")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<WashingRecipe>> WASHING_SERIALIZER =
            RECIPE_SERIALIZERS.register("washing", () -> serializer(WashingRecipe.CODEC, WashingRecipe.STREAM_CODEC));

    /** "comminutioncraft:pressing" — Pellet Press (tier 4). */
    public static final DeferredHolder<RecipeType<?>, RecipeType<PressingRecipe>> PRESSING_TYPE =
            RECIPE_TYPES.register("pressing", () -> RecipeType.simple(ComminutionCraft.id("pressing")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PressingRecipe>> PRESSING_SERIALIZER =
            RECIPE_SERIALIZERS.register("pressing", () -> serializer(PressingRecipe.CODEC, PressingRecipe.STREAM_CODEC));

    /** "comminutioncraft:purifying" — Ore Purifier (tier 4): washed -> purified ore, maybe a by-product. */
    public static final DeferredHolder<RecipeType<?>, RecipeType<PurifyingRecipe>> PURIFYING_TYPE =
            RECIPE_TYPES.register("purifying", () -> RecipeType.simple(ComminutionCraft.id("purifying")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<PurifyingRecipe>> PURIFYING_SERIALIZER =
            RECIPE_SERIALIZERS.register("purifying", () -> serializer(PurifyingRecipe.CODEC, PurifyingRecipe.STREAM_CODEC));

    /** "comminutioncraft:flotation" — Froth Flotation Cell (tier 5, the 4x step). */
    public static final DeferredHolder<RecipeType<?>, RecipeType<FlotationRecipe>> FLOTATION_TYPE =
            RECIPE_TYPES.register("flotation", () -> RecipeType.simple(ComminutionCraft.id("flotation")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<FlotationRecipe>> FLOTATION_SERIALIZER =
            RECIPE_SERIALIZERS.register("flotation", () -> serializer(FlotationRecipe.CODEC, FlotationRecipe.STREAM_CODEC));

    /** "comminutioncraft:singularity_processing" — Singularity Processor (tier 6, the 5x step). */
    public static final DeferredHolder<RecipeType<?>, RecipeType<SingularityRecipe>> SINGULARITY_TYPE =
            RECIPE_TYPES.register("singularity_processing", () -> RecipeType.simple(ComminutionCraft.id("singularity_processing")));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<SingularityRecipe>> SINGULARITY_SERIALIZER =
            RECIPE_SERIALIZERS.register("singularity_processing", () -> serializer(SingularityRecipe.CODEC, SingularityRecipe.STREAM_CODEC));

    /** Smelting / blasting whose result is an item tag, for other mods' metals (see TagResult). */
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<TagSmeltingRecipe>> TAG_SMELTING_SERIALIZER =
            RECIPE_SERIALIZERS.register("tag_smelting", () -> serializer(TagSmeltingRecipe.MAP_CODEC, TagSmeltingRecipe.STREAM_CODEC));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<TagBlastingRecipe>> TAG_BLASTING_SERIALIZER =
            RECIPE_SERIALIZERS.register("tag_blasting", () -> serializer(TagBlastingRecipe.MAP_CODEC, TagBlastingRecipe.STREAM_CODEC));

    /** 1.21.1's RecipeSerializer is an interface (26.1's is a record of the two codecs). */
    public static <T extends Recipe<?>> RecipeSerializer<T> serializer(MapCodec<T> codec, StreamCodec<RegistryFriendlyByteBuf, T> streamCodec) {
        return new RecipeSerializer<>() {
            @Override
            public MapCodec<T> codec() {
                return codec;
            }

            @Override
            public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
                return streamCodec;
            }
        };
    }

    private ModRecipes() {}
}
