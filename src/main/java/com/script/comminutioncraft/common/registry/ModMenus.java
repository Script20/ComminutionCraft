package com.script.comminutioncraft.common.registry;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.cable.FluidPipeMenu;
import com.script.comminutioncraft.common.machine.AnnihilationGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.AtmosphericWaterGeneratorMenu;
import com.script.comminutioncraft.common.machine.CreativeChestMenu;
import com.script.comminutioncraft.common.machine.CreativeFluidTankMenu;
import com.script.comminutioncraft.common.machine.ElectricGeneratorMenu;
import com.script.comminutioncraft.common.machine.ElectricMachineMenu;
import com.script.comminutioncraft.common.machine.ElectrolyserBlockEntity;
import com.script.comminutioncraft.common.machine.EnergyBatteryMenu;
import com.script.comminutioncraft.common.machine.EventHorizonMenu;
import com.script.comminutioncraft.common.machine.FactoryMenu;
import com.script.comminutioncraft.common.machine.FluidMachineMenu;
import com.script.comminutioncraft.common.machine.FrothFlotationCellMenu;
import com.script.comminutioncraft.common.machine.FuelMachineMenu;
import com.script.comminutioncraft.common.machine.FusionReactorMenu;
import com.script.comminutioncraft.common.machine.IsotopeSeparatorBlockEntity;
import com.script.comminutioncraft.common.machine.MhdGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.OrePurifierMenu;
import com.script.comminutioncraft.common.machine.OreWasherMenu;
import com.script.comminutioncraft.common.machine.ParticleAcceleratorMenu;
import com.script.comminutioncraft.common.machine.PelletPressMenu;
import com.script.comminutioncraft.common.machine.PlasmaGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.PlasmaMachineMenu;
import com.script.comminutioncraft.common.machine.SideConfigMenu;
import com.script.comminutioncraft.common.machine.SingularityProcessorMenu;
import com.script.comminutioncraft.common.machine.TritiumBreederBlockEntity;
import com.script.comminutioncraft.common.machine.miner.OreMinerMenu;
import com.script.comminutioncraft.common.pipe.ItemPipeMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Every menu type. */
public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ComminutionCraft.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<FuelMachineMenu>> COAL_GRANULATOR =
            MENUS.register("coal_granulator", () -> new MenuType<>(FuelMachineMenu::clientGranulator, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<FuelMachineMenu>> COAL_SMELTER =
            MENUS.register("coal_smelter", () -> new MenuType<>(FuelMachineMenu::clientSmelter, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<ElectricMachineMenu>> ELECTRIC_GRANULATOR =
            MENUS.register("electric_granulator", () -> new MenuType<>(ElectricMachineMenu::clientGranulator, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<ElectricMachineMenu>> ELECTRIC_SMELTER =
            MENUS.register("electric_smelter", () -> new MenuType<>(ElectricMachineMenu::clientSmelter, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<ElectricGeneratorMenu>> ELECTRIC_GENERATOR =
            MENUS.register("electric_generator", () -> new MenuType<>(ElectricGeneratorMenu::client, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<EnergyBatteryMenu>> ENERGY_BATTERY =
            MENUS.register("energy_battery", () -> new MenuType<>(EnergyBatteryMenu::client, FeatureFlags.VANILLA_SET));

    // Tier 3
    public static final DeferredHolder<MenuType<?>, MenuType<FluidMachineMenu>> PLASMA_GENERATOR = MENUS.register("plasma_generator",
            () -> new MenuType<>((id, inventory) -> FluidMachineMenu.client(ModMenus.PLASMA_GENERATOR.get(), id, inventory,
                    PlasmaGeneratorBlockEntity.TANK_COUNT), FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<AtmosphericWaterGeneratorMenu>> ATMOSPHERIC_WATER_GENERATOR =
            MENUS.register("atmospheric_water_generator", () -> new MenuType<>(AtmosphericWaterGeneratorMenu::client, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<FluidMachineMenu>> ELECTROLYSER = MENUS.register("electrolyser",
            () -> new MenuType<>((id, inventory) -> FluidMachineMenu.client(ModMenus.ELECTROLYSER.get(), id, inventory,
                    ElectrolyserBlockEntity.TANK_COUNT), FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<FluidMachineMenu>> MHD_GENERATOR = MENUS.register("mhd_generator",
            () -> new MenuType<>((id, inventory) -> FluidMachineMenu.client(ModMenus.MHD_GENERATOR.get(), id, inventory,
                    MhdGeneratorBlockEntity.TANK_COUNT), FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<ElectricMachineMenu>> PLASMA_GRANULATOR =
            MENUS.register("plasma_granulator", () -> new MenuType<>(ElectricMachineMenu::clientPlasmaGranulator, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<ElectricMachineMenu>> PLASMA_SMELTER =
            MENUS.register("plasma_smelter", () -> new MenuType<>(ElectricMachineMenu::clientPlasmaSmelter, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<EnergyBatteryMenu>> PLASMA_ENERGY_BATTERY =
            MENUS.register("plasma_energy_battery", () -> new MenuType<>(EnergyBatteryMenu::clientPlasma, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<PlasmaMachineMenu>> CIRCUIT_ASSEMBLER =
            MENUS.register("circuit_assembler", () -> new MenuType<>(PlasmaMachineMenu::clientAssembler, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<OreWasherMenu>> ORE_WASHER =
            MENUS.register("ore_washer", () -> new MenuType<>(OreWasherMenu::client, FeatureFlags.VANILLA_SET));

    // Tier 4
    public static final DeferredHolder<MenuType<?>, MenuType<FluidMachineMenu>> ISOTOPE_SEPARATOR = MENUS.register("isotope_separator",
            () -> new MenuType<>((id, inventory) -> FluidMachineMenu.client(ModMenus.ISOTOPE_SEPARATOR.get(), id, inventory,
                    IsotopeSeparatorBlockEntity.TANK_COUNT), FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<FluidMachineMenu>> TRITIUM_BREEDER = MENUS.register("tritium_breeder",
            () -> new MenuType<>((id, inventory) -> FluidMachineMenu.client(ModMenus.TRITIUM_BREEDER.get(), id, inventory,
                    TritiumBreederBlockEntity.TANK_COUNT), FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<PelletPressMenu>> PELLET_PRESS =
            MENUS.register("pellet_press", () -> new MenuType<>(PelletPressMenu::client, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<FusionReactorMenu>> FUSION_REACTOR =
            MENUS.register("reactor_controller", () -> new MenuType<>(FusionReactorMenu::client, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<EnergyBatteryMenu>> FUSION_ENERGY_BATTERY =
            MENUS.register("fusion_energy_battery", () -> new MenuType<>(EnergyBatteryMenu::clientFusion, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<OrePurifierMenu>> ORE_PURIFIER =
            MENUS.register("ore_purifier", () -> new MenuType<>(OrePurifierMenu::client, FeatureFlags.VANILLA_SET));

    // Tier 5
    public static final DeferredHolder<MenuType<?>, MenuType<ParticleAcceleratorMenu>> PARTICLE_ACCELERATOR =
            MENUS.register("accelerator_controller", () -> new MenuType<>(ParticleAcceleratorMenu::client, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<FluidMachineMenu>> ANNIHILATION_GENERATOR = MENUS.register("annihilation_generator",
            () -> new MenuType<>((id, inventory) -> FluidMachineMenu.client(ModMenus.ANNIHILATION_GENERATOR.get(), id, inventory,
                    AnnihilationGeneratorBlockEntity.TANK_COUNT), FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<EnergyBatteryMenu>> ANTIMATTER_ENERGY_BATTERY =
            MENUS.register("antimatter_energy_battery", () -> new MenuType<>(EnergyBatteryMenu::clientAntimatter, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<ElectricMachineMenu>> ANTIMATTER_GRANULATOR =
            MENUS.register("antimatter_granulator", () -> new MenuType<>(ElectricMachineMenu::clientAntimatterGranulator, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<ElectricMachineMenu>> ANTIMATTER_SMELTER =
            MENUS.register("antimatter_smelter", () -> new MenuType<>(ElectricMachineMenu::clientAntimatterSmelter, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<OreWasherMenu>> ANTIMATTER_WASHER =
            MENUS.register("antimatter_washer", () -> new MenuType<>(OreWasherMenu::clientAntimatter, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<FluidMachineMenu>> ANTIMATTER_ELECTROLYSER = MENUS.register("antimatter_electrolyser",
            () -> new MenuType<>((id, inventory) -> FluidMachineMenu.client(ModMenus.ANTIMATTER_ELECTROLYSER.get(), id, inventory,
                    ElectrolyserBlockEntity.TANK_COUNT), FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<OrePurifierMenu>> ANTIMATTER_PURIFIER =
            MENUS.register("antimatter_purifier", () -> new MenuType<>(OrePurifierMenu::clientAntimatter, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<FrothFlotationCellMenu>> FROTH_FLOTATION_CELL =
            MENUS.register("froth_flotation_cell", () -> new MenuType<>(FrothFlotationCellMenu::client, FeatureFlags.VANILLA_SET));

    // Tier 6
    public static final DeferredHolder<MenuType<?>, MenuType<EventHorizonMenu>> EVENT_HORIZON =
            MENUS.register("horizon_controller", () -> new MenuType<>(EventHorizonMenu::client, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<SingularityProcessorMenu>> SINGULARITY_PROCESSOR =
            MENUS.register("singularity_processor", () -> new MenuType<>(SingularityProcessorMenu::client, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<EnergyBatteryMenu>> SINGULARITY_ENERGY_BATTERY =
            MENUS.register("singularity_energy_battery", () -> new MenuType<>(EnergyBatteryMenu::clientSingularity, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<MenuType<?>, MenuType<CreativeFluidTankMenu>> CREATIVE_FLUID_TANK =
            MENUS.register("creative_fluid_tank", () -> new MenuType<>(CreativeFluidTankMenu::client, FeatureFlags.VANILLA_SET));

    /** Opened with the pipe's position and the clicked side (see ItemPipeBlock.useWithoutItem). */
    public static final DeferredHolder<MenuType<?>, MenuType<ItemPipeMenu>> ITEM_PIPE =
            MENUS.register("item_pipe", () -> IMenuTypeExtension.create(ItemPipeMenu::client));
    /** Opened with the pipe's position and the clicked side (see FluidPipeBlock.useWithoutItem). */
    public static final DeferredHolder<MenuType<?>, MenuType<FluidPipeMenu>> FLUID_PIPE =
            MENUS.register("fluid_pipe", () -> IMenuTypeExtension.create(FluidPipeMenu::client));
    /** Just the side config cube (Fluid Tank, Containment Cell, Creative Energy Battery); opened with SideConfigMenu.open. */
    public static final DeferredHolder<MenuType<?>, MenuType<SideConfigMenu>> SIDE_CONFIG =
            MENUS.register("side_config", () -> IMenuTypeExtension.create(SideConfigMenu::client));

    public static final DeferredHolder<MenuType<?>, MenuType<CreativeChestMenu>> CREATIVE_CHEST =
            MENUS.register("creative_chest", () -> new MenuType<>(CreativeChestMenu::client, FeatureFlags.VANILLA_SET));

    /** Opened with the factory's layout (lanes, fluid gauge, by-product, block id; see ElectricMachineBlockEntity). */
    public static final DeferredHolder<MenuType<?>, MenuType<FactoryMenu>> FACTORY =
            MENUS.register("factory", () -> IMenuTypeExtension.create(FactoryMenu::client));

    /** Opened with the miner's tier (see OreMinerBlock). */
    public static final DeferredHolder<MenuType<?>, MenuType<OreMinerMenu>> ORE_MINER =
            MENUS.register("ore_miner", () -> IMenuTypeExtension.create(OreMinerMenu::client));

    private ModMenus() {}
}
