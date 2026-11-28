package com.script.comminutioncraft.common.registry;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.machine.CoalGranulatorBlockEntity;
import com.script.comminutioncraft.common.machine.CoalSmelterBlockEntity;
import com.script.comminutioncraft.common.machine.ElectricGranulatorBlockEntity;
import com.script.comminutioncraft.common.machine.ElectricSmelterBlockEntity;
import com.script.comminutioncraft.common.machine.ElectricGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.EnergyBatteryBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** PORT: stage 2 has tiers 1-2; the rest come back with their stages. */
public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ComminutionCraft.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoalGranulatorBlockEntity>> COAL_GRANULATOR =
            BLOCK_ENTITY_TYPES.register("coal_granulator",
                    () -> BlockEntityType.Builder.of(CoalGranulatorBlockEntity::new, ModBlocks.COAL_GRANULATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoalSmelterBlockEntity>> COAL_SMELTER =
            BLOCK_ENTITY_TYPES.register("coal_smelter",
                    () -> BlockEntityType.Builder.of(CoalSmelterBlockEntity::new, ModBlocks.COAL_SMELTER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricGranulatorBlockEntity>> ELECTRIC_GRANULATOR =
            BLOCK_ENTITY_TYPES.register("electric_granulator",
                    () -> BlockEntityType.Builder.of(ElectricGranulatorBlockEntity::new, ModBlocks.ELECTRIC_GRANULATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricSmelterBlockEntity>> ELECTRIC_SMELTER =
            BLOCK_ENTITY_TYPES.register("electric_smelter",
                    () -> BlockEntityType.Builder.of(ElectricSmelterBlockEntity::new, ModBlocks.ELECTRIC_SMELTER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricGeneratorBlockEntity>> ELECTRIC_GENERATOR =
            BLOCK_ENTITY_TYPES.register("electric_generator",
                    () -> BlockEntityType.Builder.of(ElectricGeneratorBlockEntity::new, ModBlocks.ELECTRIC_GENERATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyBatteryBlockEntity>> ENERGY_BATTERY =
            BLOCK_ENTITY_TYPES.register("energy_battery",
                    () -> BlockEntityType.Builder.of(EnergyBatteryBlockEntity::new, ModBlocks.ENERGY_BATTERY.get()).build(null));

    private ModBlockEntities() {}
}
