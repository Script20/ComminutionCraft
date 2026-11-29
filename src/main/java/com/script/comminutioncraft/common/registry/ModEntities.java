package com.script.comminutioncraft.common.registry;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.entity.BlackHoleEntity;
import com.script.comminutioncraft.common.entity.FennecFox;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The Purpleheart boats are vanilla boats of our Boat.Type (ModBoats), so only these two are ours. */
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, ComminutionCraft.MODID);

    /** A harmless black hole to look at: /summon comminutioncraft:black_hole. */
    public static final DeferredHolder<EntityType<?>, EntityType<BlackHoleEntity>> BLACK_HOLE = ENTITY_TYPES.register("black_hole",
            () -> EntityType.Builder.<BlackHoleEntity>of(BlackHoleEntity::new, MobCategory.MISC)
                    .sized(0.9F, 0.9F)
                    .clientTrackingRange(10)
                    .build("black_hole"));

    /** Fennec Fox: a small tamable desert fox (0.5 x 0.6 blocks; a vanilla fox is 0.6 x 0.7). */
    public static final DeferredHolder<EntityType<?>, EntityType<FennecFox>> FENNEC_FOX = ENTITY_TYPES.register("fennec_fox",
            () -> EntityType.Builder.<FennecFox>of(FennecFox::new, MobCategory.CREATURE)
                    .sized(0.5F, 0.6F)
                    .eyeHeight(0.5F)
                    .clientTrackingRange(8)
                    .build("fennec_fox"));

    private ModEntities() {}
}
