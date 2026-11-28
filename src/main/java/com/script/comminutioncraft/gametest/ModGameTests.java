package com.script.comminutioncraft.gametest;

import com.mojang.authlib.GameProfile;
import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.cable.CableConnection;
import com.script.comminutioncraft.common.cable.ConduitBlock;
import com.script.comminutioncraft.common.cable.EnergyCableBlock;
import com.script.comminutioncraft.common.config.MachineConfig;
import com.script.comminutioncraft.common.data.ProcessedMetal;
import com.script.comminutioncraft.common.energy.MachineEnergyStorage;
import com.script.comminutioncraft.common.item.WrenchItem;
import com.script.comminutioncraft.common.item.WrenchMode;
import com.script.comminutioncraft.common.machine.ElectricGeneratorBlockEntity;
import com.script.comminutioncraft.common.machine.ElectricMachineBlockEntity;
import com.script.comminutioncraft.common.machine.ElectricSmelterBlockEntity;
import com.script.comminutioncraft.common.machine.EnergyBatteryBlock;
import com.script.comminutioncraft.common.machine.EnergyBatteryBlockEntity;
import com.script.comminutioncraft.common.machine.FuelMachineBlockEntity;
import com.script.comminutioncraft.common.machine.MachineBlock;
import com.script.comminutioncraft.common.machine.control.ControllableMenu;
import com.script.comminutioncraft.common.machine.control.MachineControls;
import com.script.comminutioncraft.common.machine.control.RedstoneMode;
import com.script.comminutioncraft.common.machine.control.RelativeSide;
import com.script.comminutioncraft.common.machine.control.SideMode;
import com.script.comminutioncraft.common.machine.upgrade.UpgradeType;
import com.script.comminutioncraft.common.recipe.TagResult;
import com.script.comminutioncraft.common.recipe.TagSmeltingRecipe;
import com.script.comminutioncraft.common.registry.ModBlocks;
import com.script.comminutioncraft.common.registry.ModDataComponents;
import com.script.comminutioncraft.common.registry.ModItems;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Server-side checks. Run with {@code gradlew runGameTestServer} (or {@code /test runall} in a dev client). Every test
 * builds on a 5x3x5 stone floor (data/comminutioncraft/structure/gametest/floor_5x3x5.nbt, made by
 * tools/gen_test_structure.py); blocks go at y = 1 along z = 2.
 * <p>1.21.1 finds tests by annotation ({@code @GameTestHolder}); 26.1 registers them as TEST_FUNCTIONS.
 * <p>PORT: the tests of later stages come back with them (from {@code port/java/.../gametest/ModGameTests.java});
 * here are tiers 1-2, cables, the wrench, side config, redstone, the battery and upgrades on an electric machine.
 */
@GameTestHolder(ComminutionCraft.MODID)
@PrefixGameTestTemplate(false)
public final class ModGameTests {
    private static final String FLOOR = "gametest/floor_5x3x5";
    private static final int TIMEOUT = 400;

    // ---- Tests ----

