package com.script.comminutioncraft.gametest;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.mojang.authlib.GameProfile;
import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.cable.CableConnection;
import com.script.comminutioncraft.common.cable.ConduitBlock;
import com.script.comminutioncraft.common.cable.EnergyCableBlock;
import com.script.comminutioncraft.common.cable.EnergyCableBlockEntity;
import com.script.comminutioncraft.common.cable.FluidPipeBlock;
import com.script.comminutioncraft.common.cable.FluidPipeBlockEntity;
import com.script.comminutioncraft.common.cable.FluidPipeMenu;
import com.script.comminutioncraft.common.config.MachineConfig;
import com.script.comminutioncraft.common.data.ModWorldGen;
import com.script.comminutioncraft.common.data.ProcessedMetal;
import com.script.comminutioncraft.common.energy.MachineEnergyStorage;
import com.script.comminutioncraft.common.entity.FennecFox;
import com.script.comminutioncraft.common.item.WrenchItem;
import com.script.comminutioncraft.common.item.WrenchMode;
import com.script.comminutioncraft.common.item.tool.DrillItem;
import com.script.comminutioncraft.common.item.tool.PoweredTool;
import com.script.comminutioncraft.common.item.tool.ToolTier;
import com.script.comminutioncraft.common.machine.AcceleratorPortBlock;
import com.script.comminutioncraft.common.machine.AnnihilationGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.AntimatterPurifierBlockEntity;
import com.script.comminutioncraft.common.machine.AntimatterWasherBlockEntity;
import com.script.comminutioncraft.common.machine.AtmosphericWaterGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.CircuitAssemblerBlockEntity;
import com.script.comminutioncraft.common.machine.ContainmentCellBlockEntity;
import com.script.comminutioncraft.common.machine.CreativeChestBlockEntity;
import com.script.comminutioncraft.common.machine.CreativeChestMenu;
import com.script.comminutioncraft.common.machine.CreativeEnergyBatteryBlockEntity;
import com.script.comminutioncraft.common.machine.CreativeFluidTankBlockEntity;
import com.script.comminutioncraft.common.machine.CreativeFluidTankMenu;
import com.script.comminutioncraft.common.machine.ElectricGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.ElectricMachineBlockEntity;
import com.script.comminutioncraft.common.machine.ElectrolyserBlockEntity;
import com.script.comminutioncraft.common.machine.EnergyBatteryBlock;
import com.script.comminutioncraft.common.machine.EnergyBatteryBlockEntity;
import com.script.comminutioncraft.common.machine.EventHorizonReactorBlockEntity;
import com.script.comminutioncraft.common.machine.Factories;
import com.script.comminutioncraft.common.machine.FluidMachineBlockEntity;
import com.script.comminutioncraft.common.machine.FluidMachineMenu;
import com.script.comminutioncraft.common.machine.FluidTankBlockEntity;
import com.script.comminutioncraft.common.machine.FrothFlotationCellBlockEntity;
import com.script.comminutioncraft.common.machine.FuelMachineBlockEntity;
import com.script.comminutioncraft.common.machine.FusionReactorBlockEntity;
import com.script.comminutioncraft.common.machine.IsotopeSeparatorBlockEntity;
import com.script.comminutioncraft.common.machine.MachineBlock;
import com.script.comminutioncraft.common.machine.MhdGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.OrePurifierBlockEntity;
import com.script.comminutioncraft.common.machine.OreWasherBlockEntity;
import com.script.comminutioncraft.common.machine.ParticleAcceleratorBlockEntity;
import com.script.comminutioncraft.common.machine.PelletPressBlockEntity;
import com.script.comminutioncraft.common.machine.PlasmaGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.PlasmaMachineBlockEntity;
import com.script.comminutioncraft.common.machine.ReactorPortBlockEntity;
import com.script.comminutioncraft.common.machine.SideConfigMenu;
import com.script.comminutioncraft.common.machine.SingularityProcessorBlockEntity;
import com.script.comminutioncraft.common.machine.TickingMachine;
import com.script.comminutioncraft.common.machine.TritiumBreederBlockEntity;
import com.script.comminutioncraft.common.machine.control.ControllableMenu;
import com.script.comminutioncraft.common.machine.control.MachineControls;
import com.script.comminutioncraft.common.machine.control.MachineSettings;
import com.script.comminutioncraft.common.machine.control.RedstoneMode;
import com.script.comminutioncraft.common.machine.control.RelativeSide;
import com.script.comminutioncraft.common.machine.control.SideMode;
import com.script.comminutioncraft.common.machine.miner.OreMinerBlockEntity;
import com.script.comminutioncraft.common.machine.upgrade.MachineUpgrades;
import com.script.comminutioncraft.common.machine.upgrade.UpgradeType;
import com.script.comminutioncraft.common.pipe.ItemPipeBlock;
import com.script.comminutioncraft.common.pipe.ItemPipeBlockEntity;
import com.script.comminutioncraft.common.pipe.ItemPipeMenu;
import com.script.comminutioncraft.common.pipe.PipeSide;
import com.script.comminutioncraft.common.recipe.DrillBitRecipe;
import com.script.comminutioncraft.common.recipe.ItemProcessingRecipe;
import com.script.comminutioncraft.common.recipe.TagResult;
import com.script.comminutioncraft.common.recipe.TagSmeltingRecipe;
import com.script.comminutioncraft.common.registry.ModBlocks;
import com.script.comminutioncraft.common.registry.ModDataComponents;
import com.script.comminutioncraft.common.registry.ModDataMaps;
import com.script.comminutioncraft.common.registry.ModEntities;
import com.script.comminutioncraft.common.registry.ModFluids;
import com.script.comminutioncraft.common.registry.ModItems;
import com.script.comminutioncraft.common.registry.ModRecipes;
import com.script.comminutioncraft.common.storage.SoarynChestBlockEntity;
import io.netty.buffer.Unpooled;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

/**
 * Server-side checks for the tier-2 power system. Run with {@code gradlew runGameTestServer}
 * (or {@code /test runall} in a dev client). Every test builds on a 5x3x5 stone floor
 * (data/comminutioncraft/structure/gametest/floor_5x3x5.nbt, made by tools/gen_test_structure.py);
 * blocks go at y = 1 along z = 2.
 */
public final class ModGameTests {
    public static final DeferredRegister<Consumer<GameTestHelper>> TEST_FUNCTIONS =
            DeferredRegister.create(Registries.TEST_FUNCTION, ComminutionCraft.MODID);

    private static final Identifier FLOOR = ComminutionCraft.id("gametest/floor_5x3x5");
    /** Room for the 7x7x7 Event Horizon Reactor (tests named horizon_*) and for tall trees (tall_*). */
    private static final Identifier BIG_FLOOR = ComminutionCraft.id("gametest/floor_9x10x9");

    static {
        TEST_FUNCTIONS.register("generator_powers_machine_through_cable", () -> ModGameTests::generatorPowersMachineThroughCable);
        TEST_FUNCTIONS.register("generator_powers_adjacent_granulator", () -> ModGameTests::generatorPowersAdjacentGranulator);
        TEST_FUNCTIONS.register("wrench_cuts_and_restores_cable", () -> ModGameTests::wrenchCutsAndRestoresCable);
        TEST_FUNCTIONS.register("wrench_rotates_machine", () -> ModGameTests::wrenchRotatesMachine);
        TEST_FUNCTIONS.register("lava_gets_volcanic_basalt_crust", () -> ModGameTests::lavaGetsVolcanicBasaltCrust);
        TEST_FUNCTIONS.register("no_crust_without_lava", () -> ModGameTests::noCrustWithoutLava);
        TEST_FUNCTIONS.register("tag_smelting_gives_tag_item", () -> ModGameTests::tagSmeltingGivesTagItem);
        TEST_FUNCTIONS.register("unified_recipe_results_load", () -> ModGameTests::unifiedRecipeResultsLoad);
        TEST_FUNCTIONS.register("redstone_high_waits_for_signal", () -> ModGameTests::redstoneHighWaitsForSignal);
        TEST_FUNCTIONS.register("side_config_follows_rotation", () -> ModGameTests::sideConfigFollowsRotation);
        TEST_FUNCTIONS.register("wrench_configure_cycles_face", () -> ModGameTests::wrenchConfigureCyclesFace);
        TEST_FUNCTIONS.register("battery_passes_power_on", () -> ModGameTests::batteryPassesPowerOn);
        TEST_FUNCTIONS.register("pickaxe_drop_forgets_settings", () -> ModGameTests::pickaxeDropForgetsSettings);
        TEST_FUNCTIONS.register("wrench_pickup_keeps_settings", () -> ModGameTests::wrenchPickupKeepsSettings);
        TEST_FUNCTIONS.register("wrench_acts_before_machine_gui", () -> ModGameTests::wrenchActsBeforeMachineGui);
        TEST_FUNCTIONS.register("soaryn_chest_takes_inventory", () -> ModGameTests::soarynChestTakesInventory);
        TEST_FUNCTIONS.register("config_changes_apply", () -> ModGameTests::configChangesApply);
        TEST_FUNCTIONS.register("water_generator_uses_sources", () -> ModGameTests::waterGeneratorUsesSources);
        TEST_FUNCTIONS.register("water_generator_needs_sources", () -> ModGameTests::waterGeneratorNeedsSources);
        TEST_FUNCTIONS.register("antimatter_electrolyser_is_four_times", () -> ModGameTests::antimatterElectrolyserIsFourTimes);
        TEST_FUNCTIONS.register("filter_doubles_water", () -> ModGameTests::filterDoublesWater);
        TEST_FUNCTIONS.register("pipe_carries_water_to_tank", () -> ModGameTests::pipeCarriesWaterToTank);
        TEST_FUNCTIONS.register("humidity_follows_biome", () -> ModGameTests::humidityFollowsBiome);
        TEST_FUNCTIONS.register("power_chain_makes_energy", () -> ModGameTests::powerChainMakesEnergy);
        TEST_FUNCTIONS.register("wrench_pickup_keeps_tank_fluid", () -> ModGameTests::wrenchPickupKeepsTankFluid);
        TEST_FUNCTIONS.register("pipes_and_cables_dont_join", () -> ModGameTests::pipesAndCablesDontJoin);
        TEST_FUNCTIONS.register("side_change_reconnects_cable", () -> ModGameTests::sideChangeReconnectsCable);
        TEST_FUNCTIONS.register("plasma_granulator_runs_on_fe", () -> ModGameTests::plasmaGranulatorRunsOnFe);
        TEST_FUNCTIONS.register("oxygen_leaves_by_byproduct_face", () -> ModGameTests::oxygenLeavesByByproductFace);
        TEST_FUNCTIONS.register("energy_cable_caps_per_tick", () -> ModGameTests::energyCableCapsPerTick);
        TEST_FUNCTIONS.register("cable_gives_full_share_to_hungry_machine", () -> ModGameTests::cableGivesFullShareToHungryMachine);
        TEST_FUNCTIONS.register("plasma_cable_carries_only_plasma", () -> ModGameTests::plasmaCableCarriesOnlyPlasma);
        TEST_FUNCTIONS.register("plasma_cable_joins_tank_output", () -> ModGameTests::plasmaCableJoinsTankOutput);
        TEST_FUNCTIONS.register("containment_cell_holds_only_antimatter", () -> ModGameTests::containmentCellHoldsOnlyAntimatter);
        TEST_FUNCTIONS.register("magnetic_conduit_carries_only_antimatter", () -> ModGameTests::magneticConduitCarriesOnlyAntimatter);
        TEST_FUNCTIONS.register("cable_tiers_dont_join", () -> ModGameTests::cableTiersDontJoin);
        TEST_FUNCTIONS.register("circuit_assembler_makes_plasma_circuit", () -> ModGameTests::circuitAssemblerMakesPlasmaCircuit);
        TEST_FUNCTIONS.register("ore_washer_triples_with_water", () -> ModGameTests::oreWasherTriplesWithWater);
        TEST_FUNCTIONS.register("electric_granulator_takes_washed_ore", () -> ModGameTests::electricGranulatorTakesWashedOre);
        TEST_FUNCTIONS.register("coal_granulator_refuses_washed_ore", () -> ModGameTests::coalGranulatorRefusesWashedOre);
        TEST_FUNCTIONS.register("machines_push_into_the_next", () -> ModGameTests::machinesPushIntoTheNext);
        TEST_FUNCTIONS.register("separator_and_breeder_make_fusion_fuel", () -> ModGameTests::separatorAndBreederMakeFusionFuel);
        TEST_FUNCTIONS.register("pellet_press_makes_a_pellet", () -> ModGameTests::pelletPressMakesAPellet);
        TEST_FUNCTIONS.register("assembler_forges_reactor_parts", () -> ModGameTests::assemblerForgesReactorParts);
        TEST_FUNCTIONS.register("reactor_forms_and_unforms", () -> ModGameTests::reactorFormsAndUnforms);
        TEST_FUNCTIONS.register("reactor_burns_pellets_for_fe", () -> ModGameTests::reactorBurnsPelletsForFe);
        TEST_FUNCTIONS.register("ore_purifier_purifies_with_oxygen", () -> ModGameTests::orePurifierPurifiesWithOxygen);
        TEST_FUNCTIONS.register("granulator_takes_purified_ore", () -> ModGameTests::granulatorTakesPurifiedOre);
        TEST_FUNCTIONS.register("creative_battery_powers_every_side", () -> ModGameTests::creativeBatteryPowersEverySide);
        TEST_FUNCTIONS.register("creative_battery_side_config", () -> ModGameTests::creativeBatterySideConfig);
        TEST_FUNCTIONS.register("creative_tank_fills_and_stays_full", () -> ModGameTests::creativeTankFillsAndStaysFull);
        TEST_FUNCTIONS.register("creative_chest_picks_and_fills", () -> ModGameTests::creativeChestPicksAndFills);
        TEST_FUNCTIONS.register("item_pipe_extracts_with_redstone", () -> ModGameTests::itemPipeExtractsWithRedstone);
        TEST_FUNCTIONS.register("item_pipe_filter_round_robin", () -> ModGameTests::itemPipeFilterRoundRobin);
        TEST_FUNCTIONS.register("item_pipe_circuit_sizes_the_filter", () -> ModGameTests::itemPipeCircuitSizesTheFilter);
        TEST_FUNCTIONS.register("singularity_tool_stats", () -> ModGameTests::singularityToolStats);
        TEST_FUNCTIONS.register("fluid_pipe_extracts_with_redstone", () -> ModGameTests::fluidPipeExtractsWithRedstone);
        TEST_FUNCTIONS.register("fluid_pipe_filter_round_robin", () -> ModGameTests::fluidPipeFilterRoundRobin);
        TEST_FUNCTIONS.register("fluid_pipe_insert_side_filters", () -> ModGameTests::fluidPipeInsertSideFilters);
        TEST_FUNCTIONS.register("fluid_tank_menu_sets_sides", () -> ModGameTests::fluidTankMenuSetsSides);
        TEST_FUNCTIONS.register("item_pipe_wrench_cycles_mode", () -> ModGameTests::itemPipeWrenchCyclesMode);
        TEST_FUNCTIONS.register("item_pipe_stuffed_then_recovers", () -> ModGameTests::itemPipeStuffedThenRecovers);
        TEST_FUNCTIONS.register("item_pipe_pulls_only_what_fits", () -> ModGameTests::itemPipePullsOnlyWhatFits);
        TEST_FUNCTIONS.register("item_pipe_goes_round_the_slots", () -> ModGameTests::itemPipeGoesRoundTheSlots);
        TEST_FUNCTIONS.register("item_pipe_empties_a_slot_before_the_next", () -> ModGameTests::itemPipeEmptiesASlotBeforeTheNext);
        TEST_FUNCTIONS.register("item_pipe_tops_up_from_the_next_slot", () -> ModGameTests::itemPipeTopsUpFromTheNextSlot);
        TEST_FUNCTIONS.register("fusion_item_pipe_moves_instantly", () -> ModGameTests::fusionItemPipeMovesInstantly);
        TEST_FUNCTIONS.register("fusion_item_pipe_keeps_to_itself", () -> ModGameTests::fusionItemPipeKeepsToItself);
        TEST_FUNCTIONS.register("wrench_picks_up_any_mod_block", () -> ModGameTests::wrenchPicksUpAnyModBlock);
        TEST_FUNCTIONS.register("energy_cable_straight_or_node", () -> ModGameTests::energyCableStraightOrNode);
        TEST_FUNCTIONS.register("creative_chest_endless_takes_nothing", () -> ModGameTests::creativeChestEndless);
        TEST_FUNCTIONS.register("creative_chest_feeds_item_pipes", () -> ModGameTests::creativeChestFeedsItemPipes);
        TEST_FUNCTIONS.register("accelerator_ring_forms_and_unforms", () -> ModGameTests::acceleratorRingFormsAndUnforms);
        TEST_FUNCTIONS.register("accelerator_makes_antimatter", () -> ModGameTests::acceleratorMakesAntimatter);
        TEST_FUNCTIONS.register("wrench_switches_multiblock_ports", () -> ModGameTests::wrenchSwitchesMultiblockPorts);
        TEST_FUNCTIONS.register("reactor_port_is_input_or_output", () -> ModGameTests::reactorPortIsInputOrOutput);
        TEST_FUNCTIONS.register("old_reactor_ports_convert", () -> ModGameTests::oldReactorPortsConvert);
        TEST_FUNCTIONS.register("annihilation_generator_charges_battery", () -> ModGameTests::annihilationGeneratorChargesBattery);
        TEST_FUNCTIONS.register("assembler_makes_antimatter_circuit", () -> ModGameTests::assemblerMakesAntimatterCircuit);
        TEST_FUNCTIONS.register("flotation_cell_makes_concentrate", () -> ModGameTests::flotationCellMakesConcentrate);
        TEST_FUNCTIONS.register("raw_blocks_give_nine_times_as_much", () -> ModGameTests::rawBlocksGiveNineTimesAsMuch);
        TEST_FUNCTIONS.register("raw_block_costs_nine_operations", () -> ModGameTests::rawBlockCostsNineOperations);
        TEST_FUNCTIONS.register("reactor_port_keeps_its_cable", () -> ModGameTests::reactorPortKeepsItsCable);
        TEST_FUNCTIONS.register("accelerator_port_keeps_its_cable", () -> ModGameTests::acceleratorPortKeepsItsCable);
        TEST_FUNCTIONS.register("horizon_port_keeps_its_cable", () -> ModGameTests::horizonPortKeepsItsCable);
        TEST_FUNCTIONS.register("horizon_reactor_eats_items_for_fe", () -> ModGameTests::horizonReactorEatsItemsForFe);
        TEST_FUNCTIONS.register("horizon_field_kills_even_creative", () -> ModGameTests::horizonFieldKillsEvenCreative);
        TEST_FUNCTIONS.register("horizon_processor_needs_black_hole", () -> ModGameTests::horizonProcessorNeedsBlackHole);
        TEST_FUNCTIONS.register("horizon_redstone_off_is_safe", () -> ModGameTests::horizonRedstoneOffIsSafe);
        TEST_FUNCTIONS.register("horizon_advancements", () -> ModGameTests::horizonAdvancements);
        TEST_FUNCTIONS.register("upgrades_speed_and_energy", () -> ModGameTests::upgradesSpeedAndEnergy);
        TEST_FUNCTIONS.register("upgrades_liquid_and_pickup", () -> ModGameTests::upgradesLiquidAndPickup);
        TEST_FUNCTIONS.register("guide_book_recipe", () -> ModGameTests::guideBookRecipe);
        TEST_FUNCTIONS.register("antimatter_suite_runs_the_chain", () -> ModGameTests::antimatterSuiteRunsTheChain);
        TEST_FUNCTIONS.register("tall_purpleheart_sapling_grows", () -> ModGameTests::purpleheartSaplingGrows);
        TEST_FUNCTIONS.register("purpleheart_axe_strips_log", () -> ModGameTests::purpleheartAxeStripsLog);
        TEST_FUNCTIONS.register("purpleheart_wood_basics", () -> ModGameTests::purpleheartWoodBasics);
        TEST_FUNCTIONS.register("tiny_coal_recipe_and_fuel", () -> ModGameTests::tinyCoalRecipeAndFuel);
        TEST_FUNCTIONS.register("water_bucket_fills_ore_washer", () -> ModGameTests::waterBucketFillsOreWasher);
        TEST_FUNCTIONS.register("switched_off_machines_still_output", () -> ModGameTests::switchedOffMachinesStillOutput);
        TEST_FUNCTIONS.register("matter_mass_values", () -> ModGameTests::matterMassValues);
        TEST_FUNCTIONS.register("ore_hammer_drops_granulated", () -> ModGameTests::oreHammerDropsGranulated);
        TEST_FUNCTIONS.register("tall_fusion_drill_mines_3x3", () -> ModGameTests::fusionDrillMines3x3);
        TEST_FUNCTIONS.register("tall_drill_follows_the_mined_face", () -> ModGameTests::drillFollowsTheMinedFace);
        TEST_FUNCTIONS.register("drill_without_power_is_a_hand", () -> ModGameTests::drillWithoutPowerIsAHand);
        TEST_FUNCTIONS.register("coal_drill_bit_wears_and_swaps", () -> ModGameTests::coalDrillBitWearsAndSwaps);
        TEST_FUNCTIONS.register("tall_fusion_chainsaw_fells_trees_only", () -> ModGameTests::fusionChainsawFellsTreesOnly);
        TEST_FUNCTIONS.register("tall_singularity_chainsaw_clears_and_replants", () -> ModGameTests::singularityChainsawClearsAndReplants);
        TEST_FUNCTIONS.register("singularity_drill_vein_mines", () -> ModGameTests::singularityDrillVeinMines);
        TEST_FUNCTIONS.register("tall_drill_1x1_mode_mines_one", () -> ModGameTests::drillSingleModeMinesOne);
        TEST_FUNCTIONS.register("paxel_strips_paths_and_tills", () -> ModGameTests::paxelStripsPathsAndTills);
        TEST_FUNCTIONS.register("battery_charges_drill_and_upgrade_keeps_fe", () -> ModGameTests::batteryChargesDrillAndUpgradeKeepsFe);
        TEST_FUNCTIONS.register("factory_kit_upgrades_machine", () -> ModGameTests::factoryKitUpgradesMachine);
        TEST_FUNCTIONS.register("factory_lanes_work_side_by_side", () -> ModGameTests::factoryLanesWorkSideBySide);
        TEST_FUNCTIONS.register("upgrades_shift_click_only_into_upgrade_slots", () -> ModGameTests::upgradesShiftClickOnlyIntoUpgradeSlots);
        TEST_FUNCTIONS.register("ore_miner_snake_order", () -> ModGameTests::oreMinerSnakeOrder);
        TEST_FUNCTIONS.register("ore_miner_mines_its_chunk", () -> ModGameTests::oreMinerMinesItsChunk);
        TEST_FUNCTIONS.register("ore_miner_start_scans_again", () -> ModGameTests::oreMinerStartScansAgain);
        TEST_FUNCTIONS.register("ore_miner_mines_whitelisted_blocks", () -> ModGameTests::oreMinerMinesWhitelistedBlocks);
        TEST_FUNCTIONS.register("ore_miner_mines_allthemodium_ores", () -> ModGameTests::oreMinerMinesAllthemodiumOres);
        TEST_FUNCTIONS.register("conduits_survive_flowing_fluids", () -> ModGameTests::conduitsSurviveFlowingFluids);
        TEST_FUNCTIONS.register("energy_cables_have_block_entities", () -> ModGameTests::energyCablesHaveBlockEntities);
        TEST_FUNCTIONS.register("energy_tab_shows_usage", () -> ModGameTests::energyTabShowsUsage);
        TEST_FUNCTIONS.register("fluid_machines_send_their_upgrades", () -> ModGameTests::fluidMachinesSendTheirUpgrades);
        TEST_FUNCTIONS.register("machine_crafting_gives_upgrades_back", () -> ModGameTests::machineCraftingGivesUpgradesBack);
        TEST_FUNCTIONS.register("fennec_fox_tames_only_when_sneaking", () -> ModGameTests::fennecFoxTamesOnlyWhenSneaking);
        TEST_FUNCTIONS.register("fennec_fox_breeds_when_tamed", () -> ModGameTests::fennecFoxBreedsWhenTamed);
    }

