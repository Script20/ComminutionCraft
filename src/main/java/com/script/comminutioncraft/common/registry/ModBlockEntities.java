package com.script.comminutioncraft.common.registry;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.machine.AtmosphericWaterGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.CircuitAssemblerBlockEntity;
import com.script.comminutioncraft.common.machine.CoalGranulatorBlockEntity;
import com.script.comminutioncraft.common.machine.CoalSmelterBlockEntity;
import com.script.comminutioncraft.common.machine.ElectricGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.ElectricGranulatorBlockEntity;
import com.script.comminutioncraft.common.machine.ElectricSmelterBlockEntity;
import com.script.comminutioncraft.common.machine.ElectrolyserBlockEntity;
import com.script.comminutioncraft.common.machine.EnergyBatteryBlockEntity;
import com.script.comminutioncraft.common.machine.FluidTankBlockEntity;
import com.script.comminutioncraft.common.machine.FusionReactorBlockEntity;
import com.script.comminutioncraft.common.machine.IsotopeSeparatorBlockEntity;
import com.script.comminutioncraft.common.machine.MhdGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.OrePurifierBlockEntity;
import com.script.comminutioncraft.common.machine.OreWasherBlockEntity;
import com.script.comminutioncraft.common.machine.PelletPressBlockEntity;
import com.script.comminutioncraft.common.machine.PlasmaGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.PlasmaGranulatorBlockEntity;
import com.script.comminutioncraft.common.machine.PlasmaSmelterBlockEntity;
import com.script.comminutioncraft.common.machine.ReactorPortBlockEntity;
import com.script.comminutioncraft.common.machine.TritiumBreederBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** PORT: stages 2-4 have tiers 1-4; the rest come back with their stages. */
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

    // Tier 3
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlasmaGeneratorBlockEntity>> PLASMA_GENERATOR =
            BLOCK_ENTITY_TYPES.register("plasma_generator",
                    () -> BlockEntityType.Builder.of(PlasmaGeneratorBlockEntity::new, ModBlocks.PLASMA_GENERATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidTankBlockEntity>> FLUID_TANK =
            BLOCK_ENTITY_TYPES.register("fluid_tank",
                    () -> BlockEntityType.Builder.of(FluidTankBlockEntity::new, ModBlocks.FLUID_TANK.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlasmaGranulatorBlockEntity>> PLASMA_GRANULATOR =
            BLOCK_ENTITY_TYPES.register("plasma_granulator",
                    () -> BlockEntityType.Builder.of(PlasmaGranulatorBlockEntity::new, ModBlocks.PLASMA_GRANULATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlasmaSmelterBlockEntity>> PLASMA_SMELTER =
            BLOCK_ENTITY_TYPES.register("plasma_smelter",
                    () -> BlockEntityType.Builder.of(PlasmaSmelterBlockEntity::new, ModBlocks.PLASMA_SMELTER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyBatteryBlockEntity>> PLASMA_ENERGY_BATTERY =
            BLOCK_ENTITY_TYPES.register("plasma_energy_battery",
                    () -> BlockEntityType.Builder.of(EnergyBatteryBlockEntity::plasma, ModBlocks.PLASMA_ENERGY_BATTERY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CircuitAssemblerBlockEntity>> CIRCUIT_ASSEMBLER =
            BLOCK_ENTITY_TYPES.register("circuit_assembler",
                    () -> BlockEntityType.Builder.of(CircuitAssemblerBlockEntity::new, ModBlocks.CIRCUIT_ASSEMBLER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OreWasherBlockEntity>> ORE_WASHER =
            BLOCK_ENTITY_TYPES.register("ore_washer",
                    () -> BlockEntityType.Builder.of(OreWasherBlockEntity::new, ModBlocks.ORE_WASHER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AtmosphericWaterGeneratorBlockEntity>> ATMOSPHERIC_WATER_GENERATOR =
            BLOCK_ENTITY_TYPES.register("atmospheric_water_generator",
                    () -> BlockEntityType.Builder.of(AtmosphericWaterGeneratorBlockEntity::new, ModBlocks.ATMOSPHERIC_WATER_GENERATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectrolyserBlockEntity>> ELECTROLYSER =
            BLOCK_ENTITY_TYPES.register("electrolyser",
                    () -> BlockEntityType.Builder.of(ElectrolyserBlockEntity::new, ModBlocks.ELECTROLYSER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MhdGeneratorBlockEntity>> MHD_GENERATOR =
            BLOCK_ENTITY_TYPES.register("mhd_generator",
                    () -> BlockEntityType.Builder.of(MhdGeneratorBlockEntity::new, ModBlocks.MHD_GENERATOR.get()).build(null));

    // Tier 4
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IsotopeSeparatorBlockEntity>> ISOTOPE_SEPARATOR =
            BLOCK_ENTITY_TYPES.register("isotope_separator",
                    () -> BlockEntityType.Builder.of(IsotopeSeparatorBlockEntity::new, ModBlocks.ISOTOPE_SEPARATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TritiumBreederBlockEntity>> TRITIUM_BREEDER =
            BLOCK_ENTITY_TYPES.register("tritium_breeder",
                    () -> BlockEntityType.Builder.of(TritiumBreederBlockEntity::new, ModBlocks.TRITIUM_BREEDER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PelletPressBlockEntity>> PELLET_PRESS =
            BLOCK_ENTITY_TYPES.register("pellet_press",
                    () -> BlockEntityType.Builder.of(PelletPressBlockEntity::new, ModBlocks.PELLET_PRESS.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FusionReactorBlockEntity>> FUSION_REACTOR =
            BLOCK_ENTITY_TYPES.register("fusion_reactor",
                    () -> BlockEntityType.Builder.of(FusionReactorBlockEntity::new, ModBlocks.REACTOR_CONTROLLER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ReactorPortBlockEntity>> REACTOR_PORT =
            BLOCK_ENTITY_TYPES.register("reactor_port",
                    () -> BlockEntityType.Builder.of(ReactorPortBlockEntity::new, ModBlocks.REACTOR_PORT.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OrePurifierBlockEntity>> ORE_PURIFIER =
            BLOCK_ENTITY_TYPES.register("ore_purifier",
                    () -> BlockEntityType.Builder.of(OrePurifierBlockEntity::new, ModBlocks.ORE_PURIFIER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyBatteryBlockEntity>> FUSION_ENERGY_BATTERY =
            BLOCK_ENTITY_TYPES.register("fusion_energy_battery",
                    () -> BlockEntityType.Builder.of(EnergyBatteryBlockEntity::fusion, ModBlocks.FUSION_ENERGY_BATTERY.get()).build(null));

    private ModBlockEntities() {}
}