    /** Generator -> 3 cables -> Electric Smelter: raw iron comes out as an ingot, and the cable arms show the right connections. */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void generatorPowersMachineThroughCable(GameTestHelper helper) {
        BlockPos generator = new BlockPos(0, 1, 2);
        BlockPos smelter = new BlockPos(4, 1, 2);
        buildLine(helper, generator, smelter);

        assertConnection(helper, new BlockPos(1, 1, 2), Direction.WEST, CableConnection.MACHINE);
        assertConnection(helper, new BlockPos(1, 1, 2), Direction.EAST, CableConnection.CABLE);
        assertConnection(helper, new BlockPos(3, 1, 2), Direction.EAST, CableConnection.MACHINE);
        assertConnection(helper, new BlockPos(2, 1, 2), Direction.UP, CableConnection.NONE);

        be(helper, generator, ElectricGeneratorBlockEntity.class).setItem(0, new ItemStack(Items.COAL, 2));
        be(helper, smelter, ElectricMachineBlockEntity.class).setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON));
        helper.succeedWhen(() -> {
            ItemStack output = be(helper, smelter, ElectricMachineBlockEntity.class).getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(output.is(Items.IRON_INGOT), "Smelter hasn't produced an iron ingot yet");
        });
    }

    /** Generator right next to an Electric Granulator (no cable): raw copper -> 2 granulated copper. */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void generatorPowersAdjacentGranulator(GameTestHelper helper) {
        BlockPos generator = new BlockPos(1, 1, 2);
        BlockPos granulator = new BlockPos(2, 1, 2);
        helper.setBlock(generator, ModBlocks.ELECTRIC_GENERATOR.get());
        helper.setBlock(granulator, ModBlocks.ELECTRIC_GRANULATOR.get());
        be(helper, generator, ElectricGeneratorBlockEntity.class).setItem(0, new ItemStack(Items.COAL));
        be(helper, granulator, ElectricMachineBlockEntity.class).setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_COPPER));
        helper.succeedWhen(() -> {
            ItemStack output = be(helper, granulator, ElectricMachineBlockEntity.class).getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(output.is(ModItems.GRANULATED_COPPER.get()) && output.getCount() == 2,
                    "Granulator hasn't produced 2 granulated copper yet (has " + output + ")");
        });
    }

    /**
     * Cutting the middle cable's east arm with the wrench (Cable mode, clicking that arm) stops power reaching
     * the smelter; clicking the far side of the cut restores it and the smelter starts working.
     */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void wrenchCutsAndRestoresCable(GameTestHelper helper) {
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

        be(helper, generator, ElectricGeneratorBlockEntity.class).setItem(0, new ItemStack(Items.COAL, 2));
        be(helper, smelter, ElectricMachineBlockEntity.class).setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON));

        helper.runAfterDelay(60, () -> {
            int energy = be(helper, smelter, ElectricMachineBlockEntity.class).getEnergyHandler().getEnergyStored();
            helper.assertTrue(energy == 0, "Power got through a cut cable (smelter has " + energy + " FE)");

            // Click the other cable's west arm, i.e. the far end of the cut: that restores it too.
            useWrench(helper, player, wrench, next, new Vec3(-0.4, 0, 0), Direction.WEST);
            assertConnection(helper, middle, Direction.EAST, CableConnection.CABLE);
            assertConnection(helper, next, Direction.WEST, CableConnection.CABLE);

            helper.succeedWhen(() -> {
                ItemStack output = be(helper, smelter, ElectricMachineBlockEntity.class).getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
                helper.assertTrue(output.is(Items.IRON_INGOT), "Smelter hasn't produced an iron ingot after restoring the cable");
            });
        });
    }

    /** Rotate mode turns a machine clockwise. */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void wrenchRotatesMachine(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ELECTRIC_GRANULATOR.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        useWrench(helper, player, new ItemStack(ModItems.WRENCH.get()), pos, new Vec3(0, 0.5, 0), Direction.UP);
        Direction facing = helper.getBlockState(pos).getValue(MachineBlock.FACING);
        helper.assertTrue(facing == Direction.EAST, "Expected the machine to face east after one turn, but it faces " + facing);
        helper.succeed();
    }

    /**
     * Tag-result smelting (used for other mods' metals) gives the tag's item. Tested with c:ingots/iron, since
     * modded metals don't exist in the test world. Also checks those metals correctly report themselves unavailable.
     */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void tagSmeltingGivesTagItem(GameTestHelper helper) {
        TagSmeltingRecipe recipe = new TagSmeltingRecipe("", CookingBookCategory.MISC,
                Ingredient.of(ModItems.GRANULATED_IRON.get()), new TagResult(ProcessedMetal.commonItemTag("ingots/iron"), 2), 0.7F, 200);
        ItemStack result = recipe.assemble(new SingleRecipeInput(new ItemStack(ModItems.GRANULATED_IRON.get())), helper.getLevel().registryAccess());
        helper.assertTrue(result.is(Items.IRON_INGOT) && result.getCount() == 2, "Expected 2 iron ingots from c:ingots/iron, got " + result);
        helper.assertTrue(ProcessedMetal.ALL.stream().filter(ProcessedMetal::fromOtherMods).noneMatch(ProcessedMetal::isAvailable),
                "A modded metal reports itself available in a world without that mod");
        helper.succeed();
    }

    /** Redstone mode High: a fuelled Coal Smelter does nothing until it gets a signal, then smelts. */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void redstoneHighWaitsForSignal(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.COAL_SMELTER.get());
        FuelMachineBlockEntity smelter = be(helper, pos, FuelMachineBlockEntity.class);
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
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void sideConfigFollowsRotation(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ELECTRIC_SMELTER.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        ElectricMachineBlockEntity smelter = be(helper, pos, ElectricMachineBlockEntity.class);

        // Defaults: output below, input elsewhere.
        helper.assertTrue(Arrays.equals(smelter.getSlotsForFace(Direction.DOWN), new int[] {ElectricMachineBlockEntity.SLOT_OUTPUT}),
                "Bottom should give the output slot by default");

        // Facing north, the machine's left (as you look at its front) is east.
        smelter.getControls().setSide(RelativeSide.LEFT, SideMode.NONE);
        helper.assertTrue(smelter.getSlotsForFace(Direction.EAST).length == 0, "Left side set to None still exposes slots");
        helper.assertFalse(smelter.canPlaceItemThroughFace(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON), Direction.EAST),
                "Items can go in through a None side");

        // Turn it to face east: its left is now south, and east (now its front) is an input again.
        helper.setBlock(pos, helper.getBlockState(pos).setValue(MachineBlock.FACING, Direction.EAST));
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
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void wrenchConfigureCyclesFace(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ELECTRIC_GRANULATOR.get());
        ElectricMachineBlockEntity granulator = be(helper, pos, ElectricMachineBlockEntity.class);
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
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void batteryPassesPowerOn(GameTestHelper helper) {
        BlockPos generator = new BlockPos(1, 1, 2);
        BlockPos battery = new BlockPos(2, 1, 2);
        BlockPos granulator = new BlockPos(3, 1, 2);
        helper.setBlock(generator, ModBlocks.ELECTRIC_GENERATOR.get());
        helper.setBlock(battery, ModBlocks.ENERGY_BATTERY.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        helper.setBlock(granulator, ModBlocks.ELECTRIC_GRANULATOR.get());
        EnergyBatteryBlockEntity cell = be(helper, battery, EnergyBatteryBlockEntity.class);
        // Facing north, the battery's left is east (towards the granulator).
        cell.getControls().setSide(RelativeSide.LEFT, SideMode.OUTPUT);
        helper.assertTrue(cell.getEnergyHandler(Direction.WEST) != null, "The battery's input face has no FE capability");

        be(helper, generator, ElectricGeneratorBlockEntity.class).setItem(0, new ItemStack(Items.COAL));
        be(helper, granulator, ElectricMachineBlockEntity.class).setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_COPPER));
        helper.succeedWhen(() -> {
            ItemStack output = be(helper, granulator, ElectricMachineBlockEntity.class).getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(output.is(ModItems.GRANULATED_COPPER.get()) && output.getCount() == 2,
                    "Granulator hasn't produced 2 granulated copper through the battery yet (has " + output + ")");
        });
    }

    /** A half-charged, configured battery shows 3 cells; broken normally (not with the wrench) it drops a plain battery. */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void pickaxeDropForgetsSettings(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ENERGY_BATTERY.get());
        EnergyBatteryBlockEntity battery = be(helper, pos, EnergyBatteryBlockEntity.class);
        battery.setEnergy(EnergyBatteryBlockEntity.CAPACITY.get() / 2);
        battery.getControls().setSide(RelativeSide.TOP, SideMode.NONE);

        helper.runAfterDelay(2, () -> {
            int charge = helper.getBlockState(pos).getValue(EnergyBatteryBlock.CHARGE);
            helper.assertTrue(charge == 3, "A half-full battery should light 3 cells, but lights " + charge);
            helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
            ItemStack drop = droppedItem(helper, pos, ModItems.ENERGY_BATTERY.get());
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
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void wrenchPickupKeepsSettings(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 2);
        BlockPos granulatorPos = new BlockPos(3, 1, 2);
        int stored = 123_456;
        helper.setBlock(pos, ModBlocks.ENERGY_BATTERY.get());
        EnergyBatteryBlockEntity battery = be(helper, pos, EnergyBatteryBlockEntity.class);
        battery.setEnergy(stored);
        battery.getControls().setSide(RelativeSide.LEFT, SideMode.NONE);
        battery.getControls().setRedstone(RedstoneMode.HIGH);
        helper.setBlock(granulatorPos, ModBlocks.ELECTRIC_GRANULATOR.get());
        be(helper, granulatorPos, ElectricMachineBlockEntity.class).setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON, 5));

        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setShiftKeyDown(true);
        ItemStack wrench = WrenchItem.withMode(WrenchMode.CONFIGURE);
        useWrench(helper, player, wrench, pos, new Vec3(0, 0.5, 0), Direction.UP);
        useWrench(helper, player, wrench, granulatorPos, new Vec3(0, 0.5, 0), Direction.UP);

        helper.assertBlockNotPresent(ModBlocks.ENERGY_BATTERY.get(), pos);
        helper.assertBlockNotPresent(ModBlocks.ELECTRIC_GRANULATOR.get(), granulatorPos);
        ItemStack item = ItemStack.EMPTY;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(ModItems.ENERGY_BATTERY.get())) {
                item = stack;
            }
        }
        helper.assertFalse(item.isEmpty(), "The picked-up battery isn't in the player's inventory");
        ItemStack ore = droppedItem(helper, granulatorPos, Items.RAW_IRON);
        helper.assertTrue(ore.getCount() == 5, "The granulator's 5 raw iron should drop when it's picked up, found " + ore);

        helper.setBlock(pos, ModBlocks.ENERGY_BATTERY.get());
        EnergyBatteryBlockEntity placed = be(helper, pos, EnergyBatteryBlockEntity.class);
        placed.applyComponentsFromItemStack(item);
        helper.assertTrue(placed.getEnergy() == stored, "The placed battery has " + placed.getEnergy() + " FE, expected " + stored);
        helper.assertTrue(placed.getControls().side(RelativeSide.LEFT) == SideMode.NONE, "The placed battery lost its side config");
        helper.assertTrue(placed.getControls().redstone() == RedstoneMode.HIGH, "The placed battery lost its redstone mode");
        helper.succeed();
    }

    /** Changing the server config in a running world changes a cable's rate and a machine's process time at once. */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void configChangesApply(GameTestHelper helper) {
        var cableRate = MachineConfig.CABLES_ENERGY_CABLE;
        var smelterTime = MachineConfig.ELECTRIC_SMELTER_PROCESS_TIME;
        int oldRate = cableRate.get();
        int oldTime = smelterTime.get();
        try {
            cableRate.set(1_234);
            smelterTime.set(7);
            int rate = ModBlocks.ENERGY_CABLE.get().getTransferRate();
            helper.assertTrue(rate == 1_234, "The Energy Cable should carry the configured 1,234 FE/t, carries " + rate);
            helper.assertTrue(ElectricSmelterBlockEntity.PROCESS_TIME.get() == 7, "The Electric Smelter should take the configured 7 ticks");
        } finally {
            cableRate.set(oldRate);
            smelterTime.set(oldTime);
        }
        helper.succeed();
    }

    /**
     * Through the real right-click path (as a player clicking in game): the wrench configures the machine's face
     * instead of the machine opening its GUI.
     */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void wrenchActsBeforeMachineGui(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ELECTRIC_GRANULATOR.get());
        ServerPlayer player = serverPlayer(helper);
        ItemStack wrench = WrenchItem.withMode(WrenchMode.CONFIGURE);
        player.setItemInHand(InteractionHand.MAIN_HAND, wrench);
        BlockPos absolute = helper.absolutePos(pos);
        player.gameMode.useItemOn(player, helper.getLevel(), wrench, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absolute).add(0, 0.5, 0), Direction.UP, absolute, false));
        SideMode top = be(helper, pos, ElectricMachineBlockEntity.class).getControls().side(RelativeSide.TOP);
        helper.assertTrue(top == SideMode.OUTPUT, "Top should be Output after one Configure click, but is " + top);
        helper.assertTrue(player.containerMenu == player.inventoryMenu, "Right-clicking with the wrench opened the machine's GUI");
        helper.succeed();
    }

    /** Setting a battery face to None makes the cable beside it let go; setting it back reconnects. */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void sideChangeReconnectsCable(GameTestHelper helper) {
        BlockPos battery = new BlockPos(2, 1, 2);
        BlockPos cable = new BlockPos(3, 1, 2);
        helper.setBlock(battery, ModBlocks.ENERGY_BATTERY.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        placeConduit(helper, cable, ModBlocks.ENERGY_CABLE.get());
        assertConnection(helper, cable, Direction.WEST, CableConnection.MACHINE);

        EnergyBatteryBlockEntity cell = be(helper, battery, EnergyBatteryBlockEntity.class);
        // Facing north, the battery's left is east (towards the cable).
        cell.getControls().setSide(RelativeSide.LEFT, SideMode.NONE);
        assertConnection(helper, cable, Direction.WEST, CableConnection.NONE);
        cell.getControls().setSide(RelativeSide.LEFT, SideMode.INPUT);
        assertConnection(helper, cable, Direction.WEST, CableConnection.MACHINE);
        helper.succeed();
    }

    /**
     * An Energy Cable network carries at most its rate per tick, however it's asked: 600 + 600 in one tick moves 600 + 400;
     * a simulated insert uses none of it; the next tick it carries 600 again.
     */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void energyCableCapsPerTick(GameTestHelper helper) {
        BlockPos battery = new BlockPos(1, 1, 2);
        BlockPos cable = new BlockPos(2, 1, 2);
        // The battery takes up to 1,000 FE per insert, so only the cable limits what arrives.
        // PORT (stage 3): 26.1 uses the Plasma Energy Battery (8,000 per insert) here.
        helper.setBlock(battery, ModBlocks.ENERGY_BATTERY.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        placeConduit(helper, cable, ModBlocks.ENERGY_CABLE.get());
        assertConnection(helper, cable, Direction.WEST, CableConnection.MACHINE);
        IEnergyStorage handler = helper.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, helper.absolutePos(cable), Direction.EAST);
        helper.assertTrue(handler != null, "The energy cable has no FE capability");
        EnergyBatteryBlockEntity cell = be(helper, battery, EnergyBatteryBlockEntity.class);

        int simulated = handler.receiveEnergy(600, true);
        int first = handler.receiveEnergy(600, false);
        int second = handler.receiveEnergy(600, false);
        helper.assertTrue(simulated == 600 && first == 600 && second == 400,
                "Expected 600 (simulated), 600 then 400 FE this tick, got " + simulated + ", " + first + " then " + second);
        helper.assertTrue(cell.getEnergy() == EnergyCableBlock.ENERGY_CABLE_RATE.get(), "The battery should hold 1,000 FE, has " + cell.getEnergy());
        helper.runAfterDelay(1, () -> {
            int next = handler.receiveEnergy(600, false);
            helper.assertTrue(next == 600, "Next tick the cable should carry 600 FE again, carried " + next);
            helper.succeed();
        });
    }

    /** Three cables in a row: the middle one runs straight (no node), the ends and a T-junction show the node. */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void energyCableStraightOrNode(GameTestHelper helper) {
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

    /** 8 Speed upgrades finish a granulation well before a plain granulator; 8 Energy upgrades use far less FE and hold 5x. */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void upgradesSpeedAndEnergy(GameTestHelper helper) {
        BlockPos plainPos = new BlockPos(1, 1, 2);
        BlockPos fastPos = new BlockPos(2, 1, 2);
        BlockPos thriftyPos = new BlockPos(3, 1, 2);
        for (BlockPos pos : List.of(plainPos, fastPos, thriftyPos)) {
            helper.setBlock(pos, ModBlocks.ELECTRIC_GRANULATOR.get());
        }
        ElectricMachineBlockEntity plain = be(helper, plainPos, ElectricMachineBlockEntity.class);
        ElectricMachineBlockEntity fast = be(helper, fastPos, ElectricMachineBlockEntity.class);
        ElectricMachineBlockEntity thrifty = be(helper, thriftyPos, ElectricMachineBlockEntity.class);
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
        helper.assertTrue(thrifty.getEnergyHandler().getMaxEnergyStored() == 5 * ElectricMachineBlockEntity.ENERGY_CAPACITY.get(),
                "8 Energy upgrades should make the buffer 5x, it's " + thrifty.getEnergyHandler().getMaxEnergyStored());
        helper.runAfterDelay(25, () -> {
            helper.assertTrue(!fast.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT).isEmpty(), "8 Speed upgrades didn't finish in 25 ticks");
            helper.assertTrue(plain.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT).isEmpty(), "The plain granulator finished too soon");
            helper.succeedWhen(() -> {
                helper.assertTrue(!plain.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT).isEmpty()
                        && !thrifty.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT).isEmpty(), "Still granulating");
                long plainUsed = fe - plain.getEnergyHandler().getEnergyStored();
                long thriftyUsed = fe - thrifty.getEnergyHandler().getEnergyStored();
                helper.assertTrue(thriftyUsed * 3 < plainUsed, "8 Energy upgrades used " + thriftyUsed + " FE vs " + plainUsed + " without");
            });
        });
    }

    /** Shift-clicking upgrades from the inventory puts them only into their upgrade slot (8 max), never the input. */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void upgradesShiftClickOnlyIntoUpgradeSlots(GameTestHelper helper) {
        BlockPos smelterPos = new BlockPos(1, 1, 2);
        // PORT (stage 7): 26.1 checks an Electric Smelting Factory here too.
        helper.setBlock(smelterPos, ModBlocks.ELECTRIC_SMELTER.get());
        ServerPlayer player = serverPlayer(helper);
        player.setGameMode(GameType.SURVIVAL);
        ElectricMachineBlockEntity machine = be(helper, smelterPos, ElectricMachineBlockEntity.class);
        AbstractContainerMenu menu = machine.createMenu(0, player.getInventory(), player);
        int firstInventorySlot = ((ControllableMenu) menu).upgradeSlotStart() - 36; // the main inventory's first row
        player.getInventory().setItem(9, new ItemStack(ModItems.SPEED_UPGRADE.get(), 64));
        player.getInventory().setItem(10, new ItemStack(ModItems.LIQUID_UPGRADE.get(), 64));
        menu.clicked(firstInventorySlot, 0, ClickType.QUICK_MOVE, player);
        menu.clicked(firstInventorySlot + 1, 0, ClickType.QUICK_MOVE, player);
        helper.assertTrue(machine.getUpgrades().getItem(UpgradeType.SPEED.ordinal()).getCount() == UpgradeType.MAX,
                "8 Speed upgrades should go into the upgrade slot");
        helper.assertTrue(player.getInventory().getItem(9).getCount() == 64 - UpgradeType.MAX,
                "The other 56 should stay in the inventory, " + player.getInventory().getItem(9));
        helper.assertTrue(player.getInventory().getItem(10).getCount() == 64, "The smelter takes no Liquid upgrades");
        helper.assertTrue(machine.getItem(ElectricMachineBlockEntity.SLOT_INPUT).isEmpty(),
                "An upgrade went into the input: " + machine.getItem(ElectricMachineBlockEntity.SLOT_INPUT));
        helper.succeed();
    }

    /** 1 coal crafts 8 Tiny Coal, and each burns 200 ticks (one furnace item). */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void tinyCoalRecipeAndFuel(GameTestHelper helper) {
        var holder = helper.getLevel().getServer().getRecipeManager().byKey(ComminutionCraft.id("tiny_coal"));
        helper.assertTrue(holder.isPresent(), "The tiny coal recipe didn't load");
        CraftingInput input = CraftingInput.of(1, 1, List.of(new ItemStack(Items.COAL)));
        ItemStack result = ((CraftingRecipe) holder.get().value()).assemble(input, helper.getLevel().registryAccess());
        helper.assertTrue(result.is(ModItems.TINY_COAL.get()) && result.getCount() == 8, "1 coal should make 8 Tiny Coal, got " + result);
        int burn = new ItemStack(ModItems.TINY_COAL.get()).getBurnTime(RecipeType.SMELTING);
        helper.assertTrue(burn == 200, "Tiny Coal should burn 200 ticks (one furnace item), but burns " + burn);
        helper.succeed();
    }

    /**
     * Switched off by redstone, a smelter still pushes out what it has finished (but doesn't smelt) and a generator still
     * pushes its stored FE.
     * <p>PORT (stage 3): 26.1 also checks the Atmospheric Water Generator pushing water into a tank.
     */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void switchedOffMachinesStillOutput(GameTestHelper helper) {
        BlockPos smelterPos = new BlockPos(1, 1, 1);
        BlockPos chestPos = new BlockPos(1, 0, 1);
        helper.setBlock(chestPos, Blocks.CHEST);
        helper.setBlock(smelterPos, ModBlocks.ELECTRIC_SMELTER.get());
        ElectricMachineBlockEntity smelter = be(helper, smelterPos, ElectricMachineBlockEntity.class);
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
        ElectricGeneratorBlockEntity generator = be(helper, generatorPos, ElectricGeneratorBlockEntity.class);
        generator.getControls().setRedstone(RedstoneMode.HIGH);
        if (generator.getEnergyHandler() instanceof MachineEnergyStorage power) {
            power.set(10_000);
        }
        ElectricMachineBlockEntity granulator = be(helper, granulatorPos, ElectricMachineBlockEntity.class);

        helper.runAfterDelay(40, () -> {
            helper.assertTrue(smelter.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT).isEmpty(), "The switched-off smelter kept its ingots");
            // (1.21.1's assertContainerContains wants exactly one of the item)
            int ingots = be(helper, chestPos, ChestBlockEntity.class).countItem(Items.IRON_INGOT);
            helper.assertTrue(ingots == 5, "The chest below should hold the 5 ingots, has " + ingots);
            helper.assertTrue(smelter.getItem(ElectricMachineBlockEntity.SLOT_INPUT).is(Items.RAW_IRON),
                    "The switched-off smelter shouldn't smelt its raw iron");
            int got = granulator.getEnergyHandler().getEnergyStored();
            helper.assertTrue(got > 0, "The switched-off generator should still push its stored FE (granulator has " + got + ")");
            helper.succeed();
        });
    }

    /** The Electric Granulator turns Washed ore into granulated ore 1:1. */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void electricGranulatorTakesWashedOre(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.ELECTRIC_GRANULATOR.get());
        ElectricMachineBlockEntity machine = be(helper, pos, ElectricMachineBlockEntity.class);
        ((MachineEnergyStorage) machine.getEnergyHandler()).set(ElectricMachineBlockEntity.ENERGY_CAPACITY.get());
        machine.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(ModItems.WASHED_IRON.get(), 2));
        helper.succeedWhen(() -> {
            ItemStack output = machine.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(output.is(ModItems.GRANULATED_IRON.get()) && output.getCount() == 2,
                    "Expected 2 granulated iron, got " + output);
        });
    }

    /** The Coal Granulator won't take Washed ore (not even from a hopper), and won't run it if it's put in anyway. */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void coalGranulatorRefusesWashedOre(GameTestHelper helper) {
        BlockPos pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, ModBlocks.COAL_GRANULATOR.get());
        FuelMachineBlockEntity granulator = be(helper, pos, FuelMachineBlockEntity.class);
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
     * Electric Granulator -> Electric Smelter side by side, the granulator's east face set to Output and no hoppers:
     * raw iron ends up as 2 iron ingots in the smelter.
     * <p>PORT (stage 3): 26.1 starts the line with an Ore Washer (3 ingots).
     */
    @GameTest(template = FLOOR, timeoutTicks = TIMEOUT)
    public static void machinesPushIntoTheNext(GameTestHelper helper) {
        BlockPos granulatorPos = new BlockPos(2, 1, 2);
        BlockPos smelterPos = new BlockPos(3, 1, 2);
        helper.setBlock(granulatorPos, ModBlocks.ELECTRIC_GRANULATOR.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        helper.setBlock(smelterPos, ModBlocks.ELECTRIC_SMELTER.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        ElectricMachineBlockEntity granulator = be(helper, granulatorPos, ElectricMachineBlockEntity.class);
        ElectricMachineBlockEntity smelter = be(helper, smelterPos, ElectricMachineBlockEntity.class);
        // Facing north, the left side is east: the face towards the next machine.
        granulator.getControls().setSide(RelativeSide.LEFT, SideMode.OUTPUT);
        ((MachineEnergyStorage) granulator.getEnergyHandler()).set(ElectricMachineBlockEntity.ENERGY_CAPACITY.get());
        ((MachineEnergyStorage) smelter.getEnergyHandler()).set(ElectricMachineBlockEntity.ENERGY_CAPACITY.get());
        granulator.setItem(ElectricMachineBlockEntity.SLOT_INPUT, new ItemStack(Items.RAW_IRON));

        helper.succeedWhen(() -> {
            ItemStack ingots = smelter.getItem(ElectricMachineBlockEntity.SLOT_OUTPUT);
            helper.assertTrue(ingots.is(Items.IRON_INGOT) && ingots.getCount() == 2,
                    "Expected 2 iron ingots at the end of the line, got " + ingots);
        });
    }

    // ---- Helpers ----

    /** The block entity at a test position (1.21.1's GameTestHelper has no class-checked lookup). */
    private static <T> T be(GameTestHelper helper, BlockPos pos, Class<T> type) {
        BlockEntity blockEntity = helper.getBlockEntity(pos);
        if (!type.isInstance(blockEntity)) {
            helper.fail("Expected a " + type.getSimpleName() + " at " + pos + ", found " + blockEntity, pos);
        }
        return type.cast(blockEntity);
    }

    /**
     * A server player for the real right-click path. 1.21.1's makeMockServerPlayerInLevel fires the login event, where
     * Jade sends a packet the mock connection refuses; NeoForge's FakePlayer skips all that.
     */
    private static ServerPlayer serverPlayer(GameTestHelper helper) {
        return FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "test-player"));
    }

    /** A conduit with its connections worked out (setBlock alone doesn't run getStateForPlacement). */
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
        CableConnection actual = helper.getBlockState(cable).getValue(EnergyCableBlock.CONNECTIONS.get(side));
        helper.assertTrue(actual == expected, "Cable at " + cable + " " + side + " is " + actual + ", expected " + expected);
    }

    private ModGameTests() {}
}
