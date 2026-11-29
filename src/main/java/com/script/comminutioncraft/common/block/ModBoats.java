package com.script.comminutioncraft.common.block;

import com.script.comminutioncraft.common.registry.ModBlocks;
import com.script.comminutioncraft.common.registry.ModItems;
import java.util.function.Supplier;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

/**
 * The Purpleheart boat type, added to vanilla's {@link Boat.Type} by NeoForge's enum extension
 * ({@code META-INF/enumextensions.json}). 1.21.1 boats are one entity type with a variant, so the Purpleheart boats are
 * vanilla boats of this type: vanilla's renderer and model layers cover it, with the textures
 * {@code comminutioncraft:textures/entity/(chest_)boat/purpleheart.png} (from the type's name).
 * (26.1: own entity types in ModEntities.) Only suppliers here: this class loads when Boat.Type does.
 */
public final class ModBoats {
    public static final EnumProxy<Boat.Type> PURPLEHEART = new EnumProxy<>(Boat.Type.class,
            (Supplier<Block>) () -> ModBlocks.PURPLEHEART.planks.get(), "comminutioncraft:purpleheart",
            (Supplier<Item>) () -> ModItems.PURPLEHEART_BOAT.get(), (Supplier<Item>) () -> ModItems.PURPLEHEART_CHEST_BOAT.get(),
            (Supplier<Item>) () -> Items.STICK, false);

    private ModBoats() {}
}
