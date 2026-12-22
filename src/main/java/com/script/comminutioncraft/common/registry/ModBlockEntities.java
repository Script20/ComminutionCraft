package com.script.comminutioncraft.common.registry;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.cable.EnergyCableBlockEntity;
import com.script.comminutioncraft.common.cable.FluidPipeBlockEntity;
import com.script.comminutioncraft.common.machine.AcceleratorPortBlockEntity;
import com.script.comminutioncraft.common.machine.AnnihilationGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.AntimatterElectrolyserBlockEntity;
import com.script.comminutioncraft.common.machine.AntimatterGranulatorBlockEntity;
import com.script.comminutioncraft.common.machine.AntimatterPurifierBlockEntity;
import com.script.comminutioncraft.common.machine.AntimatterSmelterBlockEntity;
import com.script.comminutioncraft.common.machine.AntimatterWasherBlockEntity;
import com.script.comminutioncraft.common.machine.AtmosphericWaterGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.CircuitAssemblerBlockEntity;
import com.script.comminutioncraft.common.machine.CoalGranulatorBlockEntity;
import com.script.comminutioncraft.common.machine.CoalSmelterBlockEntity;
import com.script.comminutioncraft.common.machine.ContainmentCellBlockEntity;
import com.script.comminutioncraft.common.machine.CreativeChestBlockEntity;
import com.script.comminutioncraft.common.machine.CreativeEnergyBatteryBlockEntity;
import com.script.comminutioncraft.common.machine.CreativeFluidTankBlockEntity;
import com.script.comminutioncraft.common.machine.ElectricGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.ElectricGranulatorBlockEntity;
import com.script.comminutioncraft.common.machine.ElectricSmelterBlockEntity;
import com.script.comminutioncraft.common.machine.ElectrolyserBlockEntity;
import com.script.comminutioncraft.common.machine.EnergyBatteryBlockEntity;
import com.script.comminutioncraft.common.machine.EventHorizonReactorBlockEntity;
import com.script.comminutioncraft.common.machine.FluidTankBlockEntity;
import com.script.comminutioncraft.common.machine.FrothFlotationCellBlockEntity;
import com.script.comminutioncraft.common.machine.FusionReactorBlockEntity;
import com.script.comminutioncraft.common.machine.HorizonPortBlockEntity;
import com.script.comminutioncraft.common.machine.IsotopeSeparatorBlockEntity;
import com.script.comminutioncraft.common.machine.MhdGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.OrePurifierBlockEntity;
import com.script.comminutioncraft.common.machine.OreWasherBlockEntity;
import com.script.comminutioncraft.common.machine.ParticleAcceleratorBlockEntity;
import com.script.comminutioncraft.common.machine.PelletPressBlockEntity;
import com.script.comminutioncraft.common.machine.PlasmaGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.PlasmaGranulatorBlockEntity;
import com.script.comminutioncraft.common.machine.PlasmaSmelterBlockEntity;
import com.script.comminutioncraft.common.machine.ReactorPortBlockEntity;
import com.script.comminutioncraft.common.machine.SingularityProcessorBlockEntity;
import com.script.comminutioncraft.common.machine.TritiumBreederBlockEntity;
import com.script.comminutioncraft.common.machine.miner.OreMinerBlockEntity;
import com.script.comminutioncraft.common.pipe.ItemPipeBlockEntity;
import com.script.comminutioncraft.common.storage.SoarynChestBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Every block entity type. */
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

    // Tier 5
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ContainmentCellBlockEntity>> CONTAINMENT_CELL =
            BLOCK_ENTITY_TYPES.register("containment_cell",
                    () -> BlockEntityType.Builder.of(ContainmentCellBlockEntity::new, ModBlocks.CONTAINMENT_CELL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParticleAcceleratorBlockEntity>> PARTICLE_ACCELERATOR =
            BLOCK_ENTITY_TYPES.register("particle_accelerator",
                    () -> BlockEntityType.Builder.of(ParticleAcceleratorBlockEntity::new, ModBlocks.ACCELERATOR_CONTROLLER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AcceleratorPortBlockEntity>> ACCELERATOR_PORT =
            BLOCK_ENTITY_TYPES.register("accelerator_port",
                    () -> BlockEntityType.Builder.of(AcceleratorPortBlockEntity::new, ModBlocks.ACCELERATOR_PORT.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AnnihilationGeneratorBlockEntity>> ANNIHILATION_GENERATOR =
            BLOCK_ENTITY_TYPES.register("annihilation_generator",
                    () -> BlockEntityType.Builder.of(AnnihilationGeneratorBlockEntity::new, ModBlocks.ANNIHILATION_GENERATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyBatteryBlockEntity>> ANTIMATTER_ENERGY_BATTERY =
            BLOCK_ENTITY_TYPES.register("antimatter_energy_battery",
                    () -> BlockEntityType.Builder.of(EnergyBatteryBlockEntity::antimatter, ModBlocks.ANTIMATTER_ENERGY_BATTERY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AntimatterGranulatorBlockEntity>> ANTIMATTER_GRANULATOR =
            BLOCK_ENTITY_TYPES.register("antimatter_granulator",
                    () -> BlockEntityType.Builder.of(AntimatterGranulatorBlockEntity::new, ModBlocks.ANTIMATTER_GRANULATOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AntimatterSmelterBlockEntity>> ANTIMATTER_SMELTER =
            BLOCK_ENTITY_TYPES.register("antimatter_smelter",
                    () -> BlockEntityType.Builder.of(AntimatterSmelterBlockEntity::new, ModBlocks.ANTIMATTER_SMELTER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FrothFlotationCellBlockEntity>> FROTH_FLOTATION_CELL =
            BLOCK_ENTITY_TYPES.register("froth_flotation_cell",
                    () -> BlockEntityType.Builder.of(FrothFlotationCellBlockEntity::new, ModBlocks.FROTH_FLOTATION_CELL.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AntimatterWasherBlockEntity>> ANTIMATTER_WASHER =
            BLOCK_ENTITY_TYPES.register("antimatter_washer",
                    () -> BlockEntityType.Builder.of(AntimatterWasherBlockEntity::new, ModBlocks.ANTIMATTER_WASHER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AntimatterElectrolyserBlockEntity>> ANTIMATTER_ELECTROLYSER =
            BLOCK_ENTITY_TYPES.register("antimatter_electrolyser",
                    () -> BlockEntityType.Builder.of(AntimatterElectrolyserBlockEntity::new, ModBlocks.ANTIMATTER_ELECTROLYSER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AntimatterPurifierBlockEntity>> ANTIMATTER_PURIFIER =
            BLOCK_ENTITY_TYPES.register("antimatter_purifier",
                    () -> BlockEntityType.Builder.of(AntimatterPurifierBlockEntity::new, ModBlocks.ANTIMATTER_PURIFIER.get()).build(null));

    // Tier 6
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EventHorizonReactorBlockEntity>> EVENT_HORIZON_REACTOR =
            BLOCK_ENTITY_TYPES.register("event_horizon_reactor",
                    () -> BlockEntityType.Builder.of(EventHorizonReactorBlockEntity::new, ModBlocks.HORIZON_CONTROLLER.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HorizonPortBlockEntity>> HORIZON_PORT =
            BLOCK_ENTITY_TYPES.register("horizon_port",
                    () -> BlockEntityType.Builder.of(HorizonPortBlockEntity::new, ModBlocks.HORIZON_PORT.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SingularityProcessorBlockEntity>> SINGULARITY_PROCESSOR =
            BLOCK_ENTITY_TYPES.register("singularity_processor",
                    () -> BlockEntityType.Builder.of(SingularityProcessorBlockEntity::new, ModBlocks.SINGULARITY_PROCESSOR.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyBatteryBlockEntity>> SINGULARITY_ENERGY_BATTERY =
            BLOCK_ENTITY_TYPES.register("singularity_energy_battery",
                    () -> BlockEntityType.Builder.of(EnergyBatteryBlockEntity::singularity, ModBlocks.SINGULARITY_ENERGY_BATTERY.get()).build(null));

    // Pipes, creative blocks, storage
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ItemPipeBlockEntity>> ITEM_PIPE =
            BLOCK_ENTITY_TYPES.register("item_pipe",
                    () -> BlockEntityType.Builder.of(ItemPipeBlockEntity::new, ModBlocks.ITEM_PIPE.get(), ModBlocks.FUSION_ITEM_PIPE.get()).build(null));

    /** Every energy cable tier: empty, so mods that look for a block entity (Flux Networks) find the cable. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyCableBlockEntity>> ENERGY_CABLE =
            BLOCK_ENTITY_TYPES.register("energy_cable",
                    () -> BlockEntityType.Builder.of(EnergyCableBlockEntity::new, ModBlocks.ENERGY_CABLE.get(), ModBlocks.FUSION_CABLE.get(),
                            ModBlocks.ANTIMATTER_CABLE.get(), ModBlocks.SINGULARITY_CABLE.get()).build(null));

    /** Fluid Pipe, Plasma Cable and Magnetic Conduit: their sides' Insert / Extract and filter settings. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidPipeBlockEntity>> FLUID_PIPE =
            BLOCK_ENTITY_TYPES.register("fluid_pipe",
                    () -> BlockEntityType.Builder.of(FluidPipeBlockEntity::new, ModBlocks.FLUID_PIPE.get(), ModBlocks.PLASMA_CABLE.get(),
                            ModBlocks.MAGNETIC_CONDUIT.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CreativeEnergyBatteryBlockEntity>> CREATIVE_ENERGY_BATTERY =
            BLOCK_ENTITY_TYPES.register("creative_energy_battery",
                    () -> BlockEntityType.Builder.of(CreativeEnergyBatteryBlockEntity::new, ModBlocks.CREATIVE_ENERGY_BATTERY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CreativeFluidTankBlockEntity>> CREATIVE_FLUID_TANK =
            BLOCK_ENTITY_TYPES.register("creative_fluid_tank",
                    () -> BlockEntityType.Builder.of(CreativeFluidTankBlockEntity::new, ModBlocks.CREATIVE_FLUID_TANK.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CreativeChestBlockEntity>> CREATIVE_CHEST =
            BLOCK_ENTITY_TYPES.register("creative_chest",
                    () -> BlockEntityType.Builder.of(CreativeChestBlockEntity::new, ModBlocks.CREATIVE_CHEST.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SoarynChestBlockEntity>> SOARYN_CHEST =
            BLOCK_ENTITY_TYPES.register("soaryn_chest",
                    () -> BlockEntityType.Builder.of(SoarynChestBlockEntity::new, ModBlocks.SOARYN_CHEST.get()).build(null));

    // Factories: the machines' own classes with 2-4 lanes
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricSmelterBlockEntity>> ELECTRIC_SMELTING_FACTORY =
            BLOCK_ENTITY_TYPES.register("electric_smelting_factory", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new ElectricSmelterBlockEntity(ModBlockEntities.ELECTRIC_SMELTING_FACTORY.get(), pos, state, 2), ModBlocks.ELECTRIC_SMELTING_FACTORY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlasmaGranulatorBlockEntity>> PLASMA_GRANULATING_FACTORY =
            BLOCK_ENTITY_TYPES.register("plasma_granulating_factory", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new PlasmaGranulatorBlockEntity(ModBlockEntities.PLASMA_GRANULATING_FACTORY.get(), pos, state, 3), ModBlocks.PLASMA_GRANULATING_FACTORY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlasmaSmelterBlockEntity>> PLASMA_SMELTING_FACTORY =
            BLOCK_ENTITY_TYPES.register("plasma_smelting_factory", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new PlasmaSmelterBlockEntity(ModBlockEntities.PLASMA_SMELTING_FACTORY.get(), pos, state, 3), ModBlocks.PLASMA_SMELTING_FACTORY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OrePurifierBlockEntity>> PURIFYING_FACTORY =
            BLOCK_ENTITY_TYPES.register("purifying_factory", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new OrePurifierBlockEntity(ModBlockEntities.PURIFYING_FACTORY.get(), pos, state, 3), ModBlocks.PURIFYING_FACTORY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AntimatterWasherBlockEntity>> ANTIMATTER_WASHING_FACTORY =
            BLOCK_ENTITY_TYPES.register("antimatter_washing_factory", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new AntimatterWasherBlockEntity(ModBlockEntities.ANTIMATTER_WASHING_FACTORY.get(), pos, state, 4), ModBlocks.ANTIMATTER_WASHING_FACTORY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AntimatterPurifierBlockEntity>> ANTIMATTER_PURIFYING_FACTORY =
            BLOCK_ENTITY_TYPES.register("antimatter_purifying_factory", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new AntimatterPurifierBlockEntity(ModBlockEntities.ANTIMATTER_PURIFYING_FACTORY.get(), pos, state, 4), ModBlocks.ANTIMATTER_PURIFYING_FACTORY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AntimatterGranulatorBlockEntity>> ANTIMATTER_GRANULATING_FACTORY =
            BLOCK_ENTITY_TYPES.register("antimatter_granulating_factory", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new AntimatterGranulatorBlockEntity(ModBlockEntities.ANTIMATTER_GRANULATING_FACTORY.get(), pos, state, 4), ModBlocks.ANTIMATTER_GRANULATING_FACTORY.get()).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AntimatterSmelterBlockEntity>> ANTIMATTER_SMELTING_FACTORY =
            BLOCK_ENTITY_TYPES.register("antimatter_smelting_factory", () -> BlockEntityType.Builder.of(
                    (pos, state) -> new AntimatterSmelterBlockEntity(ModBlockEntities.ANTIMATTER_SMELTING_FACTORY.get(), pos, state, 4), ModBlocks.ANTIMATTER_SMELTING_FACTORY.get()).build(null));

    /** One type for all five Ore Miners (the block says which tier). */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OreMinerBlockEntity>> ORE_MINER =
            BLOCK_ENTITY_TYPES.register("ore_miner", () -> BlockEntityType.Builder.of(OreMinerBlockEntity::new,
                    ModBlocks.ORE_MINERS.stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    private ModBlockEntities() {}
}
