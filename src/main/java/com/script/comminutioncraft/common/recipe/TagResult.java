package com.script.comminutioncraft.common.recipe;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * A recipe result given as an item tag (e.g. {@code c:ingots/tin}) instead of a fixed item, for metals that come
 * from whichever other mod is installed. Resolves to the tag's first item each time, so it follows datapack /
 * unification changes. Recipes using it are only loaded when the tag has items (see ModRecipeProvider).
 * <p>
 * Also reads a fixed item ({@code "item"} or {@code "id"}): unifier mods (Almost Unified in All The Mods packs) rewrite
 * {@code {"tag": ...}} results into {@code {"item": "alltheores:silver_ingot"}}, which used to fail the whole recipe.
 */
public record TagResult(Either<TagKey<Item>, Holder<Item>> source, int count) {
    private static final MapCodec<Holder<Item>> ITEM = Codec.mapEither(
            ItemStack.ITEM_NON_AIR_CODEC.fieldOf("item"), ItemStack.ITEM_NON_AIR_CODEC.fieldOf("id")
    ).xmap(Either::unwrap, Either::left);

    public static final Codec<TagResult> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.mapEither(TagKey.codec(Registries.ITEM).fieldOf("tag"), ITEM).forGetter(TagResult::source),
            Codec.intRange(1, 99).optionalFieldOf("count", 1).forGetter(TagResult::count)
    ).apply(i, TagResult::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, TagResult> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.either(ResourceLocation.STREAM_CODEC.map(id -> TagKey.create(Registries.ITEM, id), TagKey::location),
                    ByteBufCodecs.holderRegistry(Registries.ITEM)), TagResult::source,
            ByteBufCodecs.VAR_INT, TagResult::count,
            TagResult::new);

    /** What vanilla's constructors get; never shown, because the recipes override the result. */
    static final ItemStack PLACEHOLDER = new ItemStack(Items.BARRIER);

    public TagResult(TagKey<Item> tag, int count) {
        this(Either.left(tag), count);
    }

    public ItemStack resolve() {
        return source.map(tag -> {
            for (Holder<Item> item : BuiltInRegistries.ITEM.getTagOrEmpty(tag)) {
                return new ItemStack(item, count);
            }
            return PLACEHOLDER.copy();
        }, item -> new ItemStack(item, count));
    }
}