    public static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(ComminutionCraft.id("default"));
        TEST_FUNCTIONS.getEntries().forEach(function -> {
            String name = function.getId().getPath();
            // tall_* tests (trees) need open sky: without it the test world puts a barrier ceiling on the structure
            boolean tall = name.startsWith("tall_");
            event.registerTest(function.getId(), new FunctionGameTestInstance(ResourceKey.create(Registries.TEST_FUNCTION, function.getId()),
                    new TestData<>(environment, name.startsWith("horizon_") || tall ? BIG_FLOOR : FLOOR, 400, 0, true,
                            Rotation.NONE, false, 1, 1, tall, 0)));
        });
    }

    // ---- Tests ----

    /** Generator -> 3 cables -> Electric Smelter: raw iron comes out as an ingot, and the cable arms show the right connections. */
    private static void generatorPowersMachineThroughCable(GameTestHelper helper) {
        BlockPos generator = new BlockPos(0, 1, 2);
        BlockPos smelter = new BlockPos(4, 1, 2);
        buildLine(helper, generator, smelter);

        assertConnection(helper, new BlockPos(1, 1, 2), Direction.WEST, CableConnection.MACHINE);
        assertConnection(helper, new BlockPos(1, 1, 2), Direction.EAST, CableConnection.CABLE);
        assertConnection(helper, new BlockPos(3, 1, 2), Direction.EAST, CableConnection.MACHINE);
        assertConnection(helper, new BlockPos(2, 1, 2), Direction.UP, CableConnection.NONE);

        helper.getBlockEntity(generator, ElectricGeneratorBlockEntity.class).setItem(0, new ItemStack(Items.COAL, 2));
        helper.getBlockEntity(smelter, ElectricMachineBlockEntity.class).setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON));

        helper.succeedWhen(() -> {
            ItemStack output = helper.getBlockEntity(smelter, ElectricMachineBlockEntity.class).getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(output.is(Items.IRON_INGOT), "Smelter hasn't produced an iron ingot yet");
        });
    }

    /** Generator right next to an Electric Granulator (no cable): raw copper -> 2 granulated copper. */
    private static void generatorPowersAdjacentGranulator(GameTestHelper helper) {
        BlockPos generator = new BlockPos(1, 1, 2);
        BlockPos granulator = new BlockPos(2, 1, 2);
        helper.setBlock(generator, ModBlocks.ELECTRIC_GENERATOR.get());
        helper.setBlock(granulator, ModBlocks.ELECTRIC_GRANULATOR.get());
        helper.getBlockEntity(generator, ElectricGeneratorBlockEntity.class).setItem(0, new ItemStack(Items.COAL));
        helper.getBlockEntity(granulator, ElectricMachineBlockEntity.class).setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_COPPER));

        helper.succeedWhen(() -> {
            ItemStack output = helper.getBlockEntity(granulator, ElectricMachineBlockEntity.class).getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(output.is(ModItems.GRANULATED_COPPER.get()) && output.getCount() == 2,
                    "Granulator hasn't produced 2 granulated copper yet (has " + output + ")");
        });
    }

    /**
     * Cutting the middle cable's east arm with the wrench (Cable mode, clicking that arm) stops power reaching
     * the smelter; clicking the far side of the cut restores it and the smelter starts working.
     */
    private static void wrenchCutsAndRestoresCable(GameTestHelper helper) {
        BlockPos generator = new BlockPos(0, 1, 2);
        BlockPos middle = new BlockPos(2, 1, 2);
        BlockPos next = new BlockPos(3, 1, 2);
        BlockPos smelter = new BlockPos(4, 1, 2);
        buildLine(helper, generator, smelter);

        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        ItemStack wrench = new ItemStack(ModItems.WRENCH.get());
        wrench.set(ModDataComponents.WRENCH_MODE.get(), WrenchMode.CABLE);
        useWrench(helper, player, wrench, middle, new Vec3(0.4, 0, 0), Direction.EAST);

        assertConnection(helper, middle, Direction.EAST, CableConnection.DISABLED);
        assertConnection(helper, next, Direction.WEST, CableConnection.NONE);

        helper.getBlockEntity(generator, ElectricGeneratorBlockEntity.class).setItem(0, new ItemStack(Items.COAL, 2));
        helper.getBlockEntity(smelter, ElectricMachineBlockEntity.class).setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON));

        helper.runAfterDelay(60, () -> {
            int energy = helper.getBlockEntity(smelter, ElectricMachineBlockEntity.class).getEnergyHandler().getAmountAsInt();
            helper.assertTrue(energy == 0, "Power got through a cut cable (smelter has " + energy + " FE)");

            // Click the other cable's west arm, i.e. the far end of the cut: that restores it too.
            useWrench(helper, player, wrench, next, new Vec3(-0.4, 0, 0), Direction.WEST);
            assertConnection(helper, middle, Direction.EAST, CableConnection.CABLE);
            assertConnection(helper, next, Direction.WEST, CableConnection.CABLE);

            helper.succeedWhen(() -> {
                ItemStack output = helper.getBlockEntity(smelter, ElectricMachineBlockEntity.class).getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
                helper.assertTrue(output.is(Items.IRON_INGOT), "Smelter hasn't produced an iron ingot after restoring the cable");
            });
        });
    }

    /** Rotate mode turns a machine clockwise. */
    private static void wrenchRotatesMachine(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ELECTRIC_GRANULATOR.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        useWrench(helper, player, new ItemStack(ModItems.WRENCH.get()), pos, new Vec3(0, 0.5, 0), Direction.UP);

        Direction facing = helper.getLevel().getBlockState(helper.absolutePos(pos)).getValue(MachineBlock.FACING);
        helper.assertTrue(facing == Direction.EAST, "Expected the machine to face east after one turn, but it faces " + facing);
        helper.succeed();
    }

    /** The world-gen crust feature turns stone next to lava into volcanic basalt, but not stone 3+ blocks away. */
    private static void lavaGetsVolcanicBasaltCrust(GameTestHelper helper) {
        fillWithStone(helper);
        BlockPos lava = new BlockPos(2, 1, 2);
        helper.setBlock(lava, Blocks.LAVA);
        helper.assertTrue(placeCrust(helper, lava), "Crust feature reported nothing placed next to lava");

        BlockState basalt = ModBlocks.VOLCANIC_BASALT.stone.get().defaultBlockState();
        for (BlockPos touching : new BlockPos[] {new BlockPos(1, 1, 2), new BlockPos(3, 1, 2), new BlockPos(2, 1, 1),
                new BlockPos(2, 1, 3), new BlockPos(2, 2, 2), new BlockPos(2, 0, 2)}) {
            helper.assertBlockState(touching, state -> state == basalt, state -> Component.literal(
                    "Stone touching the lava at " + touching + " should be volcanic basalt, but is " + state));
        }
        // (4, 2, 4) is exactly 3 blocks from the lava; the crust is always thinner than that.
        helper.assertBlockState(new BlockPos(4, 2, 4), state -> state.is(Blocks.STONE),
                state -> Component.literal("Stone 3 blocks from the lava should be untouched, but is " + state));
        helper.assertBlockState(lava, state -> state.is(Blocks.LAVA), state -> Component.literal("The lava itself was replaced"));
        helper.succeed();
    }

    /** With no lava within range the feature changes nothing. */
    private static void noCrustWithoutLava(GameTestHelper helper) {
        fillWithStone(helper);
        BlockPos centre = new BlockPos(2, 1, 2);
        helper.assertFalse(placeCrust(helper, centre), "Crust feature placed blocks with no lava nearby");
        helper.assertBlockState(centre, state -> state.is(Blocks.STONE), state -> Component.literal("Stone changed without lava: " + state));
        helper.succeed();
    }

    /**
     * Tag-result smelting (used for other mods' metals) gives the tag's item. Tested with c:ingots/iron, since
     * it's always there. Also checks modded metals with no raw material in the pack report themselves unavailable (the
     * dev runs load AllTheOres on 26.1, so some of them do exist).
     */
    private static void tagSmeltingGivesTagItem(GameTestHelper helper) {
        TagSmeltingRecipe recipe = new TagSmeltingRecipe(RecipeBuilder.createCraftingCommonInfo(true),
                new AbstractCookingRecipe.CookingBookInfo(CookingBookCategory.MISC, ""),
                Ingredient.of(ModItems.GRANULATED_IRON.get()), new TagResult(ProcessedMetal.commonItemTag("ingots/iron"), 2), 0.7F, 200);
        ItemStack result = recipe.assemble(new SingleRecipeInput(new ItemStack(ModItems.GRANULATED_IRON.get())));
        helper.assertTrue(result.is(Items.IRON_INGOT) && result.getCount() == 2, "Expected 2 iron ingots from c:ingots/iron, got " + result);
        helper.assertTrue(ProcessedMetal.ALL.stream().filter(ProcessedMetal::fromOtherMods)
                        .filter(metal -> !BuiltInRegistries.ITEM.getTagOrEmpty(metal.rawTag()).iterator().hasNext())
                        .noneMatch(ProcessedMetal::isAvailable),
                "A modded metal reports itself available with no raw material in the pack");
        helper.succeed();
    }

    /**
     * Unifier mods (Almost Unified in All The Mods packs) rewrite our tag results into a fixed item; the owner's pack
     * logged "No key tag" for every singularity / tag-smelting recipe. A TagResult reads {"item": ...} and {"id": ...}
     * as well as {"tag": ...}, still writes the tag form, and goes over the network either way.
     */
    private static void unifiedRecipeResultsLoad(GameTestHelper helper) {
        var ops = helper.getLevel().registryAccess().createSerializationContext(JsonOps.INSTANCE);
        String[] forms = {"{\"tag\": \"c:ingots/iron\", \"count\": 2}", "{\"item\": \"minecraft:gold_ingot\", \"count\": 5}",
                "{\"id\": \"minecraft:copper_ingot\"}"};
        Item[] items = {Items.IRON_INGOT, Items.GOLD_INGOT, Items.COPPER_INGOT};
        int[] counts = {2, 5, 1};
        for (int n = 0; n < forms.length; n++) {
            var parsed = TagResult.CODEC.parse(ops, JsonParser.parseString(forms[n]));
            helper.assertTrue(parsed.isSuccess(), "Couldn't read result " + forms[n] + ": " + parsed);
            TagResult result = parsed.getOrThrow();
            var stack = result.resolve();
            helper.assertTrue(stack.item().value() == items[n] && stack.count() == counts[n], "Result " + forms[n] + " gave " + stack);
            var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
            TagResult.STREAM_CODEC.encode(buffer, result);
            helper.assertTrue(TagResult.STREAM_CODEC.decode(buffer).equals(result), "Result " + forms[n] + " changed over the network");
        }
        var written = TagResult.CODEC.encodeStart(ops, new TagResult(ProcessedMetal.commonItemTag("ingots/iron"), 2)).getOrThrow();
        helper.assertTrue(written.getAsJsonObject().has("tag"), "A tag result should still be written as a tag, got " + written);
        helper.succeed();
    }

    /** Redstone mode High: a fuelled Coal Smelter does nothing until it gets a signal, then smelts. */
    private static void redstoneHighWaitsForSignal(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.COAL_SMELTER.get());
        FuelMachineBlockEntity smelter = helper.getBlockEntity(pos, FuelMachineBlockEntity.class);
        smelter.getControls().setRedstone(RedstoneMode.HIGH);
        smelter.setItem(FuelMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON));
        smelter.setItem(FuelMachineBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL));

        helper.runAfterDelay(120, () -> {
            helper.assertTrue(smelter.getItem(FuelMachineBlockEntity.SLOT_OUTPUT).isEmpty(), "Smelted without a redstone signal on High");
            helper.assertTrue(smelter.getItem(FuelMachineBlockEntity.SLOT_FUEL).is(Items.COAL), "Burned fuel without a redstone signal on High");
            helper.setBlock(new BlockPos(3, 1, 2), Blocks.REDSTONE_BLOCK);
            helper.succeedWhen(() -> helper.assertTrue(smelter.getItem(FuelMachineBlockEntity.SLOT_OUTPUT).is(Items.IRON_INGOT),
                    "Powered smelter on High hasn't smelted yet"));
        });
    }

    /** Side settings are relative to the front: a face set to None stays None after the machine is turned. */
    private static void sideConfigFollowsRotation(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ELECTRIC_SMELTER.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        ElectricMachineBlockEntity smelter = helper.getBlockEntity(pos, ElectricMachineBlockEntity.class);
        // Defaults: output below, input elsewhere.
        helper.assertTrue(Arrays.equals(smelter.getSlotsForFace(Direction.DOWN), new int[] {ElectricMachineBlockEntity.SLOT_OUTPUT}),
                "Bottom should give the output slot by default");

        // Facing north, the machine's left (as you look at its front) is east.
        smelter.getControls().setSide(RelativeSide.LEFT, SideMode.NONE);
        helper.assertTrue(smelter.getSlotsForFace(Direction.EAST).length == 0, "Left side set to None still exposes slots");
        helper.assertFalse(smelter.canPlaceItemThroughFace(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON), Direction.EAST),
                "Items can go in through a None side");

        // Turn it to face east: its left is now south, and east (now its front) is an input again.
        helper.setBlock(pos, helper.getLevel().getBlockState(helper.absolutePos(pos)).setValue(MachineBlock.FACING, Direction.EAST));
        helper.assertTrue(smelter.getSlotsForFace(Direction.SOUTH).length == 0, "None side didn't turn with the machine");
        helper.assertTrue(smelter.canPlaceItemThroughFace(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON), Direction.EAST),
                "The new front should accept input");

        // The side screen's Clear All button: every face None
        helper.assertTrue(smelter.getControls().handleButton(MachineControls.BUTTON_CLEAR_SIDES), "Clear All wasn't handled");
        for (Direction face : Direction.values()) {
            helper.assertTrue(smelter.getSlotsForFace(face).length == 0, "After Clear All, " + face + " still exposes slots");
        }
        helper.succeed();
    }

    /** Configure mode: right-clicking a machine's top cycles it Input -> Output. */
    private static void wrenchConfigureCyclesFace(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ELECTRIC_GRANULATOR.get());
        ElectricMachineBlockEntity granulator = helper.getBlockEntity(pos, ElectricMachineBlockEntity.class);
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        ItemStack wrench = new ItemStack(ModItems.WRENCH.get());
        wrench.set(ModDataComponents.WRENCH_MODE.get(), WrenchMode.CONFIGURE);
        useWrench(helper, player, wrench, pos, new Vec3(0, 0.5, 0), Direction.UP);

        SideMode top = granulator.getControls().side(RelativeSide.TOP);
        helper.assertTrue(top == SideMode.OUTPUT, "Top should be Output after one Configure click, but is " + top);
        helper.succeed();
    }

    /**
     * Generator -> Energy Battery -> Electric Granulator, all touching: the generator charges the battery through
     * an input face and the battery runs the granulator through the face set to Output. (The granulator doesn't
     * touch the generator, so its power can only have come through the battery.)
     */
    private static void batteryPassesPowerOn(GameTestHelper helper) {
        BlockPos generator = new BlockPos(1, 1, 2);
        BlockPos battery = new BlockPos(2, 1, 2);
        BlockPos granulator = new BlockPos(3, 1, 2);
        helper.setBlock(generator, ModBlocks.ELECTRIC_GENERATOR.get());
        helper.setBlock(battery, ModBlocks.ENERGY_BATTERY.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        helper.setBlock(granulator, ModBlocks.ELECTRIC_GRANULATOR.get());
        EnergyBatteryBlockEntity cell = helper.getBlockEntity(battery, EnergyBatteryBlockEntity.class);
        // Facing north, the battery's left is east (towards the granulator).
        cell.getControls().setSide(RelativeSide.LEFT, SideMode.OUTPUT);
        helper.assertTrue(cell.getEnergyHandler(Direction.WEST) != null, "The battery's input face has no FE capability");

        helper.getBlockEntity(generator, ElectricGeneratorBlockEntity.class).setItem(0, new ItemStack(Items.COAL));
        helper.getBlockEntity(granulator, ElectricMachineBlockEntity.class).setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_COPPER));

        helper.succeedWhen(() -> {
            ItemStack output = helper.getBlockEntity(granulator, ElectricMachineBlockEntity.class).getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(output.is(ModItems.GRANULATED_COPPER.get()) && output.getCount() == 2,
                    "Granulator hasn't produced 2 granulated copper through the battery yet (has " + output + ")");
        });
    }

    /** A half-charged, configured battery shows 3 cells; broken normally (not with the wrench) it drops a plain battery. */
    private static void pickaxeDropForgetsSettings(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ENERGY_BATTERY.get());
        EnergyBatteryBlockEntity battery = helper.getBlockEntity(pos, EnergyBatteryBlockEntity.class);
        battery.setEnergy(EnergyBatteryBlockEntity.CAPACITY.get() / 2);
        battery.getControls().setSide(RelativeSide.TOP, SideMode.NONE);

        helper.runAfterDelay(2, () -> {
            int charge = helper.getLevel().getBlockState(helper.absolutePos(pos)).getValue(EnergyBatteryBlock.CHARGE);
            helper.assertTrue(charge == 3, "A half-full battery should light 3 cells, but lights " + charge);

            BlockPos absolute = helper.absolutePos(pos);
            helper.getLevel().destroyBlock(absolute, true);
            ItemStack drop = droppedItem(helper, pos, ModItems.ENERGY_BATTERY.get().asItem());
            helper.assertFalse(drop.isEmpty(), "Breaking the battery dropped nothing");
            helper.assertTrue(!drop.has(ModDataComponents.STORED_ENERGY.get()) && !drop.has(ModDataComponents.MACHINE_SETTINGS.get()),
                    "A battery broken without the wrench should forget its charge and settings, but drops " + drop.getComponentsPatch());
            helper.succeed();
        });
    }

    /**
     * Wrench in Configure mode + sneak + right-click: the battery goes into the player's inventory with its FE, side
     * and redstone settings, and a battery placed from that item has them all back. A granulator picked up the same
     * way drops the ore that was in it.
     */
    private static void wrenchPickupKeepsSettings(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 2);
        BlockPos granulatorPos = new BlockPos(3, 1, 2);
        int stored = 123_456;
        helper.setBlock(pos, ModBlocks.ENERGY_BATTERY.get());
        EnergyBatteryBlockEntity battery = helper.getBlockEntity(pos, EnergyBatteryBlockEntity.class);
        battery.setEnergy(stored);
        battery.getControls().setSide(RelativeSide.LEFT, SideMode.NONE);
        battery.getControls().setRedstone(RedstoneMode.HIGH);
        helper.setBlock(granulatorPos, ModBlocks.ELECTRIC_GRANULATOR.get());
        helper.getBlockEntity(granulatorPos, ElectricMachineBlockEntity.class).setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON, 5));

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        ItemStack wrench = WrenchItem.withMode(WrenchMode.CONFIGURE);
        useWrench(helper, player, wrench, pos, new Vec3(0, 0.5, 0), Direction.UP);
        useWrench(helper, player, wrench, granulatorPos, new Vec3(0, 0.5, 0), Direction.UP);

        helper.assertBlockNotPresent(ModBlocks.ENERGY_BATTERY.get(), pos);
        helper.assertBlockNotPresent(ModBlocks.ELECTRIC_GRANULATOR.get(), granulatorPos);
        ItemStack item = ItemStack.EMPTY;
        for (ItemStack stack : player.getInventory()) {
            if (stack.is(ModItems.ENERGY_BATTERY.get())) {
                item = stack;
            }
        }
        helper.assertFalse(item.isEmpty(), "The picked-up battery isn't in the player's inventory");
        ItemStack ore = droppedItem(helper, granulatorPos, Items.RAW_IRON);
        helper.assertTrue(ore.getCount() == 5, "The granulator's 5 raw iron should drop when it's picked up, found " + ore);

        helper.setBlock(pos, ModBlocks.ENERGY_BATTERY.get());
        EnergyBatteryBlockEntity placed = helper.getBlockEntity(pos, EnergyBatteryBlockEntity.class);
        placed.applyComponentsFromItemStack(item);
        helper.assertTrue(placed.getEnergy() == stored, "The placed battery has " + placed.getEnergy() + " FE, expected " + stored);
        helper.assertTrue(placed.getControls().side(RelativeSide.LEFT) == SideMode.NONE, "The placed battery lost its side config");
        helper.assertTrue(placed.getControls().redstone() == RedstoneMode.HIGH, "The placed battery lost its redstone mode");
        helper.succeed();
    }

    /** Changing the server config in a running world changes a cable's rate and a machine's process time at once. */
    private static void configChangesApply(GameTestHelper helper) {
        var cableRate = MachineConfig.CABLES_ENERGY_CABLE;
        var washerTime = MachineConfig.ORE_WASHER_PROCESS_TIME;
        int oldRate = cableRate.get();
        int oldTime = washerTime.get();
        try {
            cableRate.set(1_234);
            washerTime.set(7);
            int rate = ((EnergyCableBlock) ModBlocks.ENERGY_CABLE.get()).getTransferRate();
            helper.assertTrue(rate == 1_234, "The Energy Cable should carry the configured 1,234 FE/t, carries " + rate);
            helper.assertTrue(OreWasherBlockEntity.PROCESS_TIME.get() == 7,
                    "The Ore Washer should take the configured 7 ticks");
        } finally {
            cableRate.set(oldRate);
            washerTime.set(oldTime);
        }
        helper.succeed();
    }

    /**
     * Placing a Soaryn Chest through the real right-click path takes the player's main inventory and (by default)
     * leaves the hotbar alone.
     */
    @SuppressWarnings("removal") // makeMockServerPlayerInLevel: vanilla has no replacement yet
    private static void soarynChestTakesInventory(GameTestHelper helper) {
        BlockPos floor = new BlockPos(2, 0, 2);
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        ItemStack chestItem = new ItemStack(ModItems.SOARYN_CHEST.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, chestItem);
        player.getInventory().setItem(1, new ItemStack(Items.TORCH, 16));   // hotbar
        player.getInventory().setItem(9, new ItemStack(Items.RAW_IRON, 20)); // main inventory
        player.getInventory().setItem(30, new ItemStack(Items.COAL, 5));
        BlockPos absolute = helper.absolutePos(floor);
        player.gameMode.useItemOn(player, helper.getLevel(), chestItem, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absolute).add(0, 0.5, 0), Direction.UP, absolute, false));

        BlockPos chestPos = floor.above();
        helper.assertBlockPresent(ModBlocks.SOARYN_CHEST.get(), chestPos);
        var chest = helper.getBlockEntity(chestPos, SoarynChestBlockEntity.class);
        helper.assertTrue(chest.getItem(0).is(Items.RAW_IRON) && chest.getItem(0).getCount() == 20,
                "The chest's first slot should hold the 20 raw iron, found " + chest.getItem(0));
        helper.assertTrue(chest.getItem(1).is(Items.COAL), "The chest's second slot should hold the coal, found " + chest.getItem(1));
        helper.assertTrue(player.getInventory().getItem(9).isEmpty() && player.getInventory().getItem(30).isEmpty(),
                "The main inventory should be empty after placing");
        helper.assertTrue(player.getInventory().getItem(1).is(Items.TORCH), "The hotbar torches should stay with the player");
        helper.succeed();
    }

    /**
     * Through the real right-click path (as a player clicking in game): the wrench configures the machine's face
     * instead of the machine opening its GUI.
     */
    @SuppressWarnings("removal") // makeMockServerPlayerInLevel: vanilla has no replacement yet
    private static void wrenchActsBeforeMachineGui(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ELECTRIC_GRANULATOR.get());
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        ItemStack wrench = WrenchItem.withMode(WrenchMode.CONFIGURE);
        player.setItemInHand(InteractionHand.MAIN_HAND, wrench);
        BlockPos absolute = helper.absolutePos(pos);
        player.gameMode.useItemOn(player, helper.getLevel(), wrench, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absolute).add(0, 0.5, 0), Direction.UP, absolute, false));

        SideMode top = helper.getBlockEntity(pos, ElectricMachineBlockEntity.class).getControls().side(RelativeSide.TOP);
        helper.assertTrue(top == SideMode.OUTPUT, "Top should be Output after one Configure click, but is " + top);
        helper.assertTrue(player.containerMenu == player.inventoryMenu, "Right-clicking with the wrench opened the machine's GUI");
        helper.succeed();
    }

    /**
     * Water on its left and right makes 256 mB/t in plains, scaled by the biome's humidity and doubled by a filter
     * (owner, 2026-12-22). The filter wears with the water made and the source blocks stay.
     */
    private static void waterGeneratorUsesSources(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        AtmosphericWaterGeneratorBlockEntity generator = placeWaterGenerator(helper, pos, true);
        placeContainedWater(helper, pos.east());
        placeContainedWater(helper, pos.west());
        float humidity = AtmosphericWaterGeneratorBlockEntity.humidity(helper.getLevel(), helper.absolutePos(pos));
        float perTick = AtmosphericWaterGeneratorBlockEntity.waterPerTick(2, humidity, true);
        helper.assertTrue(perTick > 0, "The test world should have some humidity");
        generator.getTank().drain(generator.getTank().getAmount());

        helper.runAfterDelay(6, () -> {
            int first = generator.getTank().getAmount();
            generator.getTank().drain(first);
            helper.runAfterDelay(6, () -> {
                int made = first + generator.getTank().getAmount();
                helper.assertTrue(generator.getSources() == 2, "It should see 2 water sources, but sees " + generator.getSources());
                helper.assertTrue(Math.abs(made - perTick * 12) <= perTick * 2,
                        "Expected about " + perTick * 12 + " mB of water after 12 ticks, got " + made);
                helper.assertTrue(helper.getLevel().getFluidState(helper.absolutePos(pos.east())).isSource(), "The source block was used up");
                generator.getTank().drain(generator.getTank().getAmount());
            });
        });
        // Long enough for the filter to wear at least once
        int wearTicks = (int) (AtmosphericWaterGeneratorBlockEntity.MB_PER_FILTER_WEAR.get() / perTick) + 3;
        helper.onEachTick(() -> generator.getTank().drain(helper.getTick() > 13 ? generator.getTank().getAmount() : 0));
        helper.runAfterDelay(13 + wearTicks, () -> {
            int wear = generator.getItem(AtmosphericWaterGeneratorBlockEntity.SLOT_FILTER).getDamageValue();
            helper.assertTrue(wear >= 1 && wear <= 3, "The filter should have worn 1 to 3, but wore " + wear);
            helper.succeed();
        });
    }

    /** No water beside it: nothing, even with water in front. One side only: half. */
    private static void waterGeneratorNeedsSources(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        AtmosphericWaterGeneratorBlockEntity generator = placeWaterGenerator(helper, pos, true);
        placeContainedWater(helper, pos.north());
        helper.runAfterDelay(10, () -> {
            helper.assertTrue(generator.getSources() == 0, "Water in front shouldn't count, but it sees " + generator.getSources());
            helper.assertTrue(generator.getTank().getAmount() == 0, "Without water beside it, it made " + generator.getTank().getAmount() + " mB");
            placeContainedWater(helper, pos.east());
            helper.runAfterDelay(5, () -> {
                float humidity = generator.getHumidity();
                helper.assertTrue(generator.getSources() == 1, "It should see 1 water source, but sees " + generator.getSources());
                float half = AtmosphericWaterGeneratorBlockEntity.waterPerTick(2, humidity, true) / 2;
                helper.assertTrue(Math.abs(generator.getRate() - half) < 0.01F, "One source should make half (" + half + "), makes " + generator.getRate());
                helper.succeed();
            });
        });
    }

    /** Two water generators with a water source each: the one with a filter makes twice as much. */
    private static void filterDoublesWater(GameTestHelper helper) {
        AtmosphericWaterGeneratorBlockEntity filtered = placeWaterGenerator(helper, new BlockPos(1, 1, 1), true);
        AtmosphericWaterGeneratorBlockEntity bare = placeWaterGenerator(helper, new BlockPos(3, 1, 3), false);
        placeContainedWater(helper, new BlockPos(2, 1, 1));
        placeContainedWater(helper, new BlockPos(2, 1, 3));
        helper.runAfterDelay(10, () -> {
            int full = filtered.getTank().getAmount();
            int half = bare.getTank().getAmount();
            helper.assertTrue(full > 0 && Math.abs(half * 2 - full) <= 4,
                    "With a filter it should make twice as much: " + full + " mB vs " + half + " mB without");
            helper.succeed();
        });
    }

    /** The Antimatter Electrolyser makes four times the hydrogen and oxygen of an Electrolyser, in tanks four times the size. */
    private static void antimatterElectrolyserIsFourTimes(GameTestHelper helper) {
        BlockPos normalPos = new BlockPos(1, 1, 2);
        BlockPos antimatterPos = new BlockPos(3, 1, 2);
        helper.setBlock(normalPos, ModBlocks.ELECTROLYSER.get());
        helper.setBlock(antimatterPos, ModBlocks.ANTIMATTER_ELECTROLYSER.get());
        ElectrolyserBlockEntity normal = helper.getBlockEntity(normalPos, ElectrolyserBlockEntity.class);
        ElectrolyserBlockEntity antimatter = helper.getBlockEntity(antimatterPos, ElectrolyserBlockEntity.class);
        for (ElectrolyserBlockEntity machine : List.of(normal, antimatter)) {
            machine.setEnergy(Integer.MAX_VALUE);
            machine.getTanks().get(ElectrolyserBlockEntity.TANK_WATER).fill(FluidResource.of(Fluids.WATER), 8_000);
        }
        for (int i = 0; i < ElectrolyserBlockEntity.TANK_COUNT; i++) {
            int size = antimatter.getTanks().get(i).getCapacity();
            helper.assertTrue(size == normal.getTanks().get(i).getCapacity() * 4, "Tank " + i + " should be 4 times the size, but holds " + size + " mB");
        }
        helper.runAfterDelay(20, () -> {
            for (int tank : List.of(ElectrolyserBlockEntity.TANK_HYDROGEN, ElectrolyserBlockEntity.TANK_OXYGEN)) {
                int one = normal.getTanks().get(tank).getAmount();
                int four = antimatter.getTanks().get(tank).getAmount();
                helper.assertTrue(one > 0 && four == one * 4, "Tank " + tank + " should have 4 times " + one + " mB, but has " + four);
            }
            var player = helper.makeMockPlayer(GameType.SURVIVAL);
            var menu = (FluidMachineMenu) antimatter.createMenu(1, player.getInventory(), player);
            helper.assertTrue(menu.hasByproductOutput(), "Its side config should offer By-product for the oxygen");
            helper.succeed();
        });
    }

    /** Water generator (output to the east) -> 2 fluid pipes -> Fluid Tank: water ends up in the tank. */
    private static void pipeCarriesWaterToTank(GameTestHelper helper) {
        BlockPos generatorPos = new BlockPos(0, 1, 2);
        BlockPos tankPos = new BlockPos(3, 1, 2);
        AtmosphericWaterGeneratorBlockEntity generator = placeWaterGenerator(helper, generatorPos, true);
        // Facing north, the generator's left is east (towards the pipes).
        generator.getControls().setSide(RelativeSide.LEFT, SideMode.OUTPUT);
        generator.getTank().fill(FluidResource.of(Fluids.WATER), 1_000);
        helper.setBlock(tankPos, ModBlocks.FLUID_TANK.get());
        placeConduit(helper, new BlockPos(1, 1, 2), ModBlocks.FLUID_PIPE.get());
        placeConduit(helper, new BlockPos(2, 1, 2), ModBlocks.FLUID_PIPE.get());
        assertConnection(helper, new BlockPos(1, 1, 2), Direction.WEST, CableConnection.MACHINE);
        assertConnection(helper, new BlockPos(2, 1, 2), Direction.EAST, CableConnection.MACHINE);

        FluidTankBlockEntity tank = helper.getBlockEntity(tankPos, FluidTankBlockEntity.class);
        helper.succeedWhen(() -> helper.assertTrue(tank.getTank().getAmount() >= 10 && tank.getTank().getFluid().is(NeoForgeMod.WATER_TYPE.value()),
                "The tank should be filling with water, it has " + tank.getTank().getAmount() + " mB"));
    }

    /** Humidity follows the biome: a desert is nearly dry, a river wetter than plains, a jungle wetter still. */
    private static void humidityFollowsBiome(GameTestHelper helper) {
        var biomes = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
        float desert = AtmosphericWaterGeneratorBlockEntity.humidity(biomes.getOrThrow(Biomes.DESERT));
        float plains = AtmosphericWaterGeneratorBlockEntity.humidity(biomes.getOrThrow(Biomes.PLAINS));
        float river = AtmosphericWaterGeneratorBlockEntity.humidity(biomes.getOrThrow(Biomes.RIVER));
        float jungle = AtmosphericWaterGeneratorBlockEntity.humidity(biomes.getOrThrow(Biomes.JUNGLE));
        helper.assertTrue(desert > 0 && desert < 0.1F, "A desert should be nearly dry, is " + desert);
        helper.assertTrue(river > plains, "A river (" + river + ") should be wetter than plains (" + plains + ")");
        helper.assertTrue(jungle > plains, "A jungle (" + jungle + ") should be wetter than plains (" + plains + ")");
        float plainsWater = AtmosphericWaterGeneratorBlockEntity.waterPerTick(2, plains, false);
        helper.assertTrue(Math.abs(plainsWater - 256) < 0.1F, "Plains should make 256 mB/t, not " + plainsWater);
        helper.succeed();
    }

    /**
     * Electrolyser -> Plasma Generator -> MHD Generator side by side (each pushing east): water becomes hydrogen (and
     * half as much oxygen, kept in the electrolyser), then plasma, then FE. The MHD Generator also powers the
     * Plasma Generator next to it.
     */
    private static void powerChainMakesEnergy(GameTestHelper helper) {
        BlockPos electrolyserPos = new BlockPos(1, 1, 2);
        BlockPos plasmaPos = new BlockPos(2, 1, 2);
        BlockPos mhdPos = new BlockPos(3, 1, 2);
        for (BlockPos pos : List.of(electrolyserPos, plasmaPos, mhdPos)) {
            helper.setBlock(pos, (pos == electrolyserPos ? ModBlocks.ELECTROLYSER.get() : pos == plasmaPos
                    ? ModBlocks.PLASMA_GENERATOR.get() : ModBlocks.MHD_GENERATOR.get()).defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        }
        ElectrolyserBlockEntity electrolyser = helper.getBlockEntity(electrolyserPos, ElectrolyserBlockEntity.class);
        PlasmaGeneratorBlockEntity plasma = helper.getBlockEntity(plasmaPos, PlasmaGeneratorBlockEntity.class);
        MhdGeneratorBlockEntity mhd = helper.getBlockEntity(mhdPos, MhdGeneratorBlockEntity.class);
        // Facing north, left is east: each one's east face is its Output.
        electrolyser.getControls().setSide(RelativeSide.LEFT, SideMode.OUTPUT);
        plasma.getControls().setSide(RelativeSide.LEFT, SideMode.OUTPUT);
        electrolyser.setEnergy(ElectrolyserBlockEntity.ENERGY_CAPACITY.get());
        plasma.setEnergy(PlasmaGeneratorBlockEntity.ENERGY_CAPACITY.get());
        electrolyser.getTanks().get(ElectrolyserBlockEntity.TANK_WATER).fill(FluidResource.of(Fluids.WATER), 2_000);

        helper.succeedWhen(() -> {
            helper.assertTrue(mhd.getRate() > 0, "The MHD Generator isn't making FE yet");
            int oxygen = electrolyser.getTanks().get(ElectrolyserBlockEntity.TANK_OXYGEN).getAmount();
            int waterUsed = 2_000 - electrolyser.getTanks().get(ElectrolyserBlockEntity.TANK_WATER).getAmount();
            helper.assertTrue(oxygen > 0 && Math.abs(oxygen - waterUsed / 4) <= 1,
                    "Oxygen should be half the hydrogen (a quarter of the water used, " + waterUsed + " mB), has " + oxygen);
        });
    }

    /** A tank picked up with the wrench keeps its fluid; one placed from that item has it back. */
    private static void wrenchPickupKeepsTankFluid(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.FLUID_TANK.get());
        helper.getBlockEntity(pos, FluidTankBlockEntity.class).getTank().fill(FluidResource.of(Fluids.WATER), 5_000);

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        useWrench(helper, player, WrenchItem.withMode(WrenchMode.CONFIGURE), pos, new Vec3(0, 0.5, 0), Direction.UP);
        helper.assertBlockNotPresent(ModBlocks.FLUID_TANK.get(), pos);
        ItemStack item = ItemStack.EMPTY;
        for (ItemStack stack : player.getInventory()) {
            if (stack.is(ModItems.FLUID_TANK.get())) {
                item = stack;
            }
        }
        helper.assertFalse(item.isEmpty(), "The picked-up tank isn't in the player's inventory");

        helper.setBlock(pos, ModBlocks.FLUID_TANK.get());
        FluidTankBlockEntity placed = helper.getBlockEntity(pos, FluidTankBlockEntity.class);
        placed.applyComponentsFromItemStack(item);
        helper.assertTrue(placed.getTank().getAmount() == 5_000 && placed.getTank().getFluid().is(Fluids.WATER.getFluidType()),
                "The placed tank should hold 5,000 mB of water, it has " + placed.getTank().getStack());
        helper.succeed();
    }

    /** A pipe next to a cable doesn't connect to it (and vice versa). */
    private static void pipesAndCablesDontJoin(GameTestHelper helper) {
        BlockPos cable = new BlockPos(1, 1, 2);
        BlockPos pipe = new BlockPos(2, 1, 2);
        placeConduit(helper, cable, ModBlocks.ENERGY_CABLE.get());
        placeConduit(helper, pipe, ModBlocks.FLUID_PIPE.get());
        assertConnection(helper, cable, Direction.EAST, CableConnection.NONE);
        assertConnection(helper, pipe, Direction.WEST, CableConnection.NONE);
        helper.succeed();
    }

    /** Setting a battery face to None drops the cable's arm there; setting it back reconnects it. */
    private static void sideChangeReconnectsCable(GameTestHelper helper) {
        BlockPos battery = new BlockPos(2, 1, 2);
        BlockPos cable = new BlockPos(3, 1, 2);
        helper.setBlock(battery, ModBlocks.ENERGY_BATTERY.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        placeConduit(helper, cable, ModBlocks.ENERGY_CABLE.get());
        assertConnection(helper, cable, Direction.WEST, CableConnection.MACHINE);

        EnergyBatteryBlockEntity cell = helper.getBlockEntity(battery, EnergyBatteryBlockEntity.class);
        // Facing north, the battery's left is east (towards the cable).
        cell.getControls().setSide(RelativeSide.LEFT, SideMode.NONE);
        assertConnection(helper, cable, Direction.WEST, CableConnection.NONE);
        cell.getControls().setSide(RelativeSide.LEFT, SideMode.INPUT);
        assertConnection(helper, cable, Direction.WEST, CableConnection.MACHINE);
        helper.succeed();
    }

    /** A powered Plasma Granulator needs nothing but FE: 2 raw iron become 4 granulated iron, and it takes no fluid. */
    private static void plasmaGranulatorRunsOnFe(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.PLASMA_GRANULATOR.get());
        ElectricMachineBlockEntity machine = helper.getBlockEntity(pos, ElectricMachineBlockEntity.class);
        ((MachineEnergyStorage) machine.getEnergyHandler()).set(ElectricMachineBlockEntity.TIER3_ENERGY_CAPACITY.get());
        machine.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON, 2));
        helper.assertTrue(helper.getLevel().getCapability(Capabilities.Fluid.BLOCK, helper.absolutePos(pos), Direction.NORTH) == null,
                "The Plasma Granulator shouldn't take fluids any more");
        helper.succeedWhen(() -> {
            ItemStack output = machine.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(output.is(ModItems.GRANULATED_IRON.get()) && output.getCount() == 4,
                    "Expected 4 granulated iron, got " + output);
        });
    }

    /**
     * An Electrolyser's oxygen leaves through its By-product face (the back, by default) and its hydrogen through its
     * Output face, each into its own Fluid Tank.
     */
    private static void oxygenLeavesByByproductFace(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ELECTROLYSER.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        ElectrolyserBlockEntity electrolyser = helper.getBlockEntity(pos, ElectrolyserBlockEntity.class);
        electrolyser.setEnergy(ElectrolyserBlockEntity.ENERGY_CAPACITY.get());
        electrolyser.getTanks().get(ElectrolyserBlockEntity.TANK_WATER).fill(FluidResource.of(Fluids.WATER), 2_000);
        // Facing north: the back is south; make east an Output face (left side).
        electrolyser.getControls().setSide(RelativeSide.LEFT, SideMode.OUTPUT);
        BlockPos oxygenTank = new BlockPos(2, 1, 3);
        BlockPos hydrogenTank = new BlockPos(3, 1, 2);
        helper.setBlock(oxygenTank, ModBlocks.FLUID_TANK.get());
        helper.setBlock(hydrogenTank, ModBlocks.FLUID_TANK.get());
        FluidTankBlockEntity oxygen = helper.getBlockEntity(oxygenTank, FluidTankBlockEntity.class);
        FluidTankBlockEntity hydrogen = helper.getBlockEntity(hydrogenTank, FluidTankBlockEntity.class);
        helper.succeedWhen(() -> {
            helper.assertTrue(oxygen.getTank().getAmount() > 0 && oxygen.getTank().getFluid().is(ModFluids.OXYGEN_TYPE.get()),
                    "The back tank should fill with oxygen, it has " + oxygen.getTank().getStack());
            helper.assertTrue(hydrogen.getTank().getAmount() > 0 && hydrogen.getTank().getFluid().is(ModFluids.HYDROGEN_TYPE.get()),
                    "The east tank should fill with hydrogen, it has " + hydrogen.getTank().getStack());
        });
    }

    /**
     * An Energy Cable network moves at most 1,000 FE per tick however many inserts there are, a cancelled
     * (simulated) insert doesn't use any of that, and the next tick the full amount is available again.
     */
    private static void energyCableCapsPerTick(GameTestHelper helper) {
        BlockPos battery = new BlockPos(1, 1, 2);
        BlockPos cable = new BlockPos(2, 1, 2);
        // The plasma battery takes up to 8,000 FE per insert, so only the cable limits what arrives.
        helper.setBlock(battery, ModBlocks.PLASMA_ENERGY_BATTERY.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        placeConduit(helper, cable, ModBlocks.ENERGY_CABLE.get());
        assertConnection(helper, cable, Direction.WEST, CableConnection.MACHINE);
        EnergyHandler handler = helper.getLevel().getCapability(Capabilities.Energy.BLOCK, helper.absolutePos(cable), Direction.EAST);
        helper.assertTrue(handler != null, "The energy cable has no FE capability");
        EnergyBatteryBlockEntity cell = helper.getBlockEntity(battery, EnergyBatteryBlockEntity.class);

        try (Transaction simulation = Transaction.openRoot()) {
            handler.insert(600, simulation); // not committed
        }
        int first = insertCommitted(handler, 600);
        int second = insertCommitted(handler, 600);
        helper.assertTrue(first == 600 && second == 400,
                "Expected 600 then 400 FE this tick, got " + first + " then " + second);
        helper.assertTrue(cell.getEnergy() == EnergyCableBlock.ENERGY_CABLE_RATE.get(), "The battery should hold 1,000 FE, has " + cell.getEnergy());
        helper.runAfterDelay(1, () -> {
            int next = insertCommitted(handler, 600);
            helper.assertTrue(next == 600, "Next tick the cable should carry 600 FE again, carried " + next);
            helper.succeed();
        });
    }

    /** A Plasma Cable joins a tank's Output face (its bottom) and carries the plasma the tank pushes out into another tank. */
    private static void plasmaCableJoinsTankOutput(GameTestHelper helper) {
        BlockPos sourcePos = new BlockPos(2, 2, 2);
        BlockPos cable = new BlockPos(2, 1, 2);
        BlockPos targetPos = new BlockPos(3, 1, 2);
        helper.setBlock(sourcePos, ModBlocks.FLUID_TANK.get());
        helper.setBlock(targetPos, ModBlocks.FLUID_TANK.get());
        placeConduit(helper, cable, ModBlocks.PLASMA_CABLE.get());
        assertConnection(helper, cable, Direction.UP, CableConnection.MACHINE);
        assertConnection(helper, cable, Direction.EAST, CableConnection.MACHINE);

        helper.getBlockEntity(sourcePos, FluidTankBlockEntity.class).getTank().fill(FluidResource.of(ModFluids.PLASMA.get()), 4_000);
        FluidTankBlockEntity target = helper.getBlockEntity(targetPos, FluidTankBlockEntity.class);
        helper.succeedWhen(() -> helper.assertTrue(target.getTank().getAmount() > 0,
                "No plasma reached the tank through the cable"));
    }

    /**
     * A Plasma Cable takes plasma (up to its rate per insert) into a tank but refuses water, and doesn't join a
     * Fluid Pipe next to it.
     */
    private static void plasmaCableCarriesOnlyPlasma(GameTestHelper helper) {
        BlockPos pipe = new BlockPos(1, 1, 2);
        BlockPos cable = new BlockPos(2, 1, 2);
        BlockPos tankPos = new BlockPos(3, 1, 2);
        helper.setBlock(tankPos, ModBlocks.FLUID_TANK.get());
        placeConduit(helper, pipe, ModBlocks.FLUID_PIPE.get());
        placeConduit(helper, cable, ModBlocks.PLASMA_CABLE.get());
        assertConnection(helper, cable, Direction.EAST, CableConnection.MACHINE);
        assertConnection(helper, cable, Direction.WEST, CableConnection.NONE);
        assertConnection(helper, pipe, Direction.EAST, CableConnection.NONE);

        var handler = helper.getLevel().getCapability(Capabilities.Fluid.BLOCK, helper.absolutePos(cable), Direction.UP);
        helper.assertTrue(handler != null, "The plasma cable has no fluid capability");
        int water;
        int plasma;
        try (Transaction transaction = Transaction.openRoot()) {
            water = handler.insert(FluidResource.of(Fluids.WATER), 1_000, transaction);
            plasma = handler.insert(FluidResource.of(ModFluids.PLASMA.get()), FluidPipeBlock.PLASMA_CABLE_RATE.get() + 1_000, transaction);
            transaction.commit();
        }
        FluidTankBlockEntity tank = helper.getBlockEntity(tankPos, FluidTankBlockEntity.class);
        helper.assertTrue(water == 0, "The plasma cable carried " + water + " mB of water");
        helper.assertTrue(plasma == FluidPipeBlock.PLASMA_CABLE_RATE.get() && tank.getTank().getAmount() == plasma,
                "Expected one insert's worth of plasma in the tank, carried " + plasma + ", tank has " + tank.getTank().getAmount());
        helper.succeed();
    }

    /** A Containment Cell takes antimatter and nothing else; a Fluid Tank refuses antimatter. */
    private static void containmentCellHoldsOnlyAntimatter(GameTestHelper helper) {
        BlockPos cellPos = new BlockPos(1, 1, 2);
        BlockPos tankPos = new BlockPos(3, 1, 2);
        helper.setBlock(cellPos, ModBlocks.CONTAINMENT_CELL.get());
        helper.setBlock(tankPos, ModBlocks.FLUID_TANK.get());
        var cell = helper.getBlockEntity(cellPos, ContainmentCellBlockEntity.class).getTank();
        var tank = helper.getBlockEntity(tankPos, FluidTankBlockEntity.class).getTank();
        FluidResource antimatter = FluidResource.of(ModFluids.ANTIMATTER.get());
        int water;
        int contained;
        int tanked;
        try (Transaction transaction = Transaction.openRoot()) {
            water = cell.insert(FluidResource.of(Fluids.WATER), 1_000, transaction);
            contained = cell.insert(antimatter, 1_000, transaction);
            tanked = tank.insert(antimatter, 1_000, transaction);
            transaction.commit();
        }
        helper.assertTrue(water == 0, "The Containment Cell took " + water + " mB of water");
        helper.assertTrue(contained == 1_000 && cell.getAmount() == 1_000, "The Containment Cell should hold 1,000 mB of antimatter, took " + contained);
        helper.assertTrue(tanked == 0 && tank.getAmount() == 0, "The Fluid Tank took " + tanked + " mB of antimatter");
        helper.assertTrue(cell.getCapacity() == ContainmentCellBlockEntity.CAPACITY.get(),
                "The Containment Cell should be its configured size");
        helper.succeed();
    }

    /** Magnetic Conduit -> Containment Cell carries antimatter only, never joins a Fluid Pipe, and the pipe refuses antimatter. */
    private static void magneticConduitCarriesOnlyAntimatter(GameTestHelper helper) {
        BlockPos pipe = new BlockPos(1, 1, 2);
        BlockPos conduit = new BlockPos(2, 1, 2);
        BlockPos cellPos = new BlockPos(3, 1, 2);
        helper.setBlock(cellPos, ModBlocks.CONTAINMENT_CELL.get());
        placeConduit(helper, pipe, ModBlocks.FLUID_PIPE.get());
        placeConduit(helper, conduit, ModBlocks.MAGNETIC_CONDUIT.get());
        assertConnection(helper, conduit, Direction.EAST, CableConnection.MACHINE);
        assertConnection(helper, conduit, Direction.WEST, CableConnection.NONE);

        var conduitHandler = helper.getLevel().getCapability(Capabilities.Fluid.BLOCK, helper.absolutePos(conduit), Direction.UP);
        var pipeHandler = helper.getLevel().getCapability(Capabilities.Fluid.BLOCK, helper.absolutePos(pipe), Direction.UP);
        helper.assertTrue(conduitHandler != null && pipeHandler != null, "The conduit or pipe has no fluid capability");
        FluidResource antimatter = FluidResource.of(ModFluids.ANTIMATTER.get());
        int water;
        int carried;
        int piped;
        try (Transaction transaction = Transaction.openRoot()) {
            water = conduitHandler.insert(FluidResource.of(Fluids.WATER), 500, transaction);
            carried = conduitHandler.insert(antimatter, 500, transaction);
            piped = pipeHandler.insert(antimatter, 500, transaction);
            transaction.commit();
        }
        var cell = helper.getBlockEntity(cellPos, ContainmentCellBlockEntity.class).getTank();
        helper.assertTrue(water == 0, "The Magnetic Conduit carried " + water + " mB of water");
        helper.assertTrue(carried == 500 && cell.getAmount() == 500, "Expected 500 mB of antimatter in the cell, carried " + carried);
        helper.assertTrue(piped == 0, "The Fluid Pipe carried " + piped + " mB of antimatter");
        helper.succeed();
    }

    /** An Energy Cable next to a Plasma Cable doesn't connect to it either way (conduits only join their own kind). */
    private static void cableTiersDontJoin(GameTestHelper helper) {
        BlockPos energy = new BlockPos(1, 1, 2);
        BlockPos plasma = new BlockPos(2, 1, 2);
        placeConduit(helper, energy, ModBlocks.ENERGY_CABLE.get());
        placeConduit(helper, plasma, ModBlocks.PLASMA_CABLE.get());
        assertConnection(helper, energy, Direction.EAST, CableConnection.NONE);
        assertConnection(helper, plasma, Direction.WEST, CableConnection.NONE);
        helper.succeed();
    }

    /** Electronic Circuit + 100 mB plasma -> Plasma Circuit. */
    private static void circuitAssemblerMakesPlasmaCircuit(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.CIRCUIT_ASSEMBLER.get());
        PlasmaMachineBlockEntity machine = helper.getBlockEntity(pos, PlasmaMachineBlockEntity.class);
        ((MachineEnergyStorage) machine.getEnergyHandler()).set(ElectricMachineBlockEntity.TIER3_ENERGY_CAPACITY.get());
        machine.getTank().fill(FluidResource.of(ModFluids.PLASMA.get()), 150);
        machine.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(ModItems.ELECTRONIC_CIRCUIT.get()));
        helper.succeedWhen(() -> {
            ItemStack output = machine.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(output.is(ModItems.PLASMA_CIRCUIT.get()), "No Plasma Circuit yet (has " + output + ")");
            helper.assertTrue(machine.getTank().getAmount() == 50, "Expected 50 mB plasma left, has " + machine.getTank().getAmount());
        });
    }

    /**
     * Without water the Ore Washer waits; with a water source block next to it, it fills its water tank by itself and
     * washes raw iron into 3 Washed Iron.
     */
    private static void oreWasherTriplesWithWater(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ORE_WASHER.get());
        OreWasherBlockEntity washer = helper.getBlockEntity(pos, OreWasherBlockEntity.class);
        ((MachineEnergyStorage) washer.getEnergyHandler()).set(ElectricMachineBlockEntity.TIER3_ENERGY_CAPACITY.get());
        washer.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON));

        helper.runAfterDelay(OreWasherBlockEntity.PROCESS_TIME.get() + 10, () -> {
            helper.assertTrue(washer.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT).isEmpty(), "The washer ran without water");
            helper.setBlock(new BlockPos(2, 1, 3), Blocks.WATER);
            helper.succeedWhen(() -> {
                ItemStack output = washer.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
                helper.assertTrue(output.is(ModItems.WASHED_IRON.get()) && output.getCount() == 3,
                        "Expected 3 Washed Iron, got " + output);
            });
        });
    }

    /**
     * Upgrades: an Electric Granulator with 8 Speed upgrades finishes a raw iron in a fifth of the time (75 -> 15 ticks)
     * while a plain one is still working; one with 8 Energy upgrades uses about a quarter of the FE for the same ore.
     */
    private static void upgradesSpeedAndEnergy(GameTestHelper helper) {
        BlockPos plainPos = new BlockPos(1, 1, 2);
        BlockPos fastPos = new BlockPos(2, 1, 2);
        BlockPos thriftyPos = new BlockPos(3, 1, 2);
        for (BlockPos pos : List.of(plainPos, fastPos, thriftyPos)) {
            helper.setBlock(pos, ModBlocks.ELECTRIC_GRANULATOR.get());
        }
        ElectricMachineBlockEntity plain = helper.getBlockEntity(plainPos, ElectricMachineBlockEntity.class);
        ElectricMachineBlockEntity fast = helper.getBlockEntity(fastPos, ElectricMachineBlockEntity.class);
        ElectricMachineBlockEntity thrifty = helper.getBlockEntity(thriftyPos, ElectricMachineBlockEntity.class);
        helper.assertTrue(!plain.getUpgrades().canPlaceItem(2, new ItemStack(ModItems.GAS_UPGRADE.get()))
                && !plain.getUpgrades().canPlaceItem(3, new ItemStack(ModItems.LIQUID_UPGRADE.get())),
                "A granulator uses no fluid, so it shouldn't take Gas or Liquid upgrades");
        fast.getUpgrades().setItem(0, new ItemStack(ModItems.SPEED_UPGRADE.get(), 8));
        thrifty.getUpgrades().setItem(1, new ItemStack(ModItems.ENERGY_UPGRADE.get(), 8));
        int fe = 10_000;
        for (ElectricMachineBlockEntity machine : List.of(plain, fast, thrifty)) {
            ((MachineEnergyStorage) machine.getEnergyHandler()).set(fe);
            machine.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON));
        }
        helper.assertTrue(thrifty.getEnergyHandler().getCapacityAsLong() == 5L * ElectricMachineBlockEntity.ENERGY_CAPACITY.get(),
                "8 Energy upgrades should make the buffer 5x, it's " + thrifty.getEnergyHandler().getCapacityAsLong());
        helper.runAfterDelay(25, () -> {
            helper.assertTrue(!fast.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT).isEmpty(), "8 Speed upgrades didn't finish in 25 ticks");
            helper.assertTrue(plain.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT).isEmpty(), "The plain granulator finished too soon");
            helper.succeedWhen(() -> {
                helper.assertTrue(!plain.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT).isEmpty()
                        && !thrifty.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT).isEmpty(), "Still granulating");
                long plainUsed = fe - plain.getEnergyHandler().getAmountAsLong();
                long thriftyUsed = fe - thrifty.getEnergyHandler().getAmountAsLong();
                helper.assertTrue(thriftyUsed * 3 < plainUsed, "8 Energy upgrades used " + thriftyUsed + " FE vs " + plainUsed + " without");
            });
        });
    }

    /**
     * An Ore Washer with 8 Liquid upgrades uses 62 mB of water a wash instead of 250. Picked up with the wrench, the item
     * carries the upgrades (and the machine drops none); broken normally, it drops them.
     */
    /**
     * A Factory Upgrade Kit on a placed Electric Smelter turns it into an Electric Smelting Factory (facing kept, GUI not
     * opened, kit used up) with its FE, upgrades, input and output; on an Ore Purifier the Fusion kit keeps the oxygen and
     * the by-product too. The wrong tier's kit does nothing.
     */
    private static void factoryKitUpgradesMachine(GameTestHelper helper) {
        helper.assertTrue(Factories.upgrade(ModBlocks.ELECTRIC_SMELTER.get(), ModItems.PLASMA_FACTORY_KIT.get()) == null,
                "A Plasma kit mustn't upgrade an Electric Smelter");
        BlockPos pos = new BlockPos(1, 1, 2);
        helper.setBlock(pos, ModBlocks.ELECTRIC_SMELTER.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.EAST));
        ElectricMachineBlockEntity smelter = helper.getBlockEntity(pos, ElectricMachineBlockEntity.class);
        ((MachineEnergyStorage) smelter.getEnergyHandler()).set(5_000);
        smelter.getUpgrades().setItem(0, new ItemStack(ModItems.SPEED_UPGRADE.get(), 2));
        smelter.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON, 5));
        smelter.setItem(ElectricMachineBlockEntity.SLOT_OUTPUT, new ItemStack(Items.IRON_INGOT, 3));

        BlockPos purifierPos = new BlockPos(3, 1, 2);
        helper.setBlock(purifierPos, ModBlocks.ORE_PURIFIER.get());
        OrePurifierBlockEntity purifier = helper.getBlockEntity(purifierPos, OrePurifierBlockEntity.class);
        purifier.getOxygen().fill(FluidResource.of(ModFluids.OXYGEN.get()), 500);
        purifier.setItem(OrePurifierBlockEntity.SLOT_BYPRODUCT, new ItemStack(ModItems.PURIFIED_GOLD.get(), 4));

        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        for (BlockPos at : List.of(pos, purifierPos)) {
            BlockPos absolute = helper.absolutePos(at);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(at == pos ? ModItems.ELECTRIC_FACTORY_KIT.get() : ModItems.FUSION_FACTORY_KIT.get()));
            player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(absolute).add(0, 0.5, 0), Direction.UP, absolute, false));
            helper.assertTrue(player.getMainHandItem().isEmpty(), "The kit should be used up");
        }
        helper.assertTrue(player.containerMenu == player.inventoryMenu, "Using a kit shouldn't open the GUI");
        helper.assertBlockPresent(ModBlocks.ELECTRIC_SMELTING_FACTORY.get(), pos);
        helper.assertTrue(helper.getBlockState(pos).getValue(MachineBlock.FACING) == Direction.EAST, "The factory should face the way the smelter did");
        ElectricMachineBlockEntity factory = helper.getBlockEntity(pos, ElectricMachineBlockEntity.class);
        helper.assertTrue(factory.lanes() == 2, "The Electric Smelting Factory should have 2 lanes, has " + factory.lanes());
        helper.assertTrue(factory.getEnergyHandler().getAmountAsLong() == 5_000, "FE not kept: " + factory.getEnergyHandler().getAmountAsLong());
        helper.assertTrue(factory.getUpgrades().getItem(0).getCount() == 2, "Speed upgrades not kept");
        int raw = factory.getItem(factory.inputSlot(0)).getCount() + factory.getItem(factory.inputSlot(1)).getCount();
        helper.assertTrue(raw == 5, "The 5 raw iron should be in the factory, found " + raw);
        helper.assertTrue(factory.getItem(factory.outputSlot(0)).is(Items.IRON_INGOT) && factory.getItem(factory.outputSlot(0)).getCount() == 3,
                "The 3 ingots should be in lane 1's output");

        helper.assertBlockPresent(ModBlocks.PURIFYING_FACTORY.get(), purifierPos);
        OrePurifierBlockEntity purifying = helper.getBlockEntity(purifierPos, OrePurifierBlockEntity.class);
        helper.assertTrue(purifying.lanes() == 3, "The Purifying Factory should have 3 lanes");
        helper.assertTrue(purifying.getOxygen().getAmount() == 500, "Oxygen not kept: " + purifying.getOxygen().getAmount());
        helper.assertTrue(purifying.getItem(2 * purifying.lanes()).is(ModItems.PURIFIED_GOLD.get()), "The by-product should be in the factory's by-product slot");
        int drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(pos)).inflate(4)).size();
        helper.assertTrue(drops == 0, "Nothing should drop, " + drops + " item entities did");
        helper.succeed();
    }

    /**
     * Factory lanes work side by side: 2 raw iron in an Electric Smelting Factory and 8 in an Antimatter Smelting
     * Factory are spread over the lanes and done in the time one or two items take. Piped-in items go to the emptiest lane.
     */
    private static void factoryLanesWorkSideBySide(GameTestHelper helper) {
        BlockPos twoPos = new BlockPos(1, 1, 2);
        BlockPos fourPos = new BlockPos(3, 1, 2);
        helper.setBlock(twoPos, ModBlocks.ELECTRIC_SMELTING_FACTORY.get());
        helper.setBlock(fourPos, ModBlocks.ANTIMATTER_SMELTING_FACTORY.get());
        ElectricMachineBlockEntity two = helper.getBlockEntity(twoPos, ElectricMachineBlockEntity.class);
        ElectricMachineBlockEntity four = helper.getBlockEntity(fourPos, ElectricMachineBlockEntity.class);
        helper.assertTrue(two.lanes() == 2 && four.lanes() == 4, "Expected 2 and 4 lanes");

        ItemStack raw = new ItemStack(Items.RAW_IRON);
        two.setItem(two.inputSlot(0), raw.copy());
        helper.assertTrue(!two.canPlaceItemThroughFace(two.inputSlot(0), raw, Direction.UP)
                && two.canPlaceItemThroughFace(two.inputSlot(1), raw, Direction.UP), "A piped-in item should go to the empty lane");
        two.setItem(two.inputSlot(0), raw.copyWithCount(2));
        four.setItem(four.inputSlot(0), raw.copyWithCount(8));
        for (ElectricMachineBlockEntity factory : List.of(two, four)) {
            ((MachineEnergyStorage) factory.getEnergyHandler()).set((int) factory.getEnergyHandler().getCapacityAsLong());
        }
        int twoTime = two.getTotalProcessTime();
        int fourTime = four.getTotalProcessTime();
        helper.runAfterDelay(Math.max(twoTime + 8, 2 * fourTime + 12), () -> {
            helper.assertTrue(smelted(two) == 2, "2 lanes should smelt 2 raw iron in one item's time, made " + smelted(two));
            helper.assertTrue(smelted(four) == 8, "4 lanes should smelt 8 raw iron in two items' time, made " + smelted(four));
            helper.succeed();
        });
    }

    /**
     * Shift-clicking upgrades into a machine (owner, 2026-11-18): they go into their upgrade slot only (up to 8) and never
     * into the input, and one the machine doesn't take (Liquid in a smelter) stays in the inventory. Same for a factory.
     */
    private static void upgradesShiftClickOnlyIntoUpgradeSlots(GameTestHelper helper) {
        BlockPos smelterPos = new BlockPos(1, 1, 2);
        BlockPos factoryPos = new BlockPos(3, 1, 2);
        helper.setBlock(smelterPos, ModBlocks.ELECTRIC_SMELTER.get());
        helper.setBlock(factoryPos, ModBlocks.ELECTRIC_SMELTING_FACTORY.get());
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        for (BlockPos pos : List.of(smelterPos, factoryPos)) {
            ElectricMachineBlockEntity machine = helper.getBlockEntity(pos, ElectricMachineBlockEntity.class);
            AbstractContainerMenu menu = machine.createMenu(0, player.getInventory(), player);
            int firstInventorySlot = ((ControllableMenu) menu).upgradeSlotStart() - 36; // the main inventory's first row
            player.getInventory().setItem(9, new ItemStack(ModItems.SPEED_UPGRADE.get(), 64));
            player.getInventory().setItem(10, new ItemStack(ModItems.LIQUID_UPGRADE.get(), 64));
            menu.clicked(firstInventorySlot, 0, ContainerInput.QUICK_MOVE, player);
            menu.clicked(firstInventorySlot + 1, 0, ContainerInput.QUICK_MOVE, player);
            helper.assertTrue(machine.getUpgrades().getItem(UpgradeType.SPEED.ordinal()).getCount() == UpgradeType.MAX,
                    pos + ": 8 Speed upgrades should go into the upgrade slot");
            helper.assertTrue(player.getInventory().getItem(9).getCount() == 64 - UpgradeType.MAX,
                    pos + ": the other 56 should stay in the inventory, " + player.getInventory().getItem(9));
            helper.assertTrue(player.getInventory().getItem(10).getCount() == 64, pos + ": the smelter takes no Liquid upgrades");
            for (int lane = 0; lane < machine.lanes(); lane++) {
                helper.assertTrue(machine.getItem(machine.inputSlot(lane)).isEmpty(),
                        pos + ": an upgrade went into input " + lane + ": " + machine.getItem(machine.inputSlot(lane)));
            }
        }
        helper.succeed();
    }

    /**
     * The Ore Miner's snake (owner, 2026-11-22): facing north, chunk 1 is west of its own, then its own, then east; the
     * next row runs back east to west, one chunk north; the last is the far right. Facing east the area turns with it.
     */
    private static void oreMinerSnakeOrder(GameTestHelper helper) {
        ChunkPos home = new ChunkPos(0, 0);
        int[][] north = {{-1, 0}, {0, 0}, {1, 0}, {1, -1}, {0, -1}, {-1, -1}, {-1, -2}, {0, -2}, {1, -2}};
        for (int i = 0; i < 9; i++) {
            ChunkPos at = OreMinerBlockEntity.chunkAt(home, Direction.NORTH, 3, i);
            helper.assertTrue(at.x() == north[i][0] && at.z() == north[i][1], "Facing north, chunk " + (i + 1) + " is " + at);
        }
        ChunkPos first = OreMinerBlockEntity.chunkAt(home, Direction.EAST, 3, 0);
        ChunkPos last = OreMinerBlockEntity.chunkAt(home, Direction.EAST, 3, 8);
        helper.assertTrue(first.x() == 0 && first.z() == -1 && last.x() == 2 && last.z() == 1,
                "Facing east, the area should turn with it: first " + first + ", last " + last);
        ChunkPos biggest = OreMinerBlockEntity.chunkAt(home, Direction.NORTH, 11, 120);
        helper.assertTrue(biggest.x() == 5 && biggest.z() == -10, "The Singularity miner's last chunk is " + biggest);
        helper.succeed();
    }

    /**
     * A Plasma Ore Miner with its circuit and a whitelist (deepslate emerald ore, nether quartz ore) pulls those two out of
     * its own chunk, no digging: their drops land in its outputs, deepslate and stone fill the spots, and an iron ore it
     * isn't told to mine stays. (A whitelist of ores no other test uses keeps it off their blocks.)
     */
    private static void oreMinerMinesItsChunk(GameTestHelper helper) {
        BlockPos minerPos = new BlockPos(2, 1, 2);
        helper.setBlock(minerPos, ModBlocks.PLASMA_ORE_MINER.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        helper.setBlock(minerPos.above(), ModBlocks.CREATIVE_ENERGY_BATTERY.get());
        BlockPos absolute = helper.absolutePos(minerPos);
        int dx = (absolute.getX() & 15) == 15 ? -1 : 1; // stay inside the miner's own chunk
        int dz = (absolute.getZ() & 15) == 15 ? -1 : 1;
        BlockPos emerald = minerPos.offset(dx, 0, 0);
        BlockPos quartz = minerPos.offset(0, 0, dz);
        BlockPos iron = minerPos.offset(dx, 0, dz);
        helper.setBlock(emerald, Blocks.DEEPSLATE_EMERALD_ORE);
        helper.setBlock(quartz, Blocks.NETHER_QUARTZ_ORE);
        helper.setBlock(iron, Blocks.IRON_ORE);
        OreMinerBlockEntity miner = helper.getBlockEntity(minerPos, OreMinerBlockEntity.class);
        miner.filterView.setItem(0, new ItemStack(ModItems.PLASMA_CIRCUIT.get()));
        miner.filterView.setItem(1, new ItemStack(Items.DEEPSLATE_EMERALD_ORE));
        miner.filterView.setItem(2, new ItemStack(Items.NETHER_QUARTZ_ORE));
        miner.getControls().setSide(RelativeSide.BOTTOM, SideMode.NONE); // keep the drops in to count them
        helper.runAfterDelay(20, () -> { // placed miners wait for Start
            helper.assertBlockPresent(Blocks.DEEPSLATE_EMERALD_ORE, emerald);
            miner.handleButton(OreMinerBlockEntity.BUTTON_RUN); // Start (from chunk 0)
            miner.jumpTo(1); // its own chunk
        });
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.DEEPSLATE, emerald);
            helper.assertBlockPresent(Blocks.STONE, quartz);
            helper.assertBlockPresent(Blocks.IRON_ORE, iron);
            int emeralds = 0;
            int quartzes = 0;
            for (int slot = 0; slot < miner.getContainerSize(); slot++) {
                ItemStack stack = miner.getItem(slot);
                emeralds += stack.is(Items.EMERALD) ? stack.getCount() : 0;
                quartzes += stack.is(Items.QUARTZ) ? stack.getCount() : 0;
            }
            helper.assertTrue(emeralds == 1 && quartzes == 1, "Expected an emerald and a quartz in the outputs, got " + emeralds + " / " + quartzes);
            assertUsage(helper, miner, player, 150); // 3,000 FE per ore over 20 ticks
            miner.getControls().setRedstone(RedstoneMode.HIGH); // stop it before it reaches the next chunk
        });
    }

    /**
     * Crafting a machine that carries upgrades (wrench pickup) into the next tier gives the cards back in the grid (owner,
     * 2026-12-01): an Electric Granulator with 3 Speed, 8 Energy and 1 Liquid -> Plasma Granulator leaves all of them,
     * the first in the granulator's own slot. A machine without upgrades leaves nothing.
     */
    private static void machineCraftingGivesUpgradesBack(GameTestHelper helper) {
        var holder = helper.getLevel().getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, ComminutionCraft.id("plasma_granulator")));
        helper.assertTrue(holder.isPresent(), "The plasma granulator recipe didn't load");
        var recipe = (CraftingRecipe) holder.get().value();
        ItemStack upgraded = new ItemStack(ModItems.ELECTRIC_GRANULATOR.get());
        upgraded.set(ModDataComponents.UPGRADES.get(), List.of(3, 8, 0, 1)); // Speed, Energy, Gas, Liquid
        for (ItemStack machine : List.of(upgraded, new ItemStack(ModItems.ELECTRIC_GRANULATOR.get()))) {
            ItemStack iron = new ItemStack(Items.IRON_INGOT);
            ItemStack gold = new ItemStack(Items.GOLD_INGOT);
            ItemStack circuit = new ItemStack(ModItems.PLASMA_CIRCUIT.get());
            var input = CraftingInput.of(3, 3, List.of(iron, circuit, iron.copy(), gold, machine, gold.copy(), iron.copy(), circuit.copy(), iron.copy()));
            helper.assertTrue(recipe.matches(input, helper.getLevel()), "The granulator grid doesn't match the plasma granulator recipe");
            var rest = recipe.getRemainingItems(input);
            int[] cards = new int[UpgradeType.values().length];
            for (ItemStack left : rest) {
                UpgradeType type = UpgradeType.of(left);
                if (type != null) {
                    cards[type.ordinal()] += left.getCount();
                }
            }
            int[] expected = machine == upgraded ? new int[] {3, 8, 0, 1} : new int[4];
            helper.assertTrue(Arrays.equals(cards, expected), "Expected cards " + Arrays.toString(expected)
                    + " back in the grid, got " + Arrays.toString(cards));
            helper.assertTrue(machine != upgraded || UpgradeType.of(rest.get(4)) != null, "The first card should go where the machine was");
        }
        helper.succeed();
    }

    /**
     * A whitelist also mines blocks that aren't ores (owner, 2026-12-05): glowstone comes out as dust and stone fills its
     * spot, while a listed barrel (a block entity) and bedrock (unbreakable) stay.
     */
    private static void oreMinerMinesWhitelistedBlocks(GameTestHelper helper) {
        BlockPos minerPos = new BlockPos(2, 1, 2);
        helper.setBlock(minerPos, ModBlocks.PLASMA_ORE_MINER.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        helper.setBlock(minerPos.above(), ModBlocks.CREATIVE_ENERGY_BATTERY.get());
        BlockPos absolute = helper.absolutePos(minerPos);
        int dx = (absolute.getX() & 15) == 15 ? -1 : 1; // stay inside the miner's own chunk
        int dz = (absolute.getZ() & 15) == 15 ? -1 : 1;
        BlockPos glowstone = minerPos.offset(dx, 0, 0);
        BlockPos barrel = minerPos.offset(0, 0, dz);
        BlockPos bedrock = minerPos.offset(dx, 0, dz);
        helper.setBlock(glowstone, Blocks.GLOWSTONE);
        helper.setBlock(barrel, Blocks.BARREL);
        helper.setBlock(bedrock, Blocks.BEDROCK);
        OreMinerBlockEntity miner = helper.getBlockEntity(minerPos, OreMinerBlockEntity.class);
        miner.filterView.setItem(0, new ItemStack(ModItems.PLASMA_CIRCUIT.get()));
        miner.filterView.setItem(1, new ItemStack(Items.GLOWSTONE));
        miner.filterView.setItem(2, new ItemStack(Items.BARREL));
        miner.filterView.setItem(3, new ItemStack(Items.BEDROCK));
        miner.getControls().setSide(RelativeSide.BOTTOM, SideMode.NONE); // keep the drops in to count them
        helper.runAfterDelay(20, () -> {
            miner.handleButton(OreMinerBlockEntity.BUTTON_RUN);
            miner.jumpTo(1); // its own chunk
        });
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.STONE, glowstone);
            helper.assertBlockPresent(Blocks.BARREL, barrel);
            helper.assertBlockPresent(Blocks.BEDROCK, bedrock);
            int dust = 0;
            for (int slot = 0; slot < miner.getContainerSize(); slot++) {
                ItemStack stack = miner.getItem(slot);
                dust += stack.is(Items.GLOWSTONE_DUST) ? stack.getCount() : 0;
            }
            helper.assertTrue(dust > 0, "Expected glowstone dust in the outputs");
            miner.getControls().setRedstone(RedstoneMode.HIGH); // stop it before it reaches the next chunk
        });
    }

    /**
     * Allthemodium's ores are unbreakable (hardness -1) and on 1.21.1 only their items are in {@code c:ores}: the miner
     * still finds and takes them (owner, 2026-12-07). Uses the real Vibranium Ore, so it only checks something when
     * Allthemodium is loaded (it is in the dev runs).
     */
    private static void oreMinerMinesAllthemodiumOres(GameTestHelper helper) {
        Block vibranium = BuiltInRegistries.BLOCK.getOptional(Identifier.fromNamespaceAndPath("allthemodium", "vibranium_ore")).orElse(null);
        if (vibranium == null) {
            helper.succeed(); // Allthemodium isn't loaded
            return;
        }
        BlockPos minerPos = new BlockPos(2, 1, 2);
        helper.setBlock(minerPos, ModBlocks.ELECTRIC_ORE_MINER.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        helper.setBlock(minerPos.above(), ModBlocks.CREATIVE_ENERGY_BATTERY.get());
        BlockPos absolute = helper.absolutePos(minerPos);
        BlockPos ore = minerPos.offset((absolute.getX() & 15) == 15 ? -1 : 1, 0, 0); // inside the miner's own chunk
        helper.setBlock(ore, vibranium);
        helper.assertTrue(OreMinerBlockEntity.isOre(vibranium.defaultBlockState()), "Vibranium Ore should count as an ore");
        OreMinerBlockEntity miner = helper.getBlockEntity(minerPos, OreMinerBlockEntity.class);
        miner.getControls().setSide(RelativeSide.BOTTOM, SideMode.NONE); // keep the drops in to see them
        helper.runAfterDelay(20, () -> {
            miner.handleButton(OreMinerBlockEntity.BUTTON_RUN);
            miner.jumpTo(1); // its own chunk
        });
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.STONE, ore);
            boolean dropped = false;
            for (int slot = 0; slot < miner.getContainerSize(); slot++) {
                dropped |= BuiltInRegistries.ITEM.getKey(miner.getItem(slot).getItem()).getPath().contains("vibranium");
            }
            helper.assertTrue(dropped, "Expected raw vibranium in the outputs");
            miner.getControls().setRedstone(RedstoneMode.HIGH); // stop it before it reaches the next chunk
        });
    }

    /**
     * Flowing water and lava don't knock cables and pipes off (owner 2026-12-08): conduits are waterloggable, so water
     * can't flow into them and lava can't either. A pipe placed in a water source fills with it.
     */
    private static void conduitsSurviveFlowingFluids(GameTestHelper helper) {
        BlockPos cable = new BlockPos(2, 1, 1);
        BlockPos pipe = new BlockPos(2, 1, 3);
        helper.setBlock(cable, ModBlocks.ENERGY_CABLE.get());
        helper.setBlock(pipe, ModBlocks.ITEM_PIPE.get());
        helper.setBlock(cable.west(), Blocks.WATER);
        helper.setBlock(pipe.west(), Blocks.LAVA);
        BlockPos soaked = new BlockPos(4, 1, 1);
        helper.setBlock(soaked, Blocks.WATER);
        helper.setBlock(soaked, ModBlocks.FLUID_PIPE.get().defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true));
        helper.runAfterDelay(80, () -> {
            helper.assertBlockPresent(ModBlocks.ENERGY_CABLE.get(), cable);
            helper.assertBlockPresent(ModBlocks.ITEM_PIPE.get(), pipe);
            helper.assertTrue(helper.getLevel().getFluidState(helper.absolutePos(soaked)).is(Fluids.WATER),
                    "A waterlogged pipe should hold water");
            helper.succeed();
        });
    }

    /**
     * Every energy cable tier has a block entity, and FE asked for through it (the way Flux Networks' Flux Point
     * finds its neighbours: block entity first, then the capability) reaches the battery on the other end.
     */
    private static void energyCablesHaveBlockEntities(GameTestHelper helper) {
        ConduitBlock[] cables = {ModBlocks.ENERGY_CABLE.get(), ModBlocks.FUSION_CABLE.get(),
                ModBlocks.ANTIMATTER_CABLE.get(), ModBlocks.SINGULARITY_CABLE.get()};
        for (int i = 0; i < cables.length; i++) {
            BlockPos pos = new BlockPos(i, 1, 4);
            helper.setBlock(pos, cables[i]);
            helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(pos)) instanceof EnergyCableBlockEntity,
                    cables[i].getName().getString() + " has no block entity");
        }
        BlockPos battery = new BlockPos(1, 1, 2);
        BlockPos cable = new BlockPos(2, 1, 2);
        helper.setBlock(battery, ModBlocks.PLASMA_ENERGY_BATTERY.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        placeConduit(helper, cable, ModBlocks.ENERGY_CABLE.get());
        BlockPos absolute = helper.absolutePos(cable);
        BlockEntity cableEntity = helper.getLevel().getBlockEntity(absolute);
        helper.assertTrue(cableEntity != null, "The energy cable has no block entity");
        EnergyHandler handler = Capabilities.Energy.BLOCK.getCapability(helper.getLevel(), absolute,
                cableEntity.getBlockState(), cableEntity, Direction.EAST);
        helper.assertTrue(handler != null, "The cable's block entity gives no FE capability");
        int moved = insertCommitted(handler, 500);
        helper.assertTrue(moved == 500, "The cable should pass 500 FE on, passed " + moved);
        helper.assertTrue(helper.getBlockEntity(battery, EnergyBatteryBlockEntity.class).getEnergy() == 500,
                "The battery should hold 500 FE");
        helper.succeed();
    }

    /**
     * Start begins again from the first chunk with a fresh scan (owner, 2026-12-01: a filter changed while stopped
     * was ignored, since the miner carried on with the ore list it had already scanned).
     */
    private static void oreMinerStartScansAgain(GameTestHelper helper) {
        BlockPos minerPos = new BlockPos(2, 1, 2);
        helper.setBlock(minerPos, ModBlocks.PLASMA_ORE_MINER.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        helper.setBlock(minerPos.above(), ModBlocks.CREATIVE_ENERGY_BATTERY.get());
        OreMinerBlockEntity miner = helper.getBlockEntity(minerPos, OreMinerBlockEntity.class);
        helper.runAfterDelay(20, () -> {
            miner.handleButton(OreMinerBlockEntity.BUTTON_RUN);
            miner.jumpTo(3);
        });
        helper.runAfterDelay(22, () -> {
            int before = miner.dataAccess().get(OreMinerBlockEntity.DATA_CHUNK);
            helper.assertTrue(before >= 4, "Expected the miner past chunk 3, it shows chunk " + before);
            miner.handleButton(OreMinerBlockEntity.BUTTON_RUN); // Stop
            miner.handleButton(OreMinerBlockEntity.BUTTON_RUN); // Start
            int after = miner.dataAccess().get(OreMinerBlockEntity.DATA_CHUNK);
            int phase = miner.dataAccess().get(OreMinerBlockEntity.DATA_PHASE);
            helper.assertTrue(after == 1 && phase == OreMinerBlockEntity.Phase.SCANNING.ordinal(),
                    "Start should scan chunk 1 again, it shows chunk " + after + " in phase " + phase);
            miner.handleButton(OreMinerBlockEntity.BUTTON_RUN); // stop it again
            helper.succeed();
        });
    }

    /**
     * Fennec Fox taming (owner, 2026-11-22): raw rabbit does nothing for a player who isn't sneaking; sneaking, each one
     * is a 1 in 3 chance, and a tamed fox belongs to that player and sits.
     */
    private static void fennecFoxTamesOnlyWhenSneaking(GameTestHelper helper) {
        FennecFox fox = helper.spawn(ModEntities.FENNEC_FOX.get(), new BlockPos(2, 1, 2));
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.RABBIT, 64));
        fox.mobInteract(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(!fox.isTame() && player.getMainHandItem().getCount() == 64, "Standing up, the fox shouldn't take the rabbit");
        player.setShiftKeyDown(true);
        for (int i = 0; i < 60 && !fox.isTame(); i++) {
            fox.mobInteract(player, InteractionHand.MAIN_HAND);
        }
        helper.assertTrue(fox.isTame() && fox.isOwnedBy(player) && fox.isOrderedToSit(), "Sneaking with raw rabbit should tame it (and it sits)");
        helper.assertTrue(player.getMainHandItem().getCount() < 64, "Taming should use up rabbit");
        helper.succeed();
    }

    /** Two tamed Fennec Foxes in love can breed, and the baby belongs to the same owner; a wild one can't breed. */
    private static void fennecFoxBreedsWhenTamed(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        FennecFox a = helper.spawn(ModEntities.FENNEC_FOX.get(), new BlockPos(1, 1, 2));
        FennecFox b = helper.spawn(ModEntities.FENNEC_FOX.get(), new BlockPos(3, 1, 2));
        FennecFox wild = helper.spawn(ModEntities.FENNEC_FOX.get(), new BlockPos(2, 1, 3));
        a.tame(player);
        b.tame(player);
        for (FennecFox fox : List.of(a, b, wild)) {
            fox.setInLove(player);
        }
        helper.assertTrue(a.canMate(b), "Two tamed foxes in love should be able to breed");
        helper.assertTrue(!a.canMate(wild) && !wild.canMate(b), "A wild fox mustn't breed");
        FennecFox baby = a.getBreedOffspring(helper.getLevel(), b);
        helper.assertTrue(baby != null && baby.isTame() && baby.isOwnedBy(player), "The baby should be tame and the same player's");
        helper.succeed();
    }

    private static int smelted(ElectricMachineBlockEntity factory) {
        int count = 0;
        for (int lane = 0; lane < factory.lanes(); lane++) {
            count += factory.getItem(factory.outputSlot(lane)).getCount();
        }
        return count;
    }

    private static void upgradesLiquidAndPickup(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ORE_WASHER.get());
        OreWasherBlockEntity washer = helper.getBlockEntity(pos, OreWasherBlockEntity.class);
        helper.assertTrue(washer.getUpgrades().canPlaceItem(3, new ItemStack(ModItems.LIQUID_UPGRADE.get()))
                && !washer.getUpgrades().canPlaceItem(2, new ItemStack(ModItems.GAS_UPGRADE.get())),
                "The Ore Washer uses water: it should take Liquid upgrades but not Gas");
        washer.getUpgrades().setItem(3, new ItemStack(ModItems.LIQUID_UPGRADE.get(), 8));
        ((MachineEnergyStorage) washer.getEnergyHandler()).set(ElectricMachineBlockEntity.TIER3_ENERGY_CAPACITY.get());
        washer.getWater().fill(FluidResource.of(Fluids.WATER), 300);
        washer.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON));
        helper.succeedWhen(() -> {
            helper.assertTrue(!washer.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT).isEmpty(), "Still washing");
            helper.assertTrue(washer.getWater().getAmount() == 300 - 62, "Expected 62 mB used, " + (300 - washer.getWater().getAmount()) + " were");
            // what the wrench puts on the picked-up item
            List<Integer> carried = washer.collectComponents().get(ModDataComponents.UPGRADES.get());
            helper.assertTrue(carried != null && carried.equals(List.of(0, 0, 0, 8)), "The picked-up item should carry 8 Liquid upgrades, has " + carried);
            // broken normally: the upgrades drop
            helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
            int dropped = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                            new AABB(helper.absolutePos(pos)).inflate(2))
                    .stream().filter(e -> e.getItem().is(ModItems.LIQUID_UPGRADE.get())).mapToInt(e -> e.getItem().getCount()).sum();
            helper.assertTrue(dropped == 8, "Breaking it should drop the 8 Liquid upgrades, dropped " + dropped);
        });
    }

    /**
     * The guide book: with Patchouli installed (it is in the dev setup), a book + a Wrench crafts the Comminution Craft
     * guide, and the Wrench comes back.
     */
    /** A purpleheart sapling on dirt grows into a tall, straight tree: a trunk of 9-14 logs with leaves on top. */
    private static void purpleheartSaplingGrows(GameTestHelper helper) {
        var wood = ModBlocks.PURPLEHEART;
        BlockPos pos = new BlockPos(4, 1, 4);
        helper.setBlock(pos.below(), Blocks.DIRT);
        helper.setBlock(pos, wood.sapling.get());
        BlockPos absolute = helper.absolutePos(pos);
        var level = helper.getLevel();
        for (int i = 0; i < 20 && !level.getBlockState(absolute).is(wood.log.get()); i++) {
            var state = level.getBlockState(absolute);
            if (state.getBlock() instanceof SaplingBlock sapling) {
                sapling.advanceTree(level, absolute, state, level.getRandom());
            }
        }
        helper.assertBlockPresent(wood.log.get(), pos);
        int trunk = 0;
        while (level.getBlockState(absolute.above(trunk)).is(wood.log.get())) {
            trunk++;
        }
        helper.assertTrue(trunk >= 9 && trunk <= 14, "The trunk should be 9-14 logs tall, but is " + trunk);
        helper.assertTrue(level.getBlockState(absolute.above(trunk)).is(wood.leaves.get()), "The crown should sit on top of the trunk");
        helper.succeed();
    }

    /** Right-clicking a purpleheart log with an axe strips it (the neoforge:strippables data map). */
    private static void purpleheartAxeStripsLog(GameTestHelper helper) {
        var wood = ModBlocks.PURPLEHEART;
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, wood.log.get());
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        ItemStack axe = new ItemStack(Items.IRON_AXE);
        player.setItemInHand(InteractionHand.MAIN_HAND, axe);
        BlockPos absolute = helper.absolutePos(pos);
        player.gameMode.useItemOn(player, helper.getLevel(), axe, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absolute).add(0, 0.5, 0), Direction.UP, absolute, false));
        helper.assertBlockPresent(wood.strippedLog.get(), pos);
        helper.succeed();
    }

    /** Purpleheart burns and fuels furnaces like oak, its signs get sign block entities, and its sapling fits in a pot. */
    private static void purpleheartWoodBasics(GameTestHelper helper) {
        var wood = ModBlocks.PURPLEHEART;
        var level = helper.getLevel();
        BlockPos planks = new BlockPos(1, 1, 1);
        BlockPos sign = new BlockPos(3, 1, 1);
        BlockPos hangingSign = new BlockPos(3, 2, 3);
        helper.setBlock(planks, wood.planks.get());
        helper.setBlock(sign, wood.sign.get());
        helper.setBlock(hangingSign.above(), Blocks.OAK_PLANKS);
        helper.setBlock(hangingSign, wood.hangingSign.get());

        var planksState = level.getBlockState(helper.absolutePos(planks));
        helper.assertTrue(planksState.getFlammability(level, helper.absolutePos(planks), Direction.UP) == 20,
                "Purpleheart planks should burn like oak planks");
        helper.assertTrue(wood.leaves.get().defaultBlockState().getFlammability(level, helper.absolutePos(planks), Direction.UP) == 60,
                "Purpleheart leaves should burn like oak leaves");
        helper.assertTrue(level.fuelValues().burnDuration(new ItemStack(wood.planks.get())) == 300, "Purpleheart planks should be furnace fuel");
        helper.assertTrue(level.fuelValues().burnDuration(new ItemStack(wood.log.get())) == 300, "Purpleheart logs should be furnace fuel");
        helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(sign)) instanceof SignBlockEntity,
                "A purpleheart sign should have a sign block entity");
        helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(hangingSign)) instanceof HangingSignBlockEntity,
                "A purpleheart hanging sign should have a hanging sign block entity");
        var pots = ((FlowerPotBlock) Blocks.FLOWER_POT).getFullPotsView();
        helper.assertTrue(pots.containsKey(wood.sapling.getId()) && pots.get(wood.sapling.getId()).get() == wood.pottedSapling.get(),
                "A flower pot should take the purpleheart sapling");
        helper.succeed();
    }

    /** One coal crafts 8 Tiny Coal; each burns 200 ticks (one furnace item) and the Coal Smelter takes it as fuel. */
    private static void tinyCoalRecipeAndFuel(GameTestHelper helper) {
        var recipes = helper.getLevel().getServer().getRecipeManager();
        var holder = recipes.byKey(ResourceKey.create(Registries.RECIPE, ComminutionCraft.id("tiny_coal")));
        helper.assertTrue(holder.isPresent(), "The tiny coal recipe didn't load");
        var input = CraftingInput.of(1, 1, List.of(new ItemStack(Items.COAL)));
        ItemStack result = ((CraftingRecipe) holder.get().value()).assemble(input);
        helper.assertTrue(result.is(ModItems.TINY_COAL.get()) && result.getCount() == 8, "1 coal should make 8 Tiny Coal, got " + result);
        int burn = helper.getLevel().fuelValues().burnDuration(new ItemStack(ModItems.TINY_COAL.get()));
        helper.assertTrue(burn == 200, "Tiny Coal should burn 200 ticks (one furnace item), but burns " + burn);
        helper.succeed();
    }

    /**
     * A survival player right-clicking an Ore Washer (and the Antimatter Washer) with a water bucket pours 1,000 mB in and
     * keeps the empty bucket, without opening the GUI; an empty bucket can't take the water back out.
     */
    private static void waterBucketFillsOreWasher(GameTestHelper helper) {
        for (var block : List.of(ModBlocks.ORE_WASHER.get(), ModBlocks.ANTIMATTER_WASHER.get())) {
            BlockPos pos = block == ModBlocks.ORE_WASHER.get() ? new BlockPos(1, 1, 2) : new BlockPos(3, 1, 2);
            helper.setBlock(pos, block);
            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            player.setGameMode(GameType.SURVIVAL);
            BlockPos absolute = helper.absolutePos(pos);
            var hit = new BlockHitResult(Vec3.atCenterOf(absolute).add(0, 0.5, 0), Direction.UP, absolute, false);
            var washer = helper.getBlockEntity(pos, OreWasherBlockEntity.class);

            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
            player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
            helper.assertTrue(washer.getWater().getAmount() == 1000, block + " should hold 1,000 mB after a bucket, but holds " + washer.getWater().getAmount());
            helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "The player should keep an empty bucket, but holds " + player.getMainHandItem());
            helper.assertTrue(player.containerMenu == player.inventoryMenu, "Pouring the bucket shouldn't open the GUI");

            player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
            helper.assertTrue(washer.getWater().getAmount() == 1000, "An empty bucket mustn't take water out of " + block);
        }
        helper.succeed();
    }

    /**
     * Switched off by redstone (High, no signal), machines stop working but still push out what they hold (owner,
     * 2026-11-14): an Electric Smelter's ingots go into the chest below without its raw iron being smelted, an Electric
     * Generator's stored FE goes into the granulator next to it, a water generator's water goes into the tank below.
     */
    private static void switchedOffMachinesStillOutput(GameTestHelper helper) {
        BlockPos smelterPos = new BlockPos(1, 1, 1);
        BlockPos chestPos = new BlockPos(1, 0, 1);
        helper.setBlock(chestPos, Blocks.CHEST);
        helper.setBlock(smelterPos, ModBlocks.ELECTRIC_SMELTER.get());
        ElectricMachineBlockEntity smelter = helper.getBlockEntity(smelterPos, ElectricMachineBlockEntity.class);
        smelter.getControls().setRedstone(RedstoneMode.HIGH);
        smelter.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON));
        smelter.setItem(ElectricMachineBlockEntity.SLOT_OUTPUT, new ItemStack(Items.IRON_INGOT, 5));
        if (smelter.getEnergyHandler() instanceof MachineEnergyStorage power) {
            power.set(power.getCapacity());
        }

        BlockPos generatorPos = new BlockPos(3, 1, 1);
        BlockPos granulatorPos = new BlockPos(3, 1, 2);
        helper.setBlock(generatorPos, ModBlocks.ELECTRIC_GENERATOR.get());
        helper.setBlock(granulatorPos, ModBlocks.ELECTRIC_GRANULATOR.get());
        ElectricGeneratorBlockEntity generator = helper.getBlockEntity(generatorPos, ElectricGeneratorBlockEntity.class);
        generator.getControls().setRedstone(RedstoneMode.HIGH);
        if (generator.getEnergyHandler() instanceof MachineEnergyStorage power) {
            power.set(10_000);
        }
        ElectricMachineBlockEntity granulator = helper.getBlockEntity(granulatorPos, ElectricMachineBlockEntity.class);

        BlockPos waterPos = new BlockPos(1, 1, 3);
        BlockPos tankPos = new BlockPos(1, 0, 3);
        helper.setBlock(tankPos, ModBlocks.FLUID_TANK.get());
        helper.setBlock(waterPos, ModBlocks.ATMOSPHERIC_WATER_GENERATOR.get());
        AtmosphericWaterGeneratorBlockEntity water = helper.getBlockEntity(waterPos, AtmosphericWaterGeneratorBlockEntity.class);
        water.getControls().setRedstone(RedstoneMode.HIGH);
        water.getTank().fill(FluidResource.of(Fluids.WATER), 1000);
        FluidTankBlockEntity tank = helper.getBlockEntity(tankPos, FluidTankBlockEntity.class);

        helper.runAfterDelay(40, () -> {
            helper.assertTrue(smelter.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT).isEmpty(), "The switched-off smelter kept its ingots");
            helper.assertContainerContains(chestPos, Items.IRON_INGOT);
            helper.assertTrue(smelter.getItem(ElectricMachineBlockEntity.SLOT_INPUT).is(Items.RAW_IRON),
                    "The switched-off smelter shouldn't smelt its raw iron");
            int got = granulator.getEnergyHandler().getAmountAsInt();
            helper.assertTrue(got > 0, "The switched-off generator should still push its stored FE (granulator has " + got + ")");
            helper.assertTrue(tank.getTank().getAmount() > 0, "The switched-off water generator should still push its water");
            helper.assertTrue(water.getTank().getAmount() < 1000, "The water generator shouldn't still hold all its water");
            helper.succeed();
        });
    }

    /**
     * The black hole's matter masses (owner, 2026-11-14): plain materials 1, metals and gems by rarity in powers of 2,
     * blocks 9 x, single items overriding their tags (copper ore drops several, nether gold ore drops nuggets).
     */
    private static void matterMassValues(GameTestHelper helper) {
        var expected = new LinkedHashMap<Item, Integer>();
        expected.put(Items.COBBLESTONE, 1);
        expected.put(Items.DIRT, 1);
        expected.put(Items.OAK_LOG, 1);
        expected.put(Items.COPPER_INGOT, 8);
        expected.put(Items.IRON_INGOT, 16);
        expected.put(Items.RAW_IRON, 16);
        expected.put(Items.IRON_ORE, 16);
        expected.put(Items.IRON_NUGGET, 1);
        expected.put(Items.IRON_BLOCK, 144);
        expected.put(Items.RAW_IRON_BLOCK, 144);
        expected.put(Items.GOLD_INGOT, 32);
        expected.put(Items.GOLD_NUGGET, 2);
        expected.put(Items.NETHER_GOLD_ORE, 8);
        expected.put(Items.COPPER_ORE, 32);
        expected.put(Items.LAPIS_LAZULI, 32);
        expected.put(Items.LAPIS_ORE, 256);
        expected.put(Items.DIAMOND, 128);
        expected.put(Items.DIAMOND_BLOCK, 1152);
        expected.put(Items.NETHERITE_INGOT, 1024);
        expected.put(Items.REDSTONE, 4);
        expected.put(Items.COAL, 8);
        expected.put(Items.NETHER_STAR, 2048);
        expected.put(Items.DRAGON_EGG, 4096);
        expected.put(Items.MUSIC_DISC_CAT, 64);
        expected.put(Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE, 64);
        expected.put(ModItems.TINY_COAL.get(), 1);
        expected.put(ModItems.GRANULATED_IRON.get(), 16);
        expected.put(ModItems.WASHED_GOLD.get(), 32);
        expected.put(ModItems.SINGULARITY_SHARD.get(), 1024);
        expected.forEach((item, mass) -> {
            int got = ModDataMaps.massOf(new ItemStack(item));
            helper.assertTrue(got == mass, item + " should weigh " + mass + ", weighs " + got);
        });
        helper.succeed();
    }

    // ---- Tools ----

    /** A survival player holding a tool, standing just south of the test area's middle, looking north. */
    private static ServerPlayer toolPlayer(GameTestHelper helper, ItemStack tool) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        player.setYRot(180);
        player.setXRot(0);
        return player;
    }

    private static ItemStack charged(Item tool) {
        ItemStack stack = new ItemStack(tool);
        stack.set(ModDataComponents.STORED_ENERGY.get(), ((PoweredTool) tool).tier().capacity());
        return stack;
    }

    private static int itemsAround(GameTestHelper helper, BlockPos pos, Item item) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                        new AABB(helper.absolutePos(pos)).inflate(3))
                .stream().filter(e -> e.getItem().is(item)).mapToInt(e -> e.getItem().getCount()).sum();
    }

    /** Iron ore broken with the Ore Hammer drops 2 granulated iron (not raw iron). */
    private static void oreHammerDropsGranulated(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, Blocks.IRON_ORE);
        ServerPlayer player = toolPlayer(helper, new ItemStack(ModItems.ORE_HAMMER.get()));
        player.gameMode.destroyBlock(helper.absolutePos(pos));
        helper.assertBlockPresent(Blocks.AIR, pos);
        helper.assertTrue(itemsAround(helper, pos, ModItems.GRANULATED_IRON.get()) == 2, "The hammer should drop 2 granulated iron");
        helper.assertTrue(itemsAround(helper, pos, Items.RAW_IRON) == 0, "The hammer shouldn't drop raw iron");
        helper.succeed();
    }

    /** A charged Fusion Drill breaks a 3x3 of stone (the face isn't in view: the plane facing the player), using FE for each block. */
    private static void fusionDrillMines3x3(GameTestHelper helper) {
        int z = 4;
        for (int x = 3; x <= 5; x++) {
            for (int y = 1; y <= 3; y++) {
                helper.setBlock(new BlockPos(x, y, z), Blocks.STONE);
            }
        }
        ItemStack drill = charged(ModItems.FUSION_DRILL.get());
        int before = PoweredTool.energy(drill);
        ServerPlayer player = toolPlayer(helper, drill);
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(4, 2, z)));
        for (int x = 3; x <= 5; x++) {
            for (int y = 1; y <= 3; y++) {
                helper.assertBlockPresent(Blocks.AIR, new BlockPos(x, y, z));
            }
        }
        int used = before - PoweredTool.energy(player.getMainHandItem());
        int expected = 9 * ToolTier.FUSION.energyPerBlock();
        helper.assertTrue(used == expected, "9 blocks should cost " + expected + " FE, used " + used);
        helper.succeed();
    }

    /**
     * The 3x3 follows the face that was mined (owner, 2026-12-03): the top of a block seen at a shallow angle gives a
     * flat 3x3 (the old look rule made it upright), the side of a block seen steeply from above an upright one (the old
     * rule made it flat). The blocks the other plane would take stay.
     */
    private static void drillFollowsTheMinedFace(GameTestHelper helper) {
        // Top face, looking 30 degrees down from the south: flat 3x3 round (4, 2, 4)
        for (int x = 3; x <= 5; x++) {
            for (int z = 3; z <= 5; z++) {
                helper.setBlock(new BlockPos(x, 2, z), Blocks.STONE);
            }
        }
        helper.setBlock(new BlockPos(3, 1, 4), Blocks.STONE);
        helper.setBlock(new BlockPos(5, 1, 4), Blocks.STONE);
        ServerPlayer player = toolPlayer(helper, charged(ModItems.FUSION_DRILL.get()));
        double rise = 1.62;
        lookFrom(helper, player, new Vec3(4.5, 2 + 1 + rise, 4.5 + rise / Math.tan(Math.toRadians(30))), 30);
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(4, 2, 4)));
        for (int x = 3; x <= 5; x++) {
            for (int z = 3; z <= 5; z++) {
                helper.assertBlockPresent(Blocks.AIR, new BlockPos(x, 2, z));
            }
        }
        helper.assertBlockPresent(Blocks.STONE, new BlockPos(3, 1, 4));
        helper.assertBlockPresent(Blocks.STONE, new BlockPos(5, 1, 4));

        // South face, looking 60 degrees down from just outside it: upright 3x3 round (4, 6, 4)
        for (int x = 3; x <= 5; x++) {
            for (int y = 6 - 1; y <= 6 + 1; y++) {
                helper.setBlock(new BlockPos(x, y, 4), Blocks.STONE);
            }
        }
        helper.setBlock(new BlockPos(3, 6, 3), Blocks.STONE);
        helper.setBlock(new BlockPos(5, 6, 3), Blocks.STONE);
        lookFrom(helper, player, new Vec3(4.5, 6 + 0.9, 5.05), 60);
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(4, 6, 4)));
        for (int x = 3; x <= 5; x++) {
            for (int y = 6 - 1; y <= 6 + 1; y++) {
                helper.assertBlockPresent(Blocks.AIR, new BlockPos(x, y, 4));
            }
        }
        helper.assertBlockPresent(Blocks.STONE, new BlockPos(3, 6, 3));
        helper.assertBlockPresent(Blocks.STONE, new BlockPos(5, 6, 3));
        helper.succeed();
    }

    /** Puts the player's eyes at a test-relative point, facing north (-z), tilted xRot degrees down. */
    private static void lookFrom(GameTestHelper helper, ServerPlayer player, Vec3 eye, float xRot) {
        Vec3 at = helper.absoluteVec(eye);
        player.snapTo(at.x, at.y - player.getEyeHeight(), at.z, 180, xRot);
    }

    /** With no FE a drill mines like a bare hand and gets no drops (stone gives no cobblestone). */
    private static void drillWithoutPowerIsAHand(GameTestHelper helper) {
        ItemStack empty = new ItemStack(ModItems.ELECTRIC_DRILL.get());
        ItemStack charged = charged(ModItems.ELECTRIC_DRILL.get());
        var stone = Blocks.STONE.defaultBlockState();
        helper.assertTrue(empty.getDestroySpeed(stone) == 1.0F && !empty.isCorrectToolForDrops(stone),
                "An empty drill should be like a bare hand");
        helper.assertTrue(charged.getDestroySpeed(stone) > 1.0F && charged.isCorrectToolForDrops(stone), "A charged drill should mine stone");
        helper.succeed();
    }

    /** The Coal Drill's bit wears down to its last use without breaking; crafting it with a new Drill Bit restores it. */
    private static void coalDrillBitWearsAndSwaps(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, Blocks.STONE);
        ItemStack drill = new ItemStack(ModItems.COAL_DRILL.get());
        drill.setDamageValue(drill.getMaxDamage() - 2); // one use left
        ServerPlayer player = toolPlayer(helper, drill);
        player.gameMode.destroyBlock(helper.absolutePos(pos));
        ItemStack worn = player.getMainHandItem();
        helper.assertTrue(worn.is(ModItems.COAL_DRILL.get()), "The drill broke instead of keeping a worn bit");
        helper.assertTrue(((PoweredTool) worn.getItem()).bitWorn(worn), "The bit should be worn out now");
        var input = CraftingInput.of(2, 1, List.of(worn, new ItemStack(ModItems.DRILL_BIT.get())));
        helper.assertTrue(DrillBitRecipe.INSTANCE.matches(input, helper.getLevel()), "Drill + bit should be a recipe");
        ItemStack fixed = DrillBitRecipe.INSTANCE.assemble(input);
        helper.assertTrue(fixed.is(ModItems.COAL_DRILL.get()) && fixed.getDamageValue() == 0, "The new bit should be fresh: " + fixed);
        helper.succeed();
    }

    /** One swing of a Fusion Chainsaw takes a whole tree (logs with leaves), but only one log of a leafless log pillar. */
    private static void fusionChainsawFellsTreesOnly(GameTestHelper helper) {
        BlockPos tree = new BlockPos(2, 1, 2);
        BlockPos pillar = new BlockPos(6, 1, 6);
        for (int y = 0; y < 5; y++) {
            helper.setBlock(tree.above(y), Blocks.OAK_LOG);
            helper.setBlock(pillar.above(y), Blocks.OAK_LOG);
        }
        helper.setBlock(tree.above(5), Blocks.OAK_LEAVES);
        helper.setBlock(tree.above(4).east(), Blocks.OAK_LEAVES);
        ServerPlayer player = toolPlayer(helper, charged(ModItems.FUSION_CHAINSAW.get()));
        player.gameMode.destroyBlock(helper.absolutePos(tree));
        player.gameMode.destroyBlock(helper.absolutePos(pillar));
        for (int y = 0; y < 5; y++) {
            helper.assertBlockPresent(Blocks.AIR, tree.above(y));
        }
        helper.assertBlockPresent(Blocks.AIR, pillar);
        helper.assertBlockPresent(Blocks.OAK_LOG, pillar.above());
        helper.assertTrue(itemsAround(helper, tree.above(2), Items.OAK_LOG) == 5, "The tree's 5 logs should drop");
        helper.succeed();
    }

    /** Right-clicking a tree with the Singularity Chainsaw clears logs and leaves, plants a sapling and drops sticks. */
    private static void singularityChainsawClearsAndReplants(GameTestHelper helper) {
        BlockPos base = new BlockPos(4, 1, 4);
        helper.setBlock(base.below(), Blocks.DIRT);
        for (int y = 0; y < 4; y++) {
            helper.setBlock(base.above(y), Blocks.OAK_LOG);
        }
        for (BlockPos p : BlockPos.betweenClosed(base.above(3).offset(-1, 0, -1), base.above(4).offset(1, 0, 1))) {
            if (helper.getBlockState(p.immutable()).isAir()) {
                helper.setBlock(p.immutable(), Blocks.OAK_LEAVES);
            }
        }
        ServerPlayer player = toolPlayer(helper, charged(ModItems.SINGULARITY_CHAINSAW.get()));
        BlockPos clicked = helper.absolutePos(base.above());
        player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(clicked), Direction.NORTH, clicked, false));
        helper.assertBlockPresent(Blocks.OAK_SAPLING, base);
        for (BlockPos p : BlockPos.betweenClosed(base.above().offset(-1, 0, -1), base.above(4).offset(1, 0, 1))) {
            helper.assertBlockPresent(Blocks.AIR, p.immutable());
        }
        helper.assertTrue(itemsAround(helper, base, Items.STICK) > 0, "Clearing the leaves should give some sticks");
        helper.assertTrue(itemsAround(helper, base.above(2), Items.OAK_LOG) == 4, "The 4 logs should drop");
        helper.succeed();
    }

    /** Right-clicking an ore with the Singularity Drill takes the whole connected vein. */
    private static void singularityDrillVeinMines(GameTestHelper helper) {
        List<BlockPos> vein = List.of(new BlockPos(1, 1, 1), new BlockPos(2, 1, 1), new BlockPos(2, 2, 2), new BlockPos(3, 1, 2), new BlockPos(3, 2, 3));
        vein.forEach(p -> helper.setBlock(p, Blocks.IRON_ORE));
        helper.setBlock(new BlockPos(0, 1, 4), Blocks.IRON_ORE); // not touching: stays
        ServerPlayer player = toolPlayer(helper, charged(ModItems.SINGULARITY_DRILL.get()));
        BlockPos clicked = helper.absolutePos(vein.get(0));
        player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(clicked), Direction.UP, clicked, false));
        vein.forEach(p -> helper.assertBlockPresent(Blocks.AIR, p));
        helper.assertBlockPresent(Blocks.IRON_ORE, new BlockPos(0, 1, 4));
        // the drops land on the player's head (raw iron, with Fortune III often more than one each)
        int atPlayer = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(player.blockPosition()).inflate(1.5))
                .stream().filter(e -> e.getItem().is(Items.RAW_IRON)).mapToInt(e -> e.getItem().getCount()).sum();
        helper.assertTrue(atPlayer >= vein.size(), "The vein's raw iron should land on the player, found " + atPlayer);
        helper.succeed();
    }

    /** Switched to 1x1, a Fusion Drill breaks only the block it hits. */
    private static void drillSingleModeMinesOne(GameTestHelper helper) {
        int z = 4;
        for (int x = 3; x <= 5; x++) {
            for (int y = 1; y <= 3; y++) {
                helper.setBlock(new BlockPos(x, y, z), Blocks.STONE);
            }
        }
        ItemStack drill = charged(ModItems.FUSION_DRILL.get());
        ServerPlayer player = toolPlayer(helper, drill);
        DrillItem.switchMode(helper.getLevel(), player, player.getMainHandItem());
        helper.assertFalse(((DrillItem) drill.getItem()).minesArea(player.getMainHandItem()), "It should be in 1x1 mode now");
        player.gameMode.destroyBlock(helper.absolutePos(new BlockPos(4, 2, z)));
        helper.assertBlockPresent(Blocks.AIR, new BlockPos(4, 2, z));
        helper.assertBlockPresent(Blocks.STONE, new BlockPos(3, 2, z));
        helper.assertBlockPresent(Blocks.STONE, new BlockPos(4, 3, z));
        helper.succeed();
    }

    /** The paxel strips a log, makes a path on grass, and tills grass when sneaking. */
    private static void paxelStripsPathsAndTills(GameTestHelper helper) {
        BlockPos log = new BlockPos(1, 1, 1);
        BlockPos path = new BlockPos(2, 1, 3);
        BlockPos field = new BlockPos(3, 1, 3);
        helper.setBlock(log, Blocks.OAK_LOG);
        helper.setBlock(path, Blocks.GRASS_BLOCK);
        helper.setBlock(field, Blocks.GRASS_BLOCK);
        ServerPlayer player = toolPlayer(helper, new ItemStack(ModItems.REACTOR_PLATING_TOOLS.paxel().get()));
        for (BlockPos pos : List.of(log, path, field)) {
            player.setShiftKeyDown(pos == field);
            BlockPos abs = helper.absolutePos(pos);
            player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(abs).add(0, 0.5, 0), Direction.UP, abs, false));
        }
        helper.assertBlockPresent(Blocks.STRIPPED_OAK_LOG, log);
        helper.assertBlockPresent(Blocks.DIRT_PATH, path);
        helper.assertBlockPresent(Blocks.FARMLAND, field);
        helper.succeed();
    }

    /** An Energy Battery fills a drill in its charge slot; upgrading the drill keeps the FE it held. */
    private static void batteryChargesDrillAndUpgradeKeepsFe(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ENERGY_BATTERY.get());
        EnergyBatteryBlockEntity battery = helper.getBlockEntity(pos, EnergyBatteryBlockEntity.class);
        battery.setEnergy(100_000);
        battery.getChargeSlot().setItem(0, new ItemStack(ModItems.ELECTRIC_DRILL.get()));
        helper.runAfterDelay(10, () -> {
            ItemStack drill = battery.getChargeSlot().getItem(0);
            int stored = PoweredTool.energy(drill);
            helper.assertTrue(stored > 0, "The battery should have charged the drill");
            var recipes = helper.getLevel().getServer().getRecipeManager();
            var holder = recipes.byKey(ResourceKey.create(Registries.RECIPE, ComminutionCraft.id("plasma_drill")));
            helper.assertTrue(holder.isPresent(), "The Plasma Drill upgrade recipe didn't load");
            ItemStack plasma = new ItemStack(ModItems.PLASMA_CIRCUIT.get());
            ItemStack gold = new ItemStack(Items.GOLD_INGOT);
            var input = CraftingInput.of(3, 3, List.of(
                    ItemStack.EMPTY, plasma, ItemStack.EMPTY, gold, drill, gold, ItemStack.EMPTY, new ItemStack(Items.DIAMOND), ItemStack.EMPTY));
            var recipe = (CraftingRecipe) holder.get().value();
            helper.assertTrue(recipe.matches(input, helper.getLevel()), "The upgrade recipe should match");
            ItemStack upgraded = recipe.assemble(input);
            helper.assertTrue(upgraded.is(ModItems.PLASMA_DRILL.get()) && PoweredTool.energy(upgraded) == stored,
                    "The Plasma Drill should keep the " + stored + " FE, has " + PoweredTool.energy(upgraded));
            helper.succeed();
        });
    }

    private static void guideBookRecipe(GameTestHelper helper) {
        var recipes = helper.getLevel().getServer().getRecipeManager();
        var key = ResourceKey.create(Registries.RECIPE,
                ComminutionCraft.id("guide_book"));
        var holder = recipes.byKey(key);
        helper.assertTrue(holder.isPresent(), "The guide book recipe didn't load (is Patchouli missing?)");
        var input = CraftingInput.of(2, 1,
                List.of(new ItemStack(Items.BOOK), new ItemStack(ModItems.WRENCH.get())));
        ItemStack result = ((CraftingRecipe) holder.get().value()).assemble(input);
        var bookId = BuiltInRegistries.ITEM.getKey(result.getItem());
        helper.assertTrue(bookId.toString().equals("patchouli:guide_book"), "Expected Patchouli's guide book, got " + result);
        helper.assertTrue(result.getComponentsPatch().toString().contains("comminutioncraft:guide"),
                "The book should be the Comminution Craft guide: " + result.getComponentsPatch());
        var remainder = ModItems.WRENCH.get().getCraftingRemainder(new ItemStack(ModItems.WRENCH.get()));
        helper.assertTrue(remainder != null && remainder.item().value() == ModItems.WRENCH.get(), "The Wrench should come back after crafting");
        helper.succeed();
    }

    /** A powered Electric Granulator turns 2 Washed Iron into 2 granulated iron (1 each). */
    private static void electricGranulatorTakesWashedOre(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ELECTRIC_GRANULATOR.get());
        ElectricMachineBlockEntity machine = helper.getBlockEntity(pos, ElectricMachineBlockEntity.class);
        ((MachineEnergyStorage) machine.getEnergyHandler()).set(ElectricMachineBlockEntity.ENERGY_CAPACITY.get());
        machine.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(ModItems.WASHED_IRON.get(), 2));
        helper.succeedWhen(() -> {
            ItemStack output = machine.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(output.is(ModItems.GRANULATED_IRON.get()) && output.getCount() == 2,
                    "Expected 2 granulated iron, got " + output);
        });
    }

    /** The Coal Granulator won't take Washed ore (not even from a hopper), and won't run it if it's put in anyway. */
    private static void coalGranulatorRefusesWashedOre(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.COAL_GRANULATOR.get());
        FuelMachineBlockEntity granulator = helper.getBlockEntity(pos, FuelMachineBlockEntity.class);
        ItemStack washed = new ItemStack(ModItems.WASHED_IRON.get());
        helper.assertTrue(!granulator.canPlaceItem(FuelMachineBlockEntity.SLOT_INPUT, washed), "The Coal Granulator accepted Washed Iron");
        granulator.setItem(FuelMachineBlockEntity.SLOT_INPUT, washed);
        granulator.setItem(FuelMachineBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL));
        helper.runAfterDelay(200, () -> {
            helper.assertTrue(granulator.getItem(FuelMachineBlockEntity.SLOT_OUTPUT).isEmpty(), "The Coal Granulator granulated Washed Iron");
            helper.succeed();
        });
    }

    /**
     * Ore Washer -> Electric Granulator -> Electric Smelter side by side, each with its east face set to Output and no
     * hoppers: raw iron ends up as iron ingots in the smelter (3 of them, one per Washed Iron).
     */
    private static void machinesPushIntoTheNext(GameTestHelper helper) {
        BlockPos washerPos = new BlockPos(1, 1, 2);
        BlockPos granulatorPos = new BlockPos(2, 1, 2);
        BlockPos smelterPos = new BlockPos(3, 1, 2);
        helper.setBlock(washerPos, ModBlocks.ORE_WASHER.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        helper.setBlock(granulatorPos, ModBlocks.ELECTRIC_GRANULATOR.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        helper.setBlock(smelterPos, ModBlocks.ELECTRIC_SMELTER.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        OreWasherBlockEntity washer = helper.getBlockEntity(washerPos, OreWasherBlockEntity.class);
        ElectricMachineBlockEntity granulator = helper.getBlockEntity(granulatorPos, ElectricMachineBlockEntity.class);
        ElectricMachineBlockEntity smelter = helper.getBlockEntity(smelterPos, ElectricMachineBlockEntity.class);
        // Facing north, the left side is east: the face towards the next machine.
        washer.getControls().setSide(RelativeSide.LEFT, SideMode.OUTPUT);
        granulator.getControls().setSide(RelativeSide.LEFT, SideMode.OUTPUT);
        ((MachineEnergyStorage) washer.getEnergyHandler()).set(ElectricMachineBlockEntity.TIER3_ENERGY_CAPACITY.get());
        ((MachineEnergyStorage) granulator.getEnergyHandler()).set(ElectricMachineBlockEntity.ENERGY_CAPACITY.get());
        ((MachineEnergyStorage) smelter.getEnergyHandler()).set(ElectricMachineBlockEntity.ENERGY_CAPACITY.get());
        washer.getWater().fill(FluidResource.of(Fluids.WATER), 1_000);
        washer.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON));

        helper.succeedWhen(() -> {
            ItemStack ingots = smelter.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(ingots.is(Items.IRON_INGOT) && ingots.getCount() == 3,
                    "Expected 3 iron ingots at the end of the line, got " + ingots);
        });
    }

    /**
     * The Isotope Separator spins 20 mB of water into each mB of deuterium (1 mB/t); the Tritium Breeder turns
     * deuterium into tritium 1:1.
     */
    private static void separatorAndBreederMakeFusionFuel(GameTestHelper helper) {
        BlockPos separatorPos = new BlockPos(1, 1, 2);
        BlockPos breederPos = new BlockPos(3, 1, 2);
        helper.setBlock(separatorPos, ModBlocks.ISOTOPE_SEPARATOR.get());
        helper.setBlock(breederPos, ModBlocks.TRITIUM_BREEDER.get());
        IsotopeSeparatorBlockEntity separator = helper.getBlockEntity(separatorPos, IsotopeSeparatorBlockEntity.class);
        TritiumBreederBlockEntity breeder = helper.getBlockEntity(breederPos, TritiumBreederBlockEntity.class);
        separator.setEnergy(IsotopeSeparatorBlockEntity.ENERGY_CAPACITY.get());
        breeder.setEnergy(TritiumBreederBlockEntity.ENERGY_CAPACITY.get());
        separator.getTanks().get(IsotopeSeparatorBlockEntity.TANK_WATER).fill(FluidResource.of(Fluids.WATER), 1_000);
        breeder.getTanks().get(TritiumBreederBlockEntity.TANK_DEUTERIUM).fill(FluidResource.of(ModFluids.DEUTERIUM.get()), 50);
        helper.runAfterDelay(30, () -> {
            int deuterium = separator.getTanks().get(IsotopeSeparatorBlockEntity.TANK_DEUTERIUM).getAmount();
            int waterUsed = 1_000 - separator.getTanks().get(IsotopeSeparatorBlockEntity.TANK_WATER).getAmount();
            helper.assertTrue(deuterium > 0 && waterUsed == deuterium * IsotopeSeparatorBlockEntity.WATER_PER_MB.get(),
                    "Expected 20 mB water per mB deuterium, used " + waterUsed + " for " + deuterium);
            int tritium = breeder.getTanks().get(TritiumBreederBlockEntity.TANK_TRITIUM).getAmount();
            int deuteriumLeft = breeder.getTanks().get(TritiumBreederBlockEntity.TANK_DEUTERIUM).getAmount();
            helper.assertTrue(tritium > 0 && tritium + deuteriumLeft == 50,
                    "Expected deuterium -> tritium 1:1, got " + tritium + " tritium with " + deuteriumLeft + " deuterium left");
            helper.succeed();
        });
    }

    /** 100 mB deuterium + 100 mB tritium + an iron nugget -> a Fusion Fuel Pellet. */
    private static void pelletPressMakesAPellet(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.PELLET_PRESS.get());
        PelletPressBlockEntity press = helper.getBlockEntity(pos, PelletPressBlockEntity.class);
        ((MachineEnergyStorage) press.getEnergyHandler()).set(ElectricMachineBlockEntity.TIER3_ENERGY_CAPACITY.get());
        press.getDeuterium().fill(FluidResource.of(ModFluids.DEUTERIUM.get()), 150);
        press.getTritium().fill(FluidResource.of(ModFluids.TRITIUM.get()), 150);
        press.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.IRON_NUGGET, 2));
        helper.succeedWhen(() -> {
            ItemStack output = press.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(output.is(ModItems.FUSION_FUEL_PELLET.get()) && output.getCount() == 1,
                    "Expected one pellet (only enough fuel for one), got " + output);
            helper.assertTrue(press.getDeuterium().getAmount() == 50 && press.getTritium().getAmount() == 50,
                    "Expected 50 mB of each left, have " + press.getDeuterium().getAmount() + " / " + press.getTritium().getAmount());
        });
    }

    /** The Assembler forges an iron block into 2 Reactor Plating and a Plasma Circuit into a Fusion Circuit. */
    private static void assemblerForgesReactorParts(GameTestHelper helper) {
        BlockPos platingPos = new BlockPos(1, 1, 2);
        BlockPos circuitPos = new BlockPos(3, 1, 2);
        PlasmaMachineBlockEntity plating = placeAssembler(helper, platingPos, new ItemStack(Items.IRON_BLOCK));
        PlasmaMachineBlockEntity circuit = placeAssembler(helper, circuitPos, new ItemStack(ModItems.PLASMA_CIRCUIT.get()));
        helper.succeedWhen(() -> {
            ItemStack forged = plating.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(forged.is(ModItems.REACTOR_PLATING.get()), "No Reactor Plating yet");
            helper.assertTrue(forged.getCount() == 2, "One iron block should forge 2 Reactor Plating, got " + forged.getCount());
            helper.assertTrue(circuit.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT).is(ModItems.FUSION_CIRCUIT.get()), "No Fusion Circuit yet");
        });
    }

    /** A complete 3x3x3 forms at once; taking a corner casing away unforms it at the next check. */
    private static void reactorFormsAndUnforms(GameTestHelper helper) {
        FusionReactorBlockEntity reactor = buildReactor(helper);
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(reactor.isFormed(), "The complete reactor didn't form");
            helper.setBlock(new BlockPos(1, 0, 1), Blocks.AIR);
            helper.runAfterDelay(FusionReactorBlockEntity.FORM_CHECK_INTERVAL + 2, () -> {
                helper.assertTrue(!reactor.isFormed(), "The reactor stayed formed with a corner missing");
                helper.succeed();
            });
        });
    }

    /**
     * Given plasma and two pellets, the reactor heats up, burns a pellet for FE (pushed out of the Output port
     * into a battery) and gets tritium back when the pellet is spent.
     */
    private static void reactorBurnsPelletsForFe(GameTestHelper helper) {
        FusionReactorBlockEntity reactor = buildReactor(helper);
        reactor.getPlasma().fill(FluidResource.of(ModFluids.PLASMA.get()), 1_500);
        reactor.setItem(FusionReactorBlockEntity.SLOT_PELLETS, new ItemStack(ModItems.FUSION_FUEL_PELLET.get(), 2));
        BlockPos batteryPos = new BlockPos(4, 1, 2);
        helper.setBlock(batteryPos, ModBlocks.ENERGY_BATTERY.get());
        EnergyBatteryBlockEntity battery = helper.getBlockEntity(batteryPos, EnergyBatteryBlockEntity.class);
        helper.succeedWhen(() -> {
            helper.assertTrue(battery.getEnergy() > 0, "No FE has reached the battery yet (core heat " + reactor.getHeat() + "%)");
            helper.assertTrue(reactor.getTritium().getAmount() >= FusionReactorBlockEntity.TRITIUM_PER_PELLET.get(),
                    "No tritium back yet (" + reactor.getTritium().getAmount() + " mB)");
        });
    }

    /**
     * 5 Washed Iron + 250 mB oxygen -> 5 Purified Iron, using 50 mB oxygen each. Any by-product is Purified Gold, or
     * Purified Nickel when a mod adds nickel (AllTheOres in the 26.1 dev runs).
     */
    private static void orePurifierPurifiesWithOxygen(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ORE_PURIFIER.get());
        OrePurifierBlockEntity purifier = helper.getBlockEntity(pos, OrePurifierBlockEntity.class);
        ((MachineEnergyStorage) purifier.getEnergyHandler()).set(ElectricMachineBlockEntity.TIER3_ENERGY_CAPACITY.get());
        purifier.getOxygen().fill(FluidResource.of(ModFluids.OXYGEN.get()), 300);
        purifier.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(ModItems.WASHED_IRON.get(), 5));
        helper.succeedWhen(() -> {
            ItemStack output = purifier.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(output.is(ModItems.PURIFIED_IRON.get()) && output.getCount() == 5, "Expected 5 Purified Iron, got " + output);
            helper.assertTrue(purifier.getOxygen().getAmount() == 50, "Expected 50 mB oxygen left, has " + purifier.getOxygen().getAmount());
            ItemStack byproduct = purifier.getItem(OrePurifierBlockEntity.SLOT_BYPRODUCT);
            ProcessedMetal nickel = ProcessedMetal.byName("nickel"); // Purified Nickel when a mod adds nickel
            helper.assertTrue(byproduct.isEmpty() || byproduct.is(ModItems.PURIFIED_GOLD.get())
                    || nickel.isAvailable() && byproduct.is(nickel.purified().get()), "Unexpected by-product " + byproduct);
        });
    }

    /** An Electric Granulator turns Purified ore into granulated ore, 1 for 1. */
    private static void granulatorTakesPurifiedOre(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ELECTRIC_GRANULATOR.get());
        ElectricMachineBlockEntity machine = helper.getBlockEntity(pos, ElectricMachineBlockEntity.class);
        ((MachineEnergyStorage) machine.getEnergyHandler()).set(ElectricMachineBlockEntity.ENERGY_CAPACITY.get());
        machine.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(ModItems.PURIFIED_COPPER.get(), 2));
        helper.succeedWhen(() -> {
            ItemStack output = machine.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(output.is(ModItems.GRANULATED_COPPER.get()) && output.getCount() == 2, "Expected 2 granulated copper, got " + output);
        });
    }

    /** A Creative Energy Battery charges batteries on two different sides at once, and never runs down. */
    private static void creativeBatteryPowersEverySide(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.CREATIVE_ENERGY_BATTERY.get());
        helper.setBlock(pos.east(), ModBlocks.ENERGY_BATTERY.get());
        helper.setBlock(pos.west(), ModBlocks.ENERGY_BATTERY.get());
        EnergyBatteryBlockEntity east = helper.getBlockEntity(pos.east(), EnergyBatteryBlockEntity.class);
        EnergyBatteryBlockEntity west = helper.getBlockEntity(pos.west(), EnergyBatteryBlockEntity.class);
        helper.succeedWhen(() -> helper.assertTrue(east.getEnergy() >= 10_000 && west.getEnergy() >= 10_000,
                "Both batteries should be charging: " + east.getEnergy() + " / " + west.getEnergy() + " FE"));
    }

    /**
     * Right-clicking a Creative Energy Battery opens its side config (owner, 2026-12-22). A face switches between Output
     * and None only; a None face connects to nothing and powers nothing, the others carry on. The item keeps the settings.
     */
    private static void creativeBatterySideConfig(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.CREATIVE_ENERGY_BATTERY.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        CreativeEnergyBatteryBlockEntity creative = helper.getBlockEntity(pos, CreativeEnergyBatteryBlockEntity.class);
        RegistryFriendlyByteBuf sent = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        // a mock server player's connection can't take the open-screen packet, so this one keeps the menu and its data
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "side-config-test")) {
            @Override
            public OptionalInt openMenu(@Nullable MenuProvider provider, @Nullable Consumer<RegistryFriendlyByteBuf> extraData) {
                containerMenu = provider.createMenu(1, getInventory(), this);
                extraData.accept(sent);
                return OptionalInt.of(1);
            }
        };
        BlockPos absolute = helper.absolutePos(pos);
        player.gameMode.useItemOn(player, helper.getLevel(), ItemStack.EMPTY, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absolute).add(0, 0.5, 0), Direction.UP, absolute, false));
        if (!(player.containerMenu instanceof SideConfigMenu menu)) {
            throw helper.assertionException("Right-click should open the side config, opened " + player.containerMenu);
        }
        SideConfigMenu client = SideConfigMenu.client(1, player.getInventory(), sent);
        helper.assertTrue("creative_energy_battery".equals(client.blockName()) && !client.hasInput(),
                "The client's menu should name the battery and offer no Input");

        // Facing north, the left side (as you look at the front) is east.
        int left = MachineControls.BUTTON_FIRST_SIDE + RelativeSide.LEFT.ordinal();
        helper.assertTrue(menu.getSideMode(RelativeSide.LEFT) == SideMode.OUTPUT, "Every face should start on Output");
        menu.clickMenuButton(player, left);
        helper.assertTrue(menu.getSideMode(RelativeSide.LEFT) == SideMode.NONE, "Output should switch to None, got " + menu.getSideMode(RelativeSide.LEFT));
        menu.clickMenuButton(player, left);
        helper.assertTrue(menu.getSideMode(RelativeSide.LEFT) == SideMode.OUTPUT, "None should switch back to Output, got " + menu.getSideMode(RelativeSide.LEFT));
        menu.clickMenuButton(player, left);
        helper.assertTrue(creative.getEnergyHandler(Direction.EAST) == null && creative.getEnergyHandler(Direction.WEST) != null,
                "Only the None face should lose its FE connection");
        MachineSettings kept = creative.collectComponents().get(ModDataComponents.MACHINE_SETTINGS.get());
        helper.assertTrue(kept != null && kept.sides() == creative.getControls().packSides(), "The picked-up item should keep the side settings");

        helper.setBlock(pos.east(), ModBlocks.ENERGY_BATTERY.get());
        helper.setBlock(pos.west(), ModBlocks.ENERGY_BATTERY.get());
        EnergyBatteryBlockEntity east = helper.getBlockEntity(pos.east(), EnergyBatteryBlockEntity.class);
        EnergyBatteryBlockEntity west = helper.getBlockEntity(pos.west(), EnergyBatteryBlockEntity.class);
        helper.runAfterDelay(20, () -> {
            helper.assertTrue(west.getEnergy() > 0, "The Output side should still charge its battery");
            helper.assertTrue(east.getEnergy() == 0, "The None side should give nothing, gave " + east.getEnergy() + " FE");
            helper.succeed();
        });
    }

    /**
     * The GUI's menu button picks the fluid; the Creative Fluid Tank then fills a Fluid Tank next to it and is still
     * full afterwards. Button 0 empties it again.
     */
    private static void creativeTankFillsAndStaysFull(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.CREATIVE_FLUID_TANK.get());
        helper.setBlock(pos.east(), ModBlocks.FLUID_TANK.get());
        CreativeFluidTankBlockEntity creative = helper.getBlockEntity(pos, CreativeFluidTankBlockEntity.class);
        FluidTankBlockEntity tank = helper.getBlockEntity(pos.east(), FluidTankBlockEntity.class);
        CreativeFluidTankMenu menu = new CreativeFluidTankMenu(0, helper.makeMockPlayer(GameType.CREATIVE).getInventory(), creative,
                new SimpleContainerData(CreativeFluidTankBlockEntity.DATA_COUNT));
        int water = CreativeFluidTankBlockEntity.fluids().indexOf(Fluids.WATER) + 1;
        helper.assertTrue(water > 0, "Water isn't in the picker's list");
        helper.assertTrue(menu.clickMenuButton(helper.makeMockPlayer(GameType.CREATIVE), water), "The picker refused water");
        helper.succeedWhen(() -> {
            helper.assertTrue(tank.getTank().getAmount() >= 1_000 && tank.getTank().getFluid().is(NeoForgeMod.WATER_TYPE.value()),
                    "The tank next to it should be filling with water, has " + tank.getTank().getStack());
            helper.assertTrue(creative.getTank().getAmount() == FluidTankBlockEntity.CAPACITY.get(), "The creative tank should stay full");
            menu.clickMenuButton(helper.makeMockPlayer(GameType.CREATIVE), 0);
            helper.assertTrue(creative.getFluid() == null && creative.getTank().getAmount() == 0, "Button 0 should empty it");
        });
    }

    /**
     * Clicking the Creative Chest's slot with diamonds picks diamonds (the player keeps theirs); it then fills a chest
     * next to it. Shift-clicking an inventory stack picks that item; clicking empty-handed clears it.
     */
    private static void creativeChestPicksAndFills(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.CREATIVE_CHEST.get());
        helper.setBlock(pos.east(), Blocks.CHEST);
        CreativeChestBlockEntity creative = helper.getBlockEntity(pos, CreativeChestBlockEntity.class);
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        CreativeChestMenu menu = new CreativeChestMenu(0, player.getInventory(), creative);
        menu.setCarried(new ItemStack(Items.DIAMOND, 3));
        menu.clicked(0, 0, ContainerInput.PICKUP, player);
        helper.assertTrue(creative.getItem().is(Items.DIAMOND), "Clicking the slot with diamonds should pick diamonds");
        helper.assertTrue(menu.getCarried().getCount() == 3, "The player should keep their diamonds");
        helper.succeedWhen(() -> {
            ChestBlockEntity chest = helper.getBlockEntity(pos.east(), ChestBlockEntity.class);
            helper.assertTrue(chest.countItem(Items.DIAMOND) >= 128, "The chest next to it should fill with diamonds, has "
                    + chest.countItem(Items.DIAMOND));
            player.getInventory().setItem(9, new ItemStack(Items.COBBLESTONE));
            menu.quickMoveStack(player, 1); // slot 1 = the first main inventory slot (inventory index 9)
            helper.assertTrue(creative.getItem().is(Items.COBBLESTONE), "Shift-clicking cobblestone should pick it");
            helper.assertTrue(player.getInventory().getItem(9).is(Items.COBBLESTONE), "...without moving it");
            menu.setCarried(ItemStack.EMPTY);
            menu.clicked(0, 0, ContainerInput.PICKUP, player);
            helper.assertTrue(creative.getItem().isEmpty(), "Clicking empty-handed should clear it");
        });
    }

    /** Barrel -> 3 Item Pipes -> chest. The pipe is set to Extract from the barrel. */
    private static BlockPos itemPipeLine(GameTestHelper helper) {
        BlockPos barrel = new BlockPos(0, 1, 2);
        helper.setBlock(barrel, Blocks.BARREL);
        for (int x = 1; x <= 3; x++) {
            helper.setBlock(new BlockPos(x, 1, 2), ModBlocks.ITEM_PIPE.get());
        }
        helper.setBlock(new BlockPos(4, 1, 2), Blocks.CHEST);
        ItemPipeBlock.setMode(helper.getLevel(), helper.absolutePos(new BlockPos(1, 1, 2)), Direction.WEST, ItemPipeBlock.Mode.EXTRACT);
        return barrel;
    }

    /**
     * An Extract side starts at redstone High: nothing moves until the pipe is powered; then the barrel's 16 raw iron
     * travel down the line into the chest.
     */
    /**
     * An Extract side empties a slot before moving on (owner, 2026-11-29): with 20 raw iron in slot 1 and coal in slot
     * 2, pulls of 8 take 8 + 8 iron, then the last 4 iron topped up with 4 coal - the coal is untouched until the iron
     * runs out. (Before, each pull started one slot further on, so coal went with the second pull.)
     */
    private static void itemPipeEmptiesASlotBeforeTheNext(GameTestHelper helper) {
        BlockPos barrel = itemPipeLine(helper);
        BarrelBlockEntity source = helper.getBlockEntity(barrel, BarrelBlockEntity.class);
        source.setItem(0, new ItemStack(Items.RAW_IRON, 20));
        source.setItem(1, new ItemStack(Items.COAL, 64));
        helper.setBlock(new BlockPos(1, 2, 2), Blocks.REDSTONE_BLOCK);
        helper.succeedWhen(() -> helper.assertTrue(source.countItem(Items.RAW_IRON) == 0 && source.countItem(Items.COAL) == 60,
                "The iron should run out just as the first 4 coal go; left " + source.countItem(Items.RAW_IRON) + " iron, "
                        + source.countItem(Items.COAL) + " coal"));
    }

    /**
     * Pulls still go round the slots (owner, 2026-11-22: an Ore Miner kept topping up its first slot): once slot 1 is
     * empty the next pull starts after it, so when slot 1 is refilled the pipe carries on with slot 2 first.
     */
    private static void itemPipeGoesRoundTheSlots(GameTestHelper helper) {
        BlockPos barrel = itemPipeLine(helper);
        BarrelBlockEntity source = helper.getBlockEntity(barrel, BarrelBlockEntity.class);
        source.setItem(0, new ItemStack(Items.RAW_IRON, 8));
        source.setItem(1, new ItemStack(Items.COAL, 64));
        helper.setBlock(new BlockPos(1, 2, 2), Blocks.REDSTONE_BLOCK);
        boolean[] refilled = {false};
        helper.succeedWhen(() -> {
            if (!refilled[0]) {
                helper.assertTrue(source.countItem(Items.RAW_IRON) == 0, "The first pull should take all 8 raw iron");
                source.setItem(0, new ItemStack(Items.RAW_IRON, 8));
                refilled[0] = true;
            }
            helper.assertTrue(source.countItem(Items.COAL) == 56 && source.countItem(Items.RAW_IRON) == 8,
                    "After slot 1 is refilled the next pull should take coal; left " + source.countItem(Items.RAW_IRON)
                            + " iron, " + source.countItem(Items.COAL) + " coal");
        });
    }

    /**
     * One pull always moves the full amount when there's enough (owner, 2026-11-22): 2 raw iron in the first slot and
     * coal in the next, the first pull takes the 2 iron and tops up with 6 coal.
     */
    private static void itemPipeTopsUpFromTheNextSlot(GameTestHelper helper) {
        BlockPos barrel = itemPipeLine(helper);
        BarrelBlockEntity source = helper.getBlockEntity(barrel, BarrelBlockEntity.class);
        source.setItem(0, new ItemStack(Items.RAW_IRON, 2));
        source.setItem(1, new ItemStack(Items.COAL, 64));
        helper.setBlock(new BlockPos(1, 2, 2), Blocks.REDSTONE_BLOCK);
        helper.succeedWhen(() -> helper.assertTrue(source.countItem(Items.RAW_IRON) == 0 && source.countItem(Items.COAL) == 64 - 6,
                "The first pull should take the 2 raw iron and 6 coal; left " + source.countItem(Items.RAW_IRON) + " iron, "
                        + source.countItem(Items.COAL) + " coal"));
    }

    private static void itemPipeExtractsWithRedstone(GameTestHelper helper) {
        BlockPos barrel = itemPipeLine(helper);
        BarrelBlockEntity source = helper.getBlockEntity(barrel, BarrelBlockEntity.class);
        source.setItem(0, new ItemStack(Items.RAW_IRON, 16));
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(source.countItem(Items.RAW_IRON) == 16, "Without a signal nothing should be pulled");
            helper.setBlock(new BlockPos(1, 2, 2), Blocks.REDSTONE_BLOCK);
            helper.succeedWhen(() -> {
                ChestBlockEntity chest = helper.getBlockEntity(new BlockPos(4, 1, 2), ChestBlockEntity.class);
                helper.assertTrue(chest.countItem(Items.RAW_IRON) == 16, "The chest should get all 16 raw iron, has "
                        + chest.countItem(Items.RAW_IRON));
                helper.assertTrue(source.countItem(Items.RAW_IRON) == 0, "The barrel should be empty");
            });
        });
    }

    /**
     * With a circuit, a whitelist of raw iron and round robin (switched on: a circuit starts on closest first), the
     * Extract side leaves the cobblestone and shares the iron between a near chest and a far one, 8 each.
     */
    private static void itemPipeFilterRoundRobin(GameTestHelper helper) {
        BlockPos barrel = itemPipeLine(helper);
        helper.setBlock(new BlockPos(2, 1, 3), Blocks.CHEST); // next to the middle pipe: nearer than the end chest
        BarrelBlockEntity source = helper.getBlockEntity(barrel, BarrelBlockEntity.class);
        source.setItem(0, new ItemStack(Items.COBBLESTONE, 16));
        source.setItem(1, new ItemStack(Items.RAW_IRON, 16));
        ItemPipeBlockEntity pipe = helper.getBlockEntity(new BlockPos(1, 1, 2), ItemPipeBlockEntity.class);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemPipeMenu menu = new ItemPipeMenu(0, player.getInventory(), pipe, Direction.WEST);
        menu.getSlot(ItemPipeMenu.CIRCUIT_SLOT).set(new ItemStack(ModItems.ELECTRONIC_CIRCUIT.get()));
        menu.setGhost(player, ItemPipeMenu.FILTER_START, new ItemStack(Items.RAW_IRON));
        helper.assertTrue(pipe.side(Direction.WEST).hasCircuit() && !pipe.side(Direction.WEST).spreads(),
                "The circuit should start on closest first");
        menu.clickMenuButton(player, ItemPipeMenu.BUTTON_SPREAD);
        helper.setBlock(new BlockPos(1, 2, 2), Blocks.REDSTONE_BLOCK);
        helper.succeedWhen(() -> {
            ChestBlockEntity near = helper.getBlockEntity(new BlockPos(2, 1, 3), ChestBlockEntity.class);
            ChestBlockEntity far = helper.getBlockEntity(new BlockPos(4, 1, 2), ChestBlockEntity.class);
            helper.assertTrue(near.countItem(Items.RAW_IRON) == 8 && far.countItem(Items.RAW_IRON) == 8,
                    "Round robin should give 8 raw iron to each chest, got " + near.countItem(Items.RAW_IRON) + " / " + far.countItem(Items.RAW_IRON));
            helper.assertTrue(source.countItem(Items.COBBLESTONE) == 16, "The whitelist should leave the cobblestone");
        });
    }

    /**
     * Singularity tools are a third better than at first (owner, 2026-12-06): 5,320 uses, a sword that hits for 12 and an
     * axe for 14.5; the Reactor Plating sword still hits for 7.5.
     */
    private static void singularityToolStats(GameTestHelper helper) {
        ItemStack sword = new ItemStack(ModItems.SINGULARITY_TOOLS.sword().get());
        helper.assertTrue(sword.getMaxDamage() == 5_320, "Singularity tools should last 5,320 uses, not " + sword.getMaxDamage());
        double singularity = attackDamage(sword);
        double axe = attackDamage(new ItemStack(ModItems.SINGULARITY_TOOLS.axe().get()));
        double plating = attackDamage(new ItemStack(ModItems.REACTOR_PLATING_TOOLS.sword().get()));
        helper.assertTrue(singularity == 12 && axe == 14.5 && plating == 7.5,
                "Expected sword 12, axe 14.5 and plating sword 7.5, got " + singularity + " / " + axe + " / " + plating);
        helper.succeed();
    }

    /** What an item hits for: the hand's 1 plus its attack damage modifiers. */
    private static double attackDamage(ItemStack stack) {
        double total = 1;
        for (ItemAttributeModifiers.Entry entry : stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers()) {
            if (entry.attribute().value() == Attributes.ATTACK_DAMAGE.value()) {
                total += entry.modifier().amount();
            }
        }
        return total;
    }

    /**
     * Fluid Tank -> 3 Fluid Pipes -> Fluid Tank, 4,000 mB water in the first. The first pipe's west side Extracts from it;
     * the source tank's faces are all Output, but its redstone is High so it never pushes by itself.
     */
    private static FluidTankBlockEntity fluidPipeLine(GameTestHelper helper) {
        BlockPos source = new BlockPos(0, 1, 2);
        helper.setBlock(source, ModBlocks.FLUID_TANK.get());
        for (int x = 1; x <= 3; x++) {
            helper.setBlock(new BlockPos(x, 1, 2), ModBlocks.FLUID_PIPE.get());
        }
        helper.setBlock(new BlockPos(4, 1, 2), ModBlocks.FLUID_TANK.get());
        FluidTankBlockEntity tank = helper.getBlockEntity(source, FluidTankBlockEntity.class);
        for (RelativeSide side : RelativeSide.values()) {
            tank.getControls().setSide(side, SideMode.OUTPUT);
        }
        tank.getControls().setRedstone(RedstoneMode.HIGH);
        tank.getTank().fill(FluidResource.of(Fluids.WATER), 4_000);
        FluidPipeBlock.setMode(helper.getLevel(), helper.absolutePos(new BlockPos(1, 1, 2)), Direction.WEST, ItemPipeBlock.Mode.EXTRACT);
        return tank;
    }

    /** The fluid in the tank at {@code pos} (mB). */
    private static int fluidIn(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockEntity(pos, FluidTankBlockEntity.class).getTank().getAmount();
    }

    /**
     * Fluid pipes Extract like Item Pipes (owner, 2026-12-06): a side starts at redstone High, so nothing moves until
     * the pipe is powered; then the tank's 4,000 mB water goes down the line into the far tank.
     */
    private static void fluidPipeExtractsWithRedstone(GameTestHelper helper) {
        FluidTankBlockEntity source = fluidPipeLine(helper);
        helper.runAfterDelay(40, () -> {
            helper.assertTrue(fluidIn(helper, new BlockPos(0, 1, 2)) == 4_000, "Without a signal nothing should be pulled");
            helper.setBlock(new BlockPos(1, 2, 2), Blocks.REDSTONE_BLOCK);
            helper.succeedWhen(() -> {
                int far = fluidIn(helper, new BlockPos(4, 1, 2));
                helper.assertTrue(far == 4_000, "The far tank should get all 4,000 mB, has " + far);
                helper.assertTrue(fluidIn(helper, new BlockPos(0, 1, 2)) == 0, "The source tank should be empty");
            });
        });
    }

    /**
     * With a circuit, a water whitelist and round robin, the Extract side shares the water between a near tank and the
     * far one, 2,000 mB each (closest first would fill the near one only).
     */
    private static void fluidPipeFilterRoundRobin(GameTestHelper helper) {
        fluidPipeLine(helper);
        helper.setBlock(new BlockPos(2, 1, 3), ModBlocks.FLUID_TANK.get()); // next to the middle pipe
        FluidPipeBlockEntity pipe = helper.getBlockEntity(new BlockPos(1, 1, 2), FluidPipeBlockEntity.class);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        FluidPipeMenu menu = new FluidPipeMenu(0, player.getInventory(), pipe, Direction.WEST);
        menu.getSlot(FluidPipeMenu.CIRCUIT_SLOT).set(new ItemStack(ModItems.ELECTRONIC_CIRCUIT.get()));
        menu.setGhostFluid(player, 0, FluidResource.of(Fluids.WATER));
        helper.assertTrue(pipe.side(Direction.WEST).hasCircuit() && !pipe.side(Direction.WEST).spreads(),
                "The circuit should start on closest first");
        menu.clickMenuButton(player, FluidPipeMenu.BUTTON_SPREAD);
        helper.setBlock(new BlockPos(1, 2, 2), Blocks.REDSTONE_BLOCK);
        helper.succeedWhen(() -> {
            int near = fluidIn(helper, new BlockPos(2, 1, 3));
            int far = fluidIn(helper, new BlockPos(4, 1, 2));
            helper.assertTrue(near == 2_000 && far == 2_000, "Round robin should give 2,000 mB to each tank, got " + near + " / " + far);
        });
    }

    /**
     * An Insert side's filter limits what its block gets, also for fluid a machine pushes into the pipes: the source
     * tank pushes its water (no Extract side), and the near tank's side only takes lava, so all of it goes to the far one.
     */
    private static void fluidPipeInsertSideFilters(GameTestHelper helper) {
        FluidTankBlockEntity source = fluidPipeLine(helper);
        FluidPipeBlock.setMode(helper.getLevel(), helper.absolutePos(new BlockPos(1, 1, 2)), Direction.WEST, ItemPipeBlock.Mode.INSERT);
        helper.setBlock(new BlockPos(2, 1, 3), ModBlocks.FLUID_TANK.get());
        FluidPipeBlockEntity pipe = helper.getBlockEntity(new BlockPos(2, 1, 2), FluidPipeBlockEntity.class);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        FluidPipeMenu menu = new FluidPipeMenu(0, player.getInventory(), pipe, Direction.SOUTH);
        menu.getSlot(FluidPipeMenu.CIRCUIT_SLOT).set(new ItemStack(ModItems.ELECTRONIC_CIRCUIT.get()));
        menu.setGhostFluid(player, 0, FluidResource.of(Fluids.LAVA));
        source.getControls().setRedstone(RedstoneMode.IGNORE);
        helper.succeedWhen(() -> {
            int near = fluidIn(helper, new BlockPos(2, 1, 3));
            int far = fluidIn(helper, new BlockPos(4, 1, 2));
            helper.assertTrue(near == 0 && far == 4_000, "The lava-only side should take no water, got " + near + " near / " + far + " far");
        });
    }

    /**
     * Right-click opens a tank's side config (owner, 2026-12-06): the menu's side buttons change the tank's faces, and it
     * names the block so the cube shows the right textures (Containment Cell too).
     */
    private static void fluidTankMenuSetsSides(GameTestHelper helper) {
        BlockPos tankPos = new BlockPos(1, 1, 1);
        BlockPos cellPos = new BlockPos(3, 1, 1);
        helper.setBlock(tankPos, ModBlocks.FLUID_TANK.get());
        helper.setBlock(cellPos, ModBlocks.CONTAINMENT_CELL.get());
        FluidTankBlockEntity tank = helper.getBlockEntity(tankPos, FluidTankBlockEntity.class);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        SideConfigMenu menu = new SideConfigMenu(0, tank);
        helper.assertTrue(tank.getControls().side(RelativeSide.TOP) == SideMode.INPUT, "A new tank's top should be Input");
        menu.clickMenuButton(player, MachineControls.BUTTON_FIRST_SIDE + RelativeSide.TOP.ordinal());
        helper.assertTrue(tank.getControls().side(RelativeSide.TOP) == SideMode.OUTPUT && menu.getSideMode(RelativeSide.TOP) == SideMode.OUTPUT,
                "The side button should turn the top to Output, got " + tank.getControls().side(RelativeSide.TOP));
        SideConfigMenu cell = new SideConfigMenu(0, helper.getBlockEntity(cellPos, FluidTankBlockEntity.class));
        helper.assertTrue("fluid_tank".equals(menu.blockName()) && "containment_cell".equals(cell.blockName()),
                "The menus should name their blocks, got " + menu.blockName() + " / " + cell.blockName());
        helper.succeed();
    }

    /**
     * The circuit sets the filter's size (owner, 2026-12-17): Plasma opens 18 slots (the 19th refuses an item),
     * Fusion 27, Antimatter 36, and a smaller circuit hides the far entries without forgetting them. A circuit going in leaves the
     * side on closest first, and taking it out turns round robin off. The Fusion Item Pipe takes any of the four.
     */
    private static void itemPipeCircuitSizesTheFilter(GameTestHelper helper) {
        itemPipeLine(helper);
        ItemPipeBlockEntity pipe = helper.getBlockEntity(new BlockPos(1, 1, 2), ItemPipeBlockEntity.class);
        PipeSide side = pipe.side(Direction.WEST);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemPipeMenu menu = new ItemPipeMenu(0, player.getInventory(), pipe, Direction.WEST);
        Slot circuit = menu.getSlot(ItemPipeMenu.CIRCUIT_SLOT);
        circuit.set(new ItemStack(ModItems.PLASMA_CIRCUIT.get()));
        helper.assertTrue(side.filterSlots() == 18 && menu.filterSlots() == 18, "A Plasma Circuit should open 18 slots, opens " + side.filterSlots());
        helper.assertFalse(side.spreads(), "A circuit going in should leave the side on closest first");
        menu.setGhost(player, ItemPipeMenu.FILTER_START + 17, new ItemStack(Items.RAW_IRON));
        menu.setGhost(player, ItemPipeMenu.FILTER_START + 18, new ItemStack(Items.COAL));
        helper.assertTrue(side.lists(new ItemStack(Items.RAW_IRON)), "The 18th slot should take raw iron");
        helper.assertFalse(side.lists(new ItemStack(Items.COAL)), "The 19th slot is closed by a Plasma Circuit");
        helper.assertTrue(menu.getSlot(ItemPipeMenu.FILTER_START + 17).isActive() && !menu.getSlot(ItemPipeMenu.FILTER_START + 18).isActive(),
                "Only the opened slots should show");

        menu.clickMenuButton(player, ItemPipeMenu.BUTTON_SPREAD);
        helper.assertTrue(side.spreads(), "The button should turn round robin on");
        circuit.remove(1);
        helper.assertFalse(side.isRoundRobin(), "Taking the circuit out should go back to closest first");
        circuit.set(new ItemStack(ModItems.ANTIMATTER_CIRCUIT.get()));
        helper.assertTrue(side.filterSlots() == 36 && !side.spreads(), "An Antimatter Circuit should open 36 slots, closest first");
        menu.setGhost(player, ItemPipeMenu.FILTER_START + 35, new ItemStack(Items.RAW_GOLD));
        helper.assertTrue(side.lists(new ItemStack(Items.RAW_GOLD)), "The 36th slot should take raw gold");
        circuit.set(new ItemStack(ModItems.FUSION_CIRCUIT.get()));
        helper.assertTrue(side.filterSlots() == 27 && !side.lists(new ItemStack(Items.RAW_GOLD)),
                "A Fusion Circuit should open 27 slots, got " + side.filterSlots());
        circuit.set(new ItemStack(ModItems.ELECTRONIC_CIRCUIT.get()));
        helper.assertTrue(side.filterSlots() == 9 && !side.lists(new ItemStack(Items.RAW_GOLD)) && !side.lists(new ItemStack(Items.RAW_IRON)),
                "An Electronic Circuit should use only the first 9 slots");
        circuit.set(new ItemStack(ModItems.ANTIMATTER_CIRCUIT.get()));
        helper.assertTrue(side.lists(new ItemStack(Items.RAW_GOLD)) && side.lists(new ItemStack(Items.RAW_IRON)),
                "The Antimatter Circuit back should bring the far entries back");

        helper.setBlock(new BlockPos(2, 1, 4), ModBlocks.FUSION_ITEM_PIPE.get());
        ItemPipeBlockEntity fusion = helper.getBlockEntity(new BlockPos(2, 1, 4), ItemPipeBlockEntity.class);
        Slot fusionCircuit = new ItemPipeMenu(1, player.getInventory(), fusion, Direction.WEST).getSlot(ItemPipeMenu.CIRCUIT_SLOT);
        helper.assertTrue(fusionCircuit.mayPlace(new ItemStack(ModItems.ELECTRONIC_CIRCUIT.get())), "The Fusion Item Pipe should take an Electronic Circuit");
        helper.assertFalse(fusionCircuit.mayPlace(new ItemStack(ModItems.SINGULARITY_CIRCUIT.get())), "Singularity Circuits aren't pipe circuits");
        helper.succeed();
    }

    /** An Energy Cable is "straight" (no node) only with exactly two opposite connections; a corner or an end has a node. */
    private static void energyCableStraightOrNode(GameTestHelper helper) {
        BlockPos west = new BlockPos(1, 1, 2);
        BlockPos middle = new BlockPos(2, 1, 2);
        BlockPos east = new BlockPos(3, 1, 2);
        for (BlockPos pos : List.of(west, middle, east)) {
            helper.setBlock(pos, ModBlocks.ENERGY_CABLE.get());
        }
        helper.assertTrue(helper.getBlockState(middle).getValue(ConduitBlock.STRAIGHT), "A cable between two cables should be straight");
        helper.assertFalse(helper.getBlockState(west).getValue(ConduitBlock.STRAIGHT), "An end should have a node");
        helper.setBlock(middle.south(), ModBlocks.ENERGY_CABLE.get());
        helper.assertFalse(helper.getBlockState(middle).getValue(ConduitBlock.STRAIGHT), "A T-junction should have a node");
        helper.succeed();
    }

    /**
     * The chest (and the barrel the items came from) disappear while 8 raw iron are on the way: they stay in the last
     * pipe, which is stuffed. A chest placed back takes them and the pipe is back to normal.
     */
    private static void itemPipeStuffedThenRecovers(GameTestHelper helper) {
        BlockPos barrel = itemPipeLine(helper);
        helper.getBlockEntity(barrel, BarrelBlockEntity.class).setItem(0, new ItemStack(Items.RAW_IRON, 8));
        helper.setBlock(new BlockPos(1, 2, 2), Blocks.REDSTONE_BLOCK);
        BlockPos last = new BlockPos(3, 1, 2);
        BlockPos chest = new BlockPos(4, 1, 2);
        helper.runAfterDelay(3, () -> {
            helper.setBlock(chest, Blocks.AIR);
            helper.setBlock(barrel, Blocks.AIR);
        });
        helper.runAfterDelay(30, () -> {
            ItemPipeBlockEntity pipe = helper.getBlockEntity(last, ItemPipeBlockEntity.class);
            helper.assertTrue(helper.getBlockState(last).getValue(ItemPipeBlock.STUFFED), "The last pipe should be stuffed");
            helper.assertTrue(pipe.stuck().stream().mapToInt(ItemStack::getCount).sum() == 8, "It should hold the 8 raw iron, holds " + pipe.stuck());
            helper.assertTrue(helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(last)).inflate(3)).isEmpty(),
                    "Nothing should drop out");
            helper.setBlock(chest, Blocks.CHEST);
            helper.succeedWhen(() -> {
                ChestBlockEntity box = helper.getBlockEntity(chest, ChestBlockEntity.class);
                helper.assertTrue(box.countItem(Items.RAW_IRON) == 8, "The new chest should get the 8 raw iron, has " + box.countItem(Items.RAW_IRON));
                helper.assertFalse(helper.getBlockState(last).getValue(ItemPipeBlock.STUFFED), "The pipe should be back to normal");
            });
        });
    }

    /**
     * The chest at the end has room for 8 raw iron: the pipe pulls 8 once, and while those are on the way it doesn't
     * pull more (they'd have nowhere to go).
     */
    private static void itemPipePullsOnlyWhatFits(GameTestHelper helper) {
        BlockPos barrel = itemPipeLine(helper);
        BarrelBlockEntity source = helper.getBlockEntity(barrel, BarrelBlockEntity.class);
        source.setItem(0, new ItemStack(Items.RAW_IRON, 64));
        ChestBlockEntity chest = helper.getBlockEntity(new BlockPos(4, 1, 2), ChestBlockEntity.class);
        for (int slot = 0; slot < 26; slot++) {
            chest.setItem(slot, new ItemStack(Items.STONE, 64));
        }
        chest.setItem(26, new ItemStack(Items.RAW_IRON, 56));
        helper.setBlock(new BlockPos(1, 2, 2), Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(25, () -> helper.assertTrue(source.countItem(Items.RAW_IRON) == 56,
                "Only one pull of 8 should happen, the barrel has " + source.countItem(Items.RAW_IRON)));
        helper.runAfterDelay(60, () -> {
            helper.assertTrue(chest.countItem(Items.RAW_IRON) == 64, "The chest should be full, has " + chest.countItem(Items.RAW_IRON));
            helper.assertTrue(source.countItem(Items.RAW_IRON) == 56, "Nothing more should leave the barrel, it has " + source.countItem(Items.RAW_IRON));
            for (int x = 1; x <= 3; x++) {
                helper.assertFalse(helper.getBlockState(new BlockPos(x, 1, 2)).getValue(ItemPipeBlock.STUFFED), "No pipe should be stuffed");
            }
            helper.succeed();
        });
    }

    /** Barrel -> 3 Fusion Item Pipes -> chest, powered: a whole stack lands in the chest at once, nothing travels. */
    private static void fusionItemPipeMovesInstantly(GameTestHelper helper) {
        BlockPos barrel = new BlockPos(0, 1, 2);
        helper.setBlock(barrel, Blocks.BARREL);
        for (int x = 1; x <= 3; x++) {
            helper.setBlock(new BlockPos(x, 1, 2), ModBlocks.FUSION_ITEM_PIPE.get());
        }
        helper.setBlock(new BlockPos(4, 1, 2), Blocks.CHEST);
        BarrelBlockEntity source = helper.getBlockEntity(barrel, BarrelBlockEntity.class);
        source.setItem(0, new ItemStack(Items.RAW_IRON, 64));
        source.setItem(1, new ItemStack(Items.RAW_GOLD, 10));
        ItemPipeBlock.setMode(helper.getLevel(), helper.absolutePos(new BlockPos(1, 1, 2)), Direction.WEST, ItemPipeBlock.Mode.EXTRACT);
        helper.setBlock(new BlockPos(1, 2, 2), Blocks.REDSTONE_BLOCK);
        helper.runAfterDelay(3, () -> {
            ChestBlockEntity chest = helper.getBlockEntity(new BlockPos(4, 1, 2), ChestBlockEntity.class);
            helper.assertTrue(chest.countItem(Items.RAW_IRON) == 64, "The 64 raw iron should be in the chest at once, it has " + chest.countItem(Items.RAW_IRON));
            for (int x = 1; x <= 3; x++) {
                helper.assertTrue(helper.getBlockEntity(new BlockPos(x, 1, 2), ItemPipeBlockEntity.class).items().isEmpty(), "Nothing should travel");
            }
            helper.succeed();
        });
    }

    /**
     * Sneak + Configure-mode wrench: an Energy Cable goes straight into the inventory; Marble, Purpleheart Planks (the
     * decorative sets, owner 2026-12-05) and a vanilla block stay put.
     */
    private static void wrenchPicksUpAnyModBlock(GameTestHelper helper) {
        BlockPos cable = new BlockPos(1, 1, 2);
        BlockPos marble = new BlockPos(2, 1, 2);
        BlockPos stone = new BlockPos(3, 1, 2);
        BlockPos planks = new BlockPos(1, 1, 3);
        helper.setBlock(cable, ModBlocks.ENERGY_CABLE.get());
        helper.setBlock(marble, ModBlocks.MARBLE.stone.get());
        helper.setBlock(stone, Blocks.STONE);
        helper.setBlock(planks, ModBlocks.PURPLEHEART.planks.get());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        ItemStack wrench = WrenchItem.withMode(WrenchMode.CONFIGURE);
        for (BlockPos pos : List.of(cable, marble, stone, planks)) {
            useWrench(helper, player, wrench, pos, new Vec3(0, 0.5, 0), Direction.UP);
        }
        helper.assertBlockNotPresent(ModBlocks.ENERGY_CABLE.get(), cable);
        helper.assertBlockPresent(ModBlocks.MARBLE.stone.get(), marble);
        helper.assertBlockPresent(ModBlocks.PURPLEHEART.planks.get(), planks);
        helper.assertBlockPresent(Blocks.STONE, stone);
        helper.assertTrue(player.getInventory().countItem(ModItems.ENERGY_CABLE.get()) == 1, "The cable should be in the inventory");
        helper.assertTrue(player.getInventory().countItem(ModBlocks.MARBLE.stone.get().asItem()) == 0,
                "The marble should stay in the world");
        helper.assertTrue(helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(cable)).inflate(3)).isEmpty(),
                "Nothing should drop on the ground");
        helper.succeed();
    }

    /** A Fusion Item Pipe next to an Item Pipe: neither joins the other. */
    private static void fusionItemPipeKeepsToItself(GameTestHelper helper) {
        BlockPos fusion = new BlockPos(2, 1, 2);
        helper.setBlock(fusion, ModBlocks.FUSION_ITEM_PIPE.get());
        helper.setBlock(fusion.east(), ModBlocks.ITEM_PIPE.get());
        helper.assertTrue(helper.getBlockState(fusion).getValue(ConduitBlock.CONNECTIONS.get(Direction.EAST)) == CableConnection.NONE,
                "The Fusion Item Pipe shouldn't join an Item Pipe");
        helper.assertTrue(helper.getBlockState(fusion.east()).getValue(ConduitBlock.CONNECTIONS.get(Direction.WEST)) == CableConnection.NONE,
                "The Item Pipe shouldn't join a Fusion Item Pipe");
        helper.succeed();
    }

    /** The wrench's Cables/Pipes mode on a side touching a chest: Insert -> Extract -> None (cut) -> Insert. */
    private static void itemPipeWrenchCyclesMode(GameTestHelper helper) {
        BlockPos pipePos = new BlockPos(2, 1, 2);
        helper.setBlock(pipePos, ModBlocks.ITEM_PIPE.get());
        helper.setBlock(pipePos.east(), Blocks.CHEST);
        BlockPos abs = helper.absolutePos(pipePos);
        Level level = helper.getLevel();
        helper.assertTrue(ItemPipeBlock.mode(level, abs, Direction.EAST) == ItemPipeBlock.Mode.INSERT, "A new side should be Insert");
        helper.assertTrue(ItemPipeBlock.cycleMode(level, abs, Direction.EAST) == ItemPipeBlock.Mode.EXTRACT, "Insert -> Extract");
        helper.assertTrue(helper.getBlockEntity(pipePos, ItemPipeBlockEntity.class).side(Direction.EAST).redstone() == RedstoneMode.HIGH,
                "Extract should start at redstone High");
        helper.assertTrue(ItemPipeBlock.cycleMode(level, abs, Direction.EAST) == ItemPipeBlock.Mode.NONE, "Extract -> None");
        helper.assertTrue(helper.getBlockState(pipePos).getValue(ConduitBlock.CONNECTIONS.get(Direction.EAST)) == CableConnection.DISABLED,
                "None should cut the side");
        helper.assertTrue(ItemPipeBlock.cycleMode(level, abs, Direction.EAST) == ItemPipeBlock.Mode.INSERT, "None -> Insert");
        helper.assertTrue(helper.getBlockState(pipePos).getValue(ConduitBlock.CONNECTIONS.get(Direction.EAST)) == CableConnection.MACHINE,
                "Insert should connect the side again");
        helper.succeed();
    }

    /** Extract sides pull from the Creative Chest: an Item Pipe into a chest, a Fusion Item Pipe into a Froth Flotation Cell. */
    private static void creativeChestFeedsItemPipes(GameTestHelper helper) {
        BlockPos chestPos = new BlockPos(3, 1, 1);
        BlockPos cellPos = new BlockPos(3, 1, 3);
        for (int z = 1; z <= 3; z += 2) {
            BlockPos creative = new BlockPos(0, 1, z);
            helper.setBlock(creative, ModBlocks.CREATIVE_CHEST.get());
            helper.getBlockEntity(creative, CreativeChestBlockEntity.class).setItem(ItemResource.of(Items.RAW_IRON));
            for (int x = 1; x <= 2; x++) {
                helper.setBlock(new BlockPos(x, 1, z), z == 1 ? ModBlocks.ITEM_PIPE.get() : ModBlocks.FUSION_ITEM_PIPE.get());
            }
            ItemPipeBlock.setMode(helper.getLevel(), helper.absolutePos(new BlockPos(1, 1, z)), Direction.WEST, ItemPipeBlock.Mode.EXTRACT);
            helper.setBlock(new BlockPos(1, 2, z), Blocks.REDSTONE_BLOCK);
        }
        helper.setBlock(chestPos, Blocks.CHEST); // after the pipes: placing a block is what joins them to it here
        helper.setBlock(cellPos, ModBlocks.FROTH_FLOTATION_CELL.get());
        helper.succeedWhen(() -> {
            int inChest = helper.getBlockEntity(chestPos, ChestBlockEntity.class).countItem(Items.RAW_IRON);
            int inCell = helper.getBlockEntity(cellPos, FrothFlotationCellBlockEntity.class).countItem(Items.RAW_IRON);
            helper.assertTrue(inChest >= 16, "The Item Pipe should bring raw iron to the chest, has " + inChest);
            helper.assertTrue(inCell == 64, "The Fusion Item Pipe should fill the cell's input with raw iron, has " + inCell);
        });
    }

    /** The Creative Chest gives any amount of its item through its capability, of nothing else, and takes nothing in. */
    private static void creativeChestEndless(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.CREATIVE_CHEST.get());
        CreativeChestBlockEntity creative = helper.getBlockEntity(pos, CreativeChestBlockEntity.class);
        creative.setItem(ItemResource.of(Items.IRON_INGOT));
        ResourceHandler<ItemResource> handler = creative.getItemHandler(Direction.UP);
        try (Transaction tx = Transaction.openRoot()) {
            helper.assertTrue(handler.extract(ItemResource.of(Items.IRON_INGOT), 10_000, tx) == 10_000, "It should give 10,000 iron");
            helper.assertTrue(handler.extract(ItemResource.of(Items.GOLD_INGOT), 5, tx) == 0, "It should give no gold");
            helper.assertTrue(handler.insert(ItemResource.of(Items.IRON_INGOT), 5, tx) == 0, "It should take nothing in");
        }
        helper.succeed();
    }

    /**
     * A 5x5 ring forms; a missing corner unforms it; an extra segment touching the inside of the ring keeps it unformed;
     * taking that away forms it again.
     */
    private static void acceleratorRingFormsAndUnforms(GameTestHelper helper) {
        ParticleAcceleratorBlockEntity accelerator = buildAccelerator(helper);
        BlockPos corner = new BlockPos(0, 1, 0);
        BlockPos inside = new BlockPos(1, 1, 1);
        int wait = ParticleAcceleratorBlockEntity.FORM_CHECK_INTERVAL + 2;
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(accelerator.isFormed() && accelerator.getRingSide() == 5,
                    "The 5x5 ring didn't form (side " + accelerator.getRingSide() + ")");
            helper.setBlock(corner, Blocks.AIR);
            helper.runAfterDelay(wait, () -> {
                helper.assertTrue(!accelerator.isFormed(), "The ring stayed formed with a corner missing");
                helper.setBlock(corner, ModBlocks.ACCELERATOR_SEGMENT.get());
                helper.setBlock(inside, ModBlocks.ACCELERATOR_SEGMENT.get());
                helper.runAfterDelay(wait, () -> {
                    helper.assertTrue(!accelerator.isFormed(), "A segment touching the inside of the ring should break it");
                    helper.setBlock(inside, Blocks.AIR);
                    helper.runAfterDelay(wait, () -> {
                        helper.assertTrue(accelerator.isFormed(), "The ring should form again");
                        helper.succeed();
                    });
                });
            });
        });
    }

    /**
     * A 5x5 ring with an Input port on the west side (FE from a Creative Energy Battery above, hydrogen from a Creative
     * Fluid Tank inside the ring) and an Output port opposite it, on the east side, with a Containment Cell under it:
     * it makes antimatter, the Output port pushes it into the cell, the Input port gives none, and the ring glows.
     */
    private static void acceleratorMakesAntimatter(GameTestHelper helper) {
        ParticleAcceleratorBlockEntity accelerator = buildAccelerator(helper);
        BlockPos port = new BlockPos(0, 1, 2);
        BlockPos outputPort = new BlockPos(4, 1, 2);
        helper.setBlock(outputPort, ModBlocks.ACCELERATOR_PORT.get().defaultBlockState().setValue(AcceleratorPortBlock.OUTPUT, true));
        helper.setBlock(outputPort.below(), ModBlocks.CONTAINMENT_CELL.get());
        helper.setBlock(port.below(), ModBlocks.CONTAINMENT_CELL.get());
        helper.setBlock(port.above(), ModBlocks.CREATIVE_ENERGY_BATTERY.get());
        helper.setBlock(port.east(), ModBlocks.CREATIVE_FLUID_TANK.get());
        CreativeFluidTankBlockEntity creative = helper.getBlockEntity(port.east(), CreativeFluidTankBlockEntity.class);
        CreativeFluidTankMenu menu = new CreativeFluidTankMenu(0, helper.makeMockPlayer(GameType.CREATIVE).getInventory(), creative,
                new SimpleContainerData(CreativeFluidTankBlockEntity.DATA_COUNT));
        int hydrogen = CreativeFluidTankBlockEntity.fluids().indexOf(ModFluids.HYDROGEN.get()) + 1;
        helper.assertTrue(hydrogen > 0 && menu.clickMenuButton(helper.makeMockPlayer(GameType.CREATIVE), hydrogen), "The picker refused hydrogen");
        var cell = helper.getBlockEntity(outputPort.below(), ContainmentCellBlockEntity.class).getTank();
        var inputSide = helper.getBlockEntity(port.below(), ContainmentCellBlockEntity.class).getTank();
        helper.succeedWhen(() -> {
            helper.assertTrue(cell.getAmount() >= 2 && ModFluids.isAntimatter(cell.getFluid()),
                    "Expected antimatter in the cell, has " + cell.getStack() + " (accelerator: " + accelerator.getStatus() + ")");
            helper.assertTrue(inputSide.getAmount() == 0, "The Input port shouldn't give antimatter");
            helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 0)).getValue(MachineBlock.LIT), "The ring should glow while running");
        });
    }

    /**
     * 2 mB of antimatter in an Annihilation Generator become 2 x 2,000,000 FE, all pushed into an Antimatter Energy
     * Battery next to it (far more than a 16-bit GUI slot could show, so this also covers the split rate).
     */
    private static void annihilationGeneratorChargesBattery(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ANNIHILATION_GENERATOR.get());
        helper.setBlock(pos.east(), ModBlocks.ANTIMATTER_ENERGY_BATTERY.get());
        var generator = helper.getBlockEntity(pos, AnnihilationGeneratorBlockEntity.class);
        EnergyBatteryBlockEntity battery = helper.getBlockEntity(pos.east(), EnergyBatteryBlockEntity.class);
        generator.getAntimatter().fill(FluidResource.of(ModFluids.ANTIMATTER.get()), 2);
        int expected = 2 * AnnihilationGeneratorBlockEntity.ENERGY_PER_MB.get();
        helper.succeedWhen(() -> {
            helper.assertTrue(generator.getAntimatter().getAmount() == 0, "The generator should have burned both mB");
            helper.assertTrue(battery.getEnergy() == expected, "Expected " + expected + " FE in the battery, has " + battery.getEnergy());
        });
    }

    /**
     * A Fusion Circuit + 10 mB antimatter -> Antimatter Circuit in the Assembler. With 15 mB and two Fusion
     * Circuits, it makes one and waits (5 mB isn't enough for the second); an Electronic Circuit still needs no antimatter.
     */
    private static void assemblerMakesAntimatterCircuit(GameTestHelper helper) {
        PlasmaMachineBlockEntity assembler = placeAssembler(helper, new BlockPos(1, 1, 2), new ItemStack(ModItems.FUSION_CIRCUIT.get(), 2));
        var antimatter = ((CircuitAssemblerBlockEntity) assembler).getAntimatter();
        antimatter.fill(FluidResource.of(ModFluids.ANTIMATTER.get()), 15);
        PlasmaMachineBlockEntity plain = placeAssembler(helper, new BlockPos(3, 1, 2), new ItemStack(ModItems.ELECTRONIC_CIRCUIT.get()));
        int time = CircuitAssemblerBlockEntity.PROCESS_TIME.get();
        helper.runAfterDelay(time * 2 + 20, () -> {
            ItemStack output = assembler.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(output.is(ModItems.ANTIMATTER_CIRCUIT.get()) && output.getCount() == 1,
                    "Expected exactly one Antimatter Circuit, got " + output);
            helper.assertTrue(antimatter.getAmount() == 5, "Expected 5 mB antimatter left, has " + antimatter.getAmount());
            helper.assertTrue(plain.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT).is(ModItems.PLASMA_CIRCUIT.get()),
                    "The Electronic Circuit should still become a Plasma Circuit without antimatter");
            helper.succeed();
        });
    }

    /**
     * 3 raw iron, but water and oxygen for only two operations: the Froth Flotation Cell makes 2 x 4 Iron Concentrate,
     * uses all the fluid, and waits with the third raw iron still in its input.
     */
    private static void flotationCellMakesConcentrate(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.FROTH_FLOTATION_CELL.get());
        var cell = helper.getBlockEntity(pos, FrothFlotationCellBlockEntity.class);
        ((MachineEnergyStorage) cell.getEnergyHandler()).set(MachineConfig.ANTIMATTER_MACHINES_ENERGY_CAPACITY.get());
        int water = FrothFlotationCellBlockEntity.WATER_PER_OPERATION.get();
        int oxygen = FrothFlotationCellBlockEntity.OXYGEN_PER_OPERATION.get();
        cell.getWater().fill(FluidResource.of(Fluids.WATER), water * 2);
        cell.getOxygen().fill(FluidResource.of(ModFluids.OXYGEN.get()), oxygen * 2);
        cell.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON, 3));
        int time = FrothFlotationCellBlockEntity.PROCESS_TIME.get();
        helper.runAfterDelay(time * 3 + 20, () -> {
            ItemStack output = cell.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(output.is(ModItems.CONCENTRATE_IRON.get()) && output.getCount() == 8, "Expected 8 Iron Concentrate, got " + output);
            helper.assertTrue(cell.getWater().getAmount() == 0 && cell.getOxygen().getAmount() == 0, "The fluids for two operations should be used up");
            helper.assertTrue(cell.getItem(ElectricMachineBlockEntity.SLOT_INPUT).getCount() == 1, "The third raw iron should still be waiting");
            helper.succeed();
        });
    }

    /** Every machine step that takes raw ore takes a block of it too, for nine times the result and nine operations. */
    private static void rawBlocksGiveNineTimesAsMuch(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<RecipeType<? extends ItemProcessingRecipe>> steps = List.of(ModRecipes.GRANULATING_TYPE.get(), ModRecipes.WASHING_TYPE.get(),
                ModRecipes.FLOTATION_TYPE.get(), ModRecipes.SINGULARITY_TYPE.get());
        Map<Item, Item> blocks = Map.of(Items.RAW_IRON, Items.RAW_IRON_BLOCK, Items.RAW_COPPER, Items.RAW_COPPER_BLOCK,
                Items.RAW_GOLD, Items.RAW_GOLD_BLOCK);
        for (RecipeType<? extends ItemProcessingRecipe> step : steps) {
            blocks.forEach((raw, block) -> {
                ItemProcessingRecipe one = machineRecipe(level, step, raw);
                ItemProcessingRecipe nine = machineRecipe(level, step, block);
                helper.assertTrue(one != null && nine != null, step + " should take " + raw + " and " + block);
                ItemStack fromRaw = one.getResult().create();
                ItemStack fromBlock = nine.getResult().create();
                helper.assertTrue(ItemStack.isSameItemSameComponents(fromRaw, fromBlock) && fromBlock.getCount() == 9 * fromRaw.getCount(),
                        step + ": " + block + " should give 9 x " + fromRaw + ", gives " + fromBlock);
                helper.assertTrue(one.getOperations() == 1 && nine.getOperations() == 9, step + ": " + block + " should take 9 operations");
            });
        }
        helper.succeed();
    }

    private static @Nullable ItemProcessingRecipe machineRecipe(ServerLevel level, RecipeType<? extends ItemProcessingRecipe> type, Item input) {
        return level.recipeAccess().getRecipeFor(type, new SingleRecipeInput(new ItemStack(input)), level)
                .map(RecipeHolder::value).orElse(null);
    }

    /**
     * A block of raw iron takes nine raw irons' worth of work and gives nothing before the end: 9 x the time in the Coal
     * Granulator (18 granulated), and 9 x the time, FE and fluids in the Froth Flotation Cell (36 concentrate).
     */
    private static void rawBlockCostsNineOperations(GameTestHelper helper) {
        BlockPos granulatorPos = new BlockPos(0, 1, 0);
        BlockPos cellPos = new BlockPos(3, 1, 3);
        helper.setBlock(granulatorPos, ModBlocks.COAL_GRANULATOR.get());
        helper.setBlock(cellPos, ModBlocks.FROTH_FLOTATION_CELL.get());

        var granulator = helper.getBlockEntity(granulatorPos, FuelMachineBlockEntity.class);
        granulator.setItem(FuelMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON_BLOCK));
        granulator.setItem(FuelMachineBlockEntity.SLOT_FUEL, new ItemStack(Items.COAL));
        int ticks = 9 * granulator.getTotalProcessTime();
        runTicks(helper, granulatorPos, granulator, ticks / 2);
        helper.assertTrue(Math.abs(granulator.getProgress() - granulator.getTotalProcessTime() / 2) <= 1,
                "Half way the arrow should be half full, is at " + granulator.getProgress() + " of " + granulator.getTotalProcessTime());
        runTicks(helper, granulatorPos, granulator, ticks - ticks / 2 - 1);
        helper.assertTrue(granulator.getItem(FuelMachineBlockEntity.SLOT_OUTPUT).isEmpty(), "The granulator should need all nine operations");
        runTicks(helper, granulatorPos, granulator, 1);
        ItemStack granulated = granulator.getItem(FuelMachineBlockEntity.SLOT_OUTPUT);
        helper.assertTrue(granulated.is(ModItems.GRANULATED_IRON.get()) && granulated.getCount() == 18, "Expected 18 Granulated Iron, got " + granulated);
        helper.assertTrue(granulator.getItem(FuelMachineBlockEntity.SLOT_INPUT).isEmpty(), "The raw iron block should be used up");

        var cell = helper.getBlockEntity(cellPos, FrothFlotationCellBlockEntity.class);
        MachineEnergyStorage energy = (MachineEnergyStorage) cell.getEnergyHandler();
        cell.getWater().fill(FluidResource.of(Fluids.WATER), 9 * FrothFlotationCellBlockEntity.WATER_PER_OPERATION.get());
        cell.getOxygen().fill(FluidResource.of(ModFluids.OXYGEN.get()), 9 * FrothFlotationCellBlockEntity.OXYGEN_PER_OPERATION.get());
        cell.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON_BLOCK));
        int used = 0;
        for (int i = 0; i < 9 * cell.getTotalProcessTime(); i++) {
            helper.assertTrue(cell.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT).isEmpty(), "The cell should need all nine operations");
            energy.set(energy.getCapacity());
            runTicks(helper, cellPos, cell, 1);
            used += energy.getCapacity() - energy.getEnergy();
        }
        ItemStack concentrate = cell.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
        helper.assertTrue(concentrate.is(ModItems.CONCENTRATE_IRON.get()) && concentrate.getCount() == 36, "Expected 36 Iron Concentrate, got " + concentrate);
        helper.assertTrue(cell.getWater().getAmount() == 0 && cell.getOxygen().getAmount() == 0, "The fluids for nine operations should be used up");
        int expected = 9 * cell.getTotalProcessTime() * FrothFlotationCellBlockEntity.ENERGY_PER_TICK.get();
        helper.assertTrue(used == expected, "Expected " + expected + " FE used, was " + used);
        helper.succeed();
    }

    /** Runs a machine's own tick this many times right now. */
    private static void runTicks(GameTestHelper helper, BlockPos pos, TickingMachine machine, int ticks) {
        for (int i = 0; i < ticks; i++) {
            machine.serverTick(helper.getLevel(), helper.absolutePos(pos), helper.getBlockState(pos));
        }
    }

    /**
     * The tier-5 suite, one step each: the Antimatter Washer turns 2 Iron Concentrate into 2 Washed Iron (125 mB water
     * each), the Purifier 2 Washed into 2 Purified (25 mB oxygen each), the Granulator 1 raw iron into 2 granulated and
     * the Smelter granulated iron into an ingot.
     */
    private static void antimatterSuiteRunsTheChain(GameTestHelper helper) {
        int fe = MachineConfig.ANTIMATTER_MACHINES_ENERGY_CAPACITY.get();
        BlockPos washerPos = new BlockPos(0, 1, 0);
        BlockPos purifierPos = new BlockPos(4, 1, 0);
        BlockPos granulatorPos = new BlockPos(0, 1, 4);
        BlockPos smelterPos = new BlockPos(4, 1, 4);
        helper.setBlock(washerPos, ModBlocks.ANTIMATTER_WASHER.get());
        helper.setBlock(purifierPos, ModBlocks.ANTIMATTER_PURIFIER.get());
        helper.setBlock(granulatorPos, ModBlocks.ANTIMATTER_GRANULATOR.get());
        helper.setBlock(smelterPos, ModBlocks.ANTIMATTER_SMELTER.get());
        var washer = helper.getBlockEntity(washerPos, AntimatterWasherBlockEntity.class);
        var purifier = helper.getBlockEntity(purifierPos, AntimatterPurifierBlockEntity.class);
        ElectricMachineBlockEntity granulator = helper.getBlockEntity(granulatorPos, ElectricMachineBlockEntity.class);
        ElectricMachineBlockEntity smelter = helper.getBlockEntity(smelterPos, ElectricMachineBlockEntity.class);
        for (ElectricMachineBlockEntity machine : List.of(washer, purifier, granulator, smelter)) {
            ((MachineEnergyStorage) machine.getEnergyHandler()).set(fe);
        }
        washer.getWater().fill(FluidResource.of(Fluids.WATER), 300);
        purifier.getOxygen().fill(FluidResource.of(ModFluids.OXYGEN.get()), 60);
        washer.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(ModItems.CONCENTRATE_IRON.get(), 2));
        purifier.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(ModItems.WASHED_IRON.get(), 2));
        granulator.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON));
        smelter.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(ModItems.GRANULATED_IRON.get()));
        helper.succeedWhen(() -> {
            ItemStack washed = washer.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(washed.is(ModItems.WASHED_IRON.get()) && washed.getCount() == 2, "Washer: expected 2 Washed Iron, got " + washed);
            helper.assertTrue(washer.getWater().getAmount() == 50, "Washer: expected 50 mB water left, has " + washer.getWater().getAmount());
            ItemStack purified = purifier.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(purified.is(ModItems.PURIFIED_IRON.get()) && purified.getCount() == 2, "Purifier: expected 2 Purified Iron, got " + purified);
            helper.assertTrue(purifier.getOxygen().getAmount() == 10, "Purifier: expected 10 mB oxygen left, has " + purifier.getOxygen().getAmount());
            ItemStack granulated = granulator.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(granulated.is(ModItems.GRANULATED_IRON.get()) && granulated.getCount() == 2, "Granulator: expected 2 granulated iron, got " + granulated);
            helper.assertTrue(smelter.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT).is(Items.IRON_INGOT), "Smelter: no iron ingot yet");
        });
    }

    /**
     * One machine that needs power sharing a cable with five full batteries gets everything the cable carries, and
     * every FE that leaves the source arrives.
     */
    private static void cableGivesFullShareToHungryMachine(GameTestHelper helper) {
        BlockPos sourcePos = new BlockPos(0, 1, 2);
        BlockPos hungryPos = new BlockPos(1, 1, 1);
        helper.setBlock(sourcePos, ModBlocks.FUSION_ENERGY_BATTERY.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        helper.setBlock(hungryPos, ModBlocks.PLASMA_GRANULATOR.get());
        for (BlockPos full : List.of(new BlockPos(1, 1, 3), new BlockPos(2, 1, 1), new BlockPos(2, 1, 3),
                new BlockPos(3, 1, 1), new BlockPos(3, 1, 3))) {
            helper.setBlock(full, ModBlocks.ENERGY_BATTERY.get());
            helper.getBlockEntity(full, EnergyBatteryBlockEntity.class).setEnergy(EnergyBatteryBlockEntity.CAPACITY.get());
        }
        EnergyBatteryBlockEntity source = helper.getBlockEntity(sourcePos, EnergyBatteryBlockEntity.class);
        int start = 1_000_000;
        source.setEnergy(start);
        source.getControls().setSide(RelativeSide.LEFT, SideMode.OUTPUT); // facing north, left is east: the cable
        for (int x = 3; x >= 1; x--) {
            placeConduit(helper, new BlockPos(x, 1, 2), ModBlocks.ENERGY_CABLE.get());
        }
        helper.runAfterDelay(20, () -> {
            int sent = start - source.getEnergy();
            int got = helper.getBlockEntity(hungryPos, ElectricMachineBlockEntity.class).getEnergyHandler().getAmountAsInt();
            helper.assertTrue(sent == got, "The battery lost " + sent + " FE but the granulator got " + got);
            helper.assertTrue(got >= 15 * EnergyCableBlock.ENERGY_CABLE_RATE.getAsInt(), "The granulator only got " + got + " FE in 20 ticks");
            helper.succeed();
        });
    }

    /** The wrench in Configure mode switches every multiblock's port between Input and Output (and back). */
    private static void wrenchSwitchesMultiblockPorts(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        ItemStack wrench = new ItemStack(ModItems.WRENCH.get());
        wrench.set(ModDataComponents.WRENCH_MODE.get(), WrenchMode.CONFIGURE);
        for (Block port : List.of(ModBlocks.REACTOR_PORT.get(), ModBlocks.ACCELERATOR_PORT.get(), ModBlocks.HORIZON_PORT.get())) {
            helper.setBlock(pos, port);
            helper.assertTrue(!helper.getBlockState(pos).getValue(AcceleratorPortBlock.OUTPUT), "A new port should be Input: " + port);
            useWrench(helper, player, wrench, pos, new Vec3(0, 0.5, 0), Direction.UP);
            helper.assertTrue(helper.getBlockState(pos).getValue(AcceleratorPortBlock.OUTPUT), "One Configure click should make it Output: " + port);
            useWrench(helper, player, wrench, pos, new Vec3(0.5, 0, 0), Direction.EAST);
            helper.assertTrue(!helper.getBlockState(pos).getValue(AcceleratorPortBlock.OUTPUT), "A second click should make it Input again: " + port);
        }
        helper.succeed();
    }

    private static void reactorPortKeepsItsCable(GameTestHelper helper) {
        buildReactor(helper);
        portKeepsItsCable(helper, new BlockPos(3, 1, 2), Direction.EAST, new BlockPos(1, 0, 1), ModBlocks.REACTOR_CASING.get());
    }

    private static void acceleratorPortKeepsItsCable(GameTestHelper helper) {
        buildAccelerator(helper);
        portKeepsItsCable(helper, new BlockPos(0, 1, 2), Direction.UP, new BlockPos(0, 1, 0), ModBlocks.ACCELERATOR_SEGMENT.get());
    }

    private static void horizonPortKeepsItsCable(GameTestHelper helper) {
        buildHorizon(helper);
        portKeepsItsCable(helper, new BlockPos(1, 1, 4), Direction.WEST, new BlockPos(1, 1, 1), ModBlocks.CONTAINMENT_FRAME.get());
    }

    /**
     * A cable on an idle multiblock's port joins once the multiblock forms (as after loading a world), and joins again
     * when it re-forms, although the cable was updated while it was broken.
     */
    private static void portKeepsItsCable(GameTestHelper helper, BlockPos port, Direction side, BlockPos part, Block partBlock) {
        BlockPos cable = port.relative(side);
        Direction toPort = side.getOpposite();
        int wait = FusionReactorBlockEntity.FORM_CHECK_INTERVAL + 2;
        placeConduit(helper, cable, ModBlocks.ENERGY_CABLE.get());
        helper.runAfterDelay(wait, () -> {
            assertConnection(helper, cable, toPort, CableConnection.MACHINE);
            helper.setBlock(part, Blocks.AIR);
            helper.runAfterDelay(wait, () -> {
                placeConduit(helper, cable, ModBlocks.ENERGY_CABLE.get());
                assertConnection(helper, cable, toPort, CableConnection.NONE);
                helper.setBlock(part, partBlock);
                helper.runAfterDelay(wait, () -> {
                    assertConnection(helper, cable, toPort, CableConnection.MACHINE);
                    helper.succeed();
                });
            });
        });
    }

    /** An Output port only gives FE and tritium; switched to Input it only takes pellets and plasma. */
    private static void reactorPortIsInputOrOutput(GameTestHelper helper) {
        FusionReactorBlockEntity reactor = buildReactor(helper);
        BlockPos pos = new BlockPos(3, 1, 2);
        ReactorPortBlockEntity port = helper.getBlockEntity(pos, ReactorPortBlockEntity.class);
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(reactor.isFormed(), "The reactor didn't form");
            for (Direction side : Direction.values()) {
                helper.assertTrue(port.getEnergyHandler(side) != null, "Output port gives no FE on " + side);
                helper.assertTrue(port.getItemHandler(side) == null, "Output port takes pellets on " + side);
            }
            AcceleratorPortBlock.toggle(helper.getLevel(), helper.absolutePos(pos));
            for (Direction side : Direction.values()) {
                helper.assertTrue(port.getEnergyHandler(side) == null, "Input port gives FE on " + side);
                helper.assertTrue(port.getItemHandler(side) != null, "Input port takes no pellets on " + side);
            }
            helper.succeed();
        });
    }

    /**
     * Ports saved with a mode per face (up to 0.16.0): one with a battery on an Output face becomes Output, one with
     * nothing on its Output face becomes Input.
     */
    private static void oldReactorPortsConvert(GameTestHelper helper) {
        BlockPos output = new BlockPos(1, 1, 1);
        BlockPos input = new BlockPos(1, 1, 3);
        helper.setBlock(output.east(), ModBlocks.ENERGY_BATTERY.get());
        helper.setBlock(input.east(), ModBlocks.ENERGY_BATTERY.get());
        MachineControls oldModes = new MachineControls(MachineControls.outputBelow(), () -> {});
        placeOldPort(helper, input, oldModes);
        oldModes.setSide(RelativeSide.LEFT, SideMode.OUTPUT); // facing north, left is east
        placeOldPort(helper, output, oldModes);
        helper.runAfterDelay(2, () -> {
            helper.assertTrue(helper.getBlockState(output).getValue(AcceleratorPortBlock.OUTPUT), "The port feeding a battery should be Output");
            helper.assertTrue(!helper.getBlockState(input).getValue(AcceleratorPortBlock.OUTPUT), "The port with nothing to feed should be Input");
            helper.succeed();
        });
    }

    private static void placeOldPort(GameTestHelper helper, BlockPos pos, MachineControls modes) {
        helper.setBlock(pos, ModBlocks.REACTOR_PORT.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        CompoundTag tag = new CompoundTag();
        tag.putInt("side_config", modes.packSides());
        helper.getBlockEntity(pos, ReactorPortBlockEntity.class).loadWithComponents(
                TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), tag));
    }

    /**
     * The 7x7x7 forms only with its inside empty; 1,000 mB antimatter ignites it; a stack of cobblestone dropped into
     * the field is eaten (64 mass) and burned into FE, which the Output port pushes into a battery.
     */
    private static void horizonReactorEatsItemsForFe(GameTestHelper helper) {
        var reactor = buildHorizon(helper);
        BlockPos inside = new BlockPos(3, 3, 3);
        helper.setBlock(inside, Blocks.STONE);
        helper.setBlock(new BlockPos(0, 1, 4), ModBlocks.ANTIMATTER_ENERGY_BATTERY.get());
        EnergyBatteryBlockEntity battery = helper.getBlockEntity(new BlockPos(0, 1, 4), EnergyBatteryBlockEntity.class);
        int wait = EventHorizonReactorBlockEntity.FORM_CHECK_INTERVAL + 2;
        helper.runAfterDelay(wait, () -> {
            helper.assertTrue(!reactor.isFormed(), "It formed with a block inside");
            helper.setBlock(inside, Blocks.AIR);
            reactor.getAntimatter().fill(FluidResource.of(ModFluids.ANTIMATTER.get()), EventHorizonReactorBlockEntity.IGNITION_ANTIMATTER.get());
            helper.runAfterDelay(wait, () -> {
                helper.assertTrue(reactor.isFormed() && reactor.isIgnited(), "It should have formed and ignited (" + reactor.getStatus() + ")");
                helper.assertTrue(reactor.getAntimatter().getAmount() == 0, "Ignition should use the antimatter");
                helper.spawnItem(Items.COBBLESTONE, new Vec3(4.5, 4.5, 4.5)).getItem().setCount(64);
                helper.succeedWhen(() -> {
                    helper.assertTrue(helper.getLevel().getEntitiesOfClass(ItemEntity.class, reactor.getField()).isEmpty(), "The cobblestone wasn't eaten");
                    helper.assertTrue(battery.getEnergy() >= 64L * EventHorizonReactorBlockEntity.ENERGY_PER_MASS.get() - 1,
                            "Expected 64 mass worth of FE in the battery, has " + battery.getEnergy() + " (mass left " + reactor.getMass() + ")");
                    helper.assertTrue(helper.getBlockState(new BlockPos(1, 1, 1)).getValue(MachineBlock.LIT), "The frame should glow");
                });
            });
        });
    }

    /** Anything alive that walks into a running reactor's field dies - a pig, and a player in creative mode. */
    private static void horizonFieldKillsEvenCreative(GameTestHelper helper) {
        var reactor = buildHorizon(helper);
        reactor.getAntimatter().fill(FluidResource.of(ModFluids.ANTIMATTER.get()), EventHorizonReactorBlockEntity.IGNITION_ANTIMATTER.get());
        helper.runAfterDelay(EventHorizonReactorBlockEntity.FORM_CHECK_INTERVAL + 2, () -> {
            helper.assertTrue(reactor.isIgnited(), "It should have ignited (" + reactor.getStatus() + ")");
            var pig = helper.spawn(EntityType.PIG, new Vec3(4.5, 3.0, 4.5));
            ServerPlayer player = helper.makeMockServerPlayerInLevel();
            player.setGameMode(GameType.CREATIVE);
            Vec3 centre = helper.absoluteVec(new Vec3(3.5, 3.0, 3.5));
            player.teleportTo(centre.x, centre.y, centre.z);
            helper.succeedWhen(() -> {
                helper.assertTrue(!pig.isAlive(), "The pig survived the field");
                helper.assertTrue(player.isDeadOrDying(), "The creative player survived the field");
            });
        });
    }

    /**
     * Switched off by redstone, a reactor with antimatter doesn't ignite and a pig inside lives; switched on it ignites
     * and the pig dies, but a spectator in the field is left alone; off again, the black hole goes dormant (still there,
     * dark, harmless).
     */
    private static void horizonRedstoneOffIsSafe(GameTestHelper helper) {
        var reactor = buildHorizon(helper);
        int ignition = EventHorizonReactorBlockEntity.IGNITION_ANTIMATTER.get();
        reactor.getControls().setRedstone(RedstoneMode.HIGH); // no signal: off
        reactor.getAntimatter().fill(FluidResource.of(ModFluids.ANTIMATTER.get()), ignition);
        var pig = helper.spawn(EntityType.PIG, new Vec3(4.5, 4.0, 4.5));
        pig.setNoAi(true);
        pig.setNoGravity(true); // stays in the field (the bottom layer it would fall to is outside it)
        int wait = EventHorizonReactorBlockEntity.FORM_CHECK_INTERVAL + 2;
        helper.runAfterDelay(wait, () -> {
            helper.assertTrue(reactor.isFormed() && !reactor.isIgnited(), "Switched off, it ignited anyway (" + reactor.getStatus() + ")");
            helper.assertTrue(reactor.getAntimatter().getAmount() == ignition, "Switched off, it used the antimatter");
            helper.assertTrue(pig.isAlive(), "Switched off, the field killed the pig");
            ServerPlayer spectator = helper.makeMockServerPlayerInLevel();
            spectator.setGameMode(GameType.SPECTATOR);
            Vec3 centre = helper.absoluteVec(new Vec3(3.5, 3.0, 3.5));
            spectator.teleportTo(centre.x, centre.y, centre.z);
            reactor.getControls().setRedstone(RedstoneMode.IGNORE);
            helper.runAfterDelay(10, () -> {
                helper.assertTrue(reactor.isActive(), "Switched on, it should have ignited (" + reactor.getStatus() + ")");
                helper.assertTrue(!pig.isAlive(), "The pig survived the field");
                helper.assertTrue(spectator.isAlive() && !spectator.isDeadOrDying(), "The field killed a spectator");
                reactor.getControls().setRedstone(RedstoneMode.HIGH);
                helper.runAfterDelay(2, () -> {
                    helper.assertTrue(reactor.isIgnited() && !reactor.isActive(), "Off again, the black hole should be dormant");
                    helper.assertTrue(!helper.getBlockState(new BlockPos(1, 1, 1)).getValue(MachineBlock.LIT), "A dormant reactor's frame should be dark");
                    helper.succeed();
                });
            });
        });
    }

    /**
     * Advancements from machine moments: a player standing outside the cage gets "Event Horizon" when the black hole
     * ignites; a creative player who walks into the field gets the hidden "Spaghettified" (and dies).
     */
    private static void horizonAdvancements(GameTestHelper helper) {
        var reactor = buildHorizon(helper);
        ServerPlayer watcher = helper.makeMockServerPlayerInLevel();
        Vec3 outside = helper.absoluteVec(new Vec3(8.5, 1.0, 8.5));
        watcher.teleportTo(outside.x, outside.y, outside.z);
        reactor.getAntimatter().fill(FluidResource.of(ModFluids.ANTIMATTER.get()), EventHorizonReactorBlockEntity.IGNITION_ANTIMATTER.get());
        helper.runAfterDelay(EventHorizonReactorBlockEntity.FORM_CHECK_INTERVAL + 2, () -> {
            helper.assertTrue(reactor.isActive(), "It should have ignited (" + reactor.getStatus() + ")");
            helper.assertTrue(advancementDone(helper, watcher, "event_horizon"), "The player nearby didn't get Event Horizon");
            helper.assertTrue(!advancementDone(helper, watcher, "spaghettified"), "Spaghettified without going in");
            ServerPlayer diver = helper.makeMockServerPlayerInLevel();
            diver.setGameMode(GameType.CREATIVE);
            Vec3 centre = helper.absoluteVec(new Vec3(3.5, 3.0, 3.5));
            diver.teleportTo(centre.x, centre.y, centre.z);
            helper.succeedWhen(() -> helper.assertTrue(advancementDone(helper, diver, "spaghettified"),
                    "Walking into the field didn't give Spaghettified"));
        });
    }

    private static boolean advancementDone(GameTestHelper helper, ServerPlayer player, String name) {
        var holder = helper.getLevel().getServer().getAdvancements().get(ComminutionCraft.id("main/" + name));
        helper.assertTrue(holder != null, "No advancement main/" + name);
        return player.getAdvancements().getOrStartProgress(holder).isDone();
    }

    /**
     * A Singularity Processor next to an unlit Event Horizon Reactor waits; once the reactor ignites (its black hole is
     * within range), 2 raw iron become 10 iron ingots (by-products are random, so they're not checked).
     */
    private static void horizonProcessorNeedsBlackHole(GameTestHelper helper) {
        var reactor = buildHorizon(helper);
        BlockPos pos = new BlockPos(8, 1, 8);
        helper.setBlock(pos, ModBlocks.SINGULARITY_PROCESSOR.get());
        var processor = helper.getBlockEntity(pos, SingularityProcessorBlockEntity.class);
        ((MachineEnergyStorage) processor.getEnergyHandler()).set(MachineConfig.SINGULARITY_PROCESSOR_ENERGY_CAPACITY.get());
        processor.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON, 2));
        int time = SingularityProcessorBlockEntity.PROCESS_TIME.get();
        helper.runAfterDelay(time + 25, () -> {
            helper.assertTrue(processor.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT).isEmpty(), "It worked without a black hole nearby");
            reactor.getAntimatter().fill(FluidResource.of(ModFluids.ANTIMATTER.get()), EventHorizonReactorBlockEntity.IGNITION_ANTIMATTER.get());
            helper.succeedWhen(() -> {
                ItemStack output = processor.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
                helper.assertTrue(output.is(Items.IRON_INGOT) && output.getCount() == 10,
                        "Expected 10 iron ingots, got " + output + " (near hole: " + processor.isNearHole() + ")");
            });
        });
    }

    // ---- Helpers ----

    /**
     * Builds a 7x7x7 Event Horizon Reactor at x/y/z 1-7 (on the 9x10x9 floor): Containment Frame on every edge, the
     * controller in the middle of the south bottom edge facing south, an Input port in the east bottom edge and an
     * Output port in the west bottom edge. Its middle is (4, 4, 4).
     */
    private static EventHorizonReactorBlockEntity buildHorizon(GameTestHelper helper) {
        for (int x = 1; x <= 7; x++) {
            for (int y = 1; y <= 7; y++) {
                for (int z = 1; z <= 7; z++) {
                    int outer = (x == 1 || x == 7 ? 1 : 0) + (y == 1 || y == 7 ? 1 : 0) + (z == 1 || z == 7 ? 1 : 0);
                    if (outer >= 2) {
                        helper.setBlock(new BlockPos(x, y, z), ModBlocks.CONTAINMENT_FRAME.get());
                    }
                }
            }
        }
        BlockPos controller = new BlockPos(4, 1, 7);
        helper.setBlock(controller, ModBlocks.HORIZON_CONTROLLER.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.SOUTH));
        helper.setBlock(new BlockPos(7, 1, 4), ModBlocks.HORIZON_PORT.get());
        helper.setBlock(new BlockPos(1, 1, 4), ModBlocks.HORIZON_PORT.get().defaultBlockState()
                .setValue(AcceleratorPortBlock.OUTPUT, true));
        return helper.getBlockEntity(controller, EventHorizonReactorBlockEntity.class);
    }

    /**
     * Builds a 5x5 Particle Accelerator ring at x 0-4, y 1, z 0-4: segments, the controller in the middle of the south
     * side (facing south) and an Input port in the middle of the west side.
     */
    private static ParticleAcceleratorBlockEntity buildAccelerator(GameTestHelper helper) {
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++) {
                if (x == 0 || x == 4 || z == 0 || z == 4) {
                    helper.setBlock(new BlockPos(x, 1, z), ModBlocks.ACCELERATOR_SEGMENT.get());
                }
            }
        }
        BlockPos controller = new BlockPos(2, 1, 4);
        helper.setBlock(controller, ModBlocks.ACCELERATOR_CONTROLLER.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.SOUTH));
        helper.setBlock(new BlockPos(0, 1, 2), ModBlocks.ACCELERATOR_PORT.get());
        return helper.getBlockEntity(controller, ParticleAcceleratorBlockEntity.class);
    }

    /**
     * Builds a 3x3x3 Fusion Reactor at x 1-3, y 0-2, z 1-3 (it replaces part of the floor): casing frame, glass in
     * the face centres, the controller in the south face's centre (facing south) and an Output port in the east
     * face's centre.
     */
    private static FusionReactorBlockEntity buildReactor(GameTestHelper helper) {
        BlockPos core = new BlockPos(2, 1, 2);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos p = core.offset(dx, dy, dz);
                    int centred = (dx == 0 ? 1 : 0) + (dy == 0 ? 1 : 0) + (dz == 0 ? 1 : 0);
                    if (centred == 3) {
                        helper.setBlock(p, Blocks.AIR);
                    } else {
                        helper.setBlock(p, centred == 2 ? ModBlocks.REACTOR_GLASS.get() : ModBlocks.REACTOR_CASING.get());
                    }
                }
            }
        }
        BlockPos controllerPos = core.south();
        helper.setBlock(controllerPos, ModBlocks.REACTOR_CONTROLLER.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.SOUTH));
        helper.setBlock(core.east(), ModBlocks.REACTOR_PORT.get().defaultBlockState().setValue(AcceleratorPortBlock.OUTPUT, true));
        return helper.getBlockEntity(controllerPos, FusionReactorBlockEntity.class);
    }

    private static PlasmaMachineBlockEntity placeAssembler(GameTestHelper helper, BlockPos pos, ItemStack input) {
        helper.setBlock(pos, ModBlocks.CIRCUIT_ASSEMBLER.get());
        PlasmaMachineBlockEntity machine = helper.getBlockEntity(pos, PlasmaMachineBlockEntity.class);
        ((MachineEnergyStorage) machine.getEnergyHandler()).set(ElectricMachineBlockEntity.TIER3_ENERGY_CAPACITY.get());
        machine.getTank().fill(FluidResource.of(ModFluids.PLASMA.get()), 200);
        machine.setItem(ElectricMachineBlockEntity.SLOT_INPUT, input);
        return machine;
    }

    private static int insertCommitted(EnergyHandler handler, int amount) {
        try (Transaction transaction = Transaction.openRoot()) {
            int inserted = handler.insert(amount, transaction);
            transaction.commit();
            return inserted;
        }
    }

    /** A water source block walled in with stone, so it can't flow (blocks already around it stay). */
    private static void placeContainedWater(GameTestHelper helper, BlockPos pos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (helper.getBlockState(pos.relative(direction)).isAir()) {
                helper.setBlock(pos.relative(direction), Blocks.STONE);
            }
        }
        helper.setBlock(pos, Blocks.WATER);
    }

    /** An Atmospheric Water Generator facing north, optionally with an Air Filter. */
    private static AtmosphericWaterGeneratorBlockEntity placeWaterGenerator(GameTestHelper helper, BlockPos pos, boolean filter) {
        helper.setBlock(pos, ModBlocks.ATMOSPHERIC_WATER_GENERATOR.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        AtmosphericWaterGeneratorBlockEntity generator = helper.getBlockEntity(pos, AtmosphericWaterGeneratorBlockEntity.class);
        if (filter) {
            generator.setItem(AtmosphericWaterGeneratorBlockEntity.SLOT_FILTER, new ItemStack(ModItems.AIR_FILTER.get()));
        }
        return generator;
    }

    /** Places a cable or pipe and lets it work out its connections like a placed one (setBlock skips placement logic). */
    private static void placeConduit(GameTestHelper helper, BlockPos pos, ConduitBlock conduit) {
        helper.setBlock(pos, conduit.defaultBlockState());
        BlockPos absolute = helper.absolutePos(pos);
        BlockState updated = conduit.defaultBlockState();
        for (Direction direction : Direction.values()) {
            updated = updated.setValue(ConduitBlock.CONNECTIONS.get(direction),
                    conduit.connectionTo(helper.getLevel(), absolute, direction, CableConnection.NONE));
        }
        helper.setBlock(pos, updated);
    }

    private static void fillWithStone(GameTestHelper helper) {
        for (int x = 0; x < 5; x++) {
            for (int y = 1; y < 3; y++) {
                for (int z = 0; z < 5; z++) {
                    helper.setBlock(new BlockPos(x, y, z), Blocks.STONE);
                }
            }
        }
    }

    /** Runs the real, datagen'd volcanic basalt crust feature at a position in the test. */
    private static boolean placeCrust(GameTestHelper helper, BlockPos pos) {
        ConfiguredFeature<?, ?> crust = helper.getLevel().registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE)
                .getOrThrow(ModWorldGen.VOLCANIC_BASALT_CRUST).value();
        return crust.place(helper.getLevel(), helper.getLevel().getChunkSource().getGenerator(),
                helper.getLevel().getRandom(), helper.absolutePos(pos));
    }

    /** A generator at {@code from}, cables between, and an Electric Smelter at {@code to} (same row). */
    private static void buildLine(GameTestHelper helper, BlockPos from, BlockPos to) {
        helper.setBlock(from, ModBlocks.ELECTRIC_GENERATOR.get());
        helper.setBlock(to, ModBlocks.ELECTRIC_SMELTER.get());
        for (int x = from.getX() + 1; x < to.getX(); x++) {
            placeConduit(helper, new BlockPos(x, from.getY(), from.getZ()), ModBlocks.ENERGY_CABLE.get());
        }
    }

    private static void useWrench(GameTestHelper helper, Player player, ItemStack wrench, BlockPos pos, Vec3 offsetFromCentre, Direction face) {
        player.setItemInHand(InteractionHand.MAIN_HAND, wrench);
        BlockPos absolute = helper.absolutePos(pos);
        Vec3 hit = Vec3.atCenterOf(absolute).add(offsetFromCentre);
        wrench.onItemUseFirst(new UseOnContext(helper.getLevel(), player, InteractionHand.MAIN_HAND, wrench,
                new BlockHitResult(hit, face, absolute, false)));
    }

    /** An item entity of this item lying around the given test position, or EMPTY. */
    private static ItemStack droppedItem(GameTestHelper helper, BlockPos pos, Item item) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(pos)).inflate(1)).stream()
                .map(ItemEntity::getItem)
                .filter(stack -> stack.is(item))
                .findFirst().orElse(ItemStack.EMPTY);
    }

    private static void assertConnection(GameTestHelper helper, BlockPos cable, Direction side, CableConnection expected) {
        CableConnection actual = helper.getLevel().getBlockState(helper.absolutePos(cable)).getValue(EnergyCableBlock.CONNECTIONS.get(side));
        helper.assertTrue(actual == expected, "Cable at " + cable + " " + side + " is " + actual + ", expected " + expected);
    }

    private ModGameTests() {}

    /**
     * The Energy tab's numbers: FE used per tick with upgrades and every working lane counted, 0 while idle, and the FE
     * stored.
     */
    private static void energyTabShowsUsage(GameTestHelper helper) {
        BlockPos fastPos = new BlockPos(0, 1, 2);
        BlockPos factoryPos = new BlockPos(1, 1, 2);
        BlockPos idlePos = new BlockPos(2, 1, 2);
        BlockPos electrolyserPos = new BlockPos(3, 1, 2);
        helper.setBlock(fastPos, ModBlocks.PLASMA_GRANULATOR.get());
        helper.setBlock(factoryPos, ModBlocks.PLASMA_GRANULATING_FACTORY.get());
        helper.setBlock(idlePos, ModBlocks.PLASMA_GRANULATOR.get());
        helper.setBlock(electrolyserPos, ModBlocks.ELECTROLYSER.get());
        ElectricMachineBlockEntity fast = helper.getBlockEntity(fastPos, ElectricMachineBlockEntity.class);
        ElectricMachineBlockEntity factory = helper.getBlockEntity(factoryPos, ElectricMachineBlockEntity.class);
        ElectricMachineBlockEntity idle = helper.getBlockEntity(idlePos, ElectricMachineBlockEntity.class);
        FluidMachineBlockEntity electrolyser = helper.getBlockEntity(electrolyserPos, FluidMachineBlockEntity.class);
        for (ElectricMachineBlockEntity machine : List.of(fast, factory, idle)) {
            ((MachineEnergyStorage) machine.getEnergyHandler()).set(40_000);
        }
        fast.getUpgrades().setItem(0, new ItemStack(ModItems.SPEED_UPGRADE.get(), 4)); // 3x speed at 2x FE per operation
        fast.setItem(fast.inputSlot(0), new ItemStack(Items.RAW_IRON, 16));
        for (int lane = 0; lane < factory.lanes(); lane++) {
            factory.setItem(factory.inputSlot(lane), new ItemStack(Items.RAW_IRON, 16));
        }
        electrolyser.setEnergy(10_000);
        electrolyser.getTanks().get(ElectrolyserBlockEntity.TANK_WATER).fill(FluidResource.of(Fluids.WATER), 1_000);
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        helper.runAfterDelay(5, () -> {
            int perTick = MachineConfig.PLASMA_GRANULATOR_ENERGY_PER_TICK.get();
            assertUsage(helper, fast, player, 6 * perTick);
            assertUsage(helper, factory, player, factory.lanes() * perTick);
            assertUsage(helper, idle, player, 0);
            assertUsage(helper, electrolyser, player, ElectrolyserBlockEntity.MAX_HYDROGEN_PER_TICK.get() * ElectrolyserBlockEntity.ENERGY_PER_HYDROGEN.get());
            helper.assertTrue(((ControllableMenu) idle.createMenu(0, player.getInventory(), player)).getEnergy() == 40_000,
                    "The idle granulator's tab should say 40,000 FE stored");
            helper.succeed();
        });
    }

    private static void assertUsage(GameTestHelper helper, MenuProvider machine, Player player, int expected) {
        int usage = ((ControllableMenu) machine.createMenu(0, player.getInventory(), player)).getEnergyUsage();
        helper.assertTrue(usage == expected, machine.getDisplayName().getString() + " shows " + usage + " FE/t instead of " + expected);
    }

    /**
     * The fluid machines send which upgrades they take to the GUI (owner, 2026-12-01: the Isotope Separator's panel said
     * Speed and Energy were "Not used here" and had no Liquid row, because the mask was never filled in): the separator
     * takes Liquid (water), the breeder Gas (deuterium), both Speed and Energy.
     */
    private static void fluidMachinesSendTheirUpgrades(GameTestHelper helper) {
        BlockPos separatorPos = new BlockPos(1, 1, 2);
        BlockPos breederPos = new BlockPos(3, 1, 2);
        helper.setBlock(separatorPos, ModBlocks.ISOTOPE_SEPARATOR.get());
        helper.setBlock(breederPos, ModBlocks.TRITIUM_BREEDER.get());
        MachineUpgrades separator = MachineUpgrades.client(() -> helper.getBlockEntity(separatorPos, FluidMachineBlockEntity.class).menuData().get(FluidMachineBlockEntity.DATA_UPGRADES));
        MachineUpgrades breeder = MachineUpgrades.client(() -> helper.getBlockEntity(breederPos, FluidMachineBlockEntity.class).menuData().get(FluidMachineBlockEntity.DATA_UPGRADES));
        helper.assertTrue(separator.allows(UpgradeType.SPEED) && separator.allows(UpgradeType.ENERGY)
                && separator.allows(UpgradeType.LIQUID) && !separator.allows(UpgradeType.GAS),
                "The separator's GUI should offer Speed, Energy and Liquid, mask " + separator.allowedMask());
        helper.assertTrue(breeder.allows(UpgradeType.SPEED) && breeder.allows(UpgradeType.ENERGY)
                && breeder.allows(UpgradeType.GAS) && !breeder.allows(UpgradeType.LIQUID),
                "The breeder's GUI should offer Speed, Energy and Gas, mask " + breeder.allowedMask());
        helper.succeed();
    }
}
