package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.config.ConfigDouble;
import com.script.comminutioncraft.common.config.ConfigInt;
import com.script.comminutioncraft.common.config.MachineConfig;
import com.script.comminutioncraft.common.fluid.MachineFluidTank;
import com.script.comminutioncraft.common.machine.control.ControllableMachine;
import com.script.comminutioncraft.common.machine.control.MachineControls;
import com.script.comminutioncraft.common.machine.control.SideMode;
import com.script.comminutioncraft.common.registry.ModBlockEntities;
import com.script.comminutioncraft.common.registry.ModDataComponents;
import com.script.comminutioncraft.common.registry.ModItems;
import com.script.comminutioncraft.common.util.Transfer;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Tier 3 Atmospheric Water Generator: condenses water out of the air, no FE needed. The start of the power chain
 * (water -> Electrolyser -> hydrogen -> Plasma Generator -> plasma -> MHD Generator -> FE), and a water supply for the
 * Ore Washer.
 * <p>
 * It needs a water source block on its left and right (owner, 2026-12-22): each makes {@link #WATER_PER_SOURCE} mB/t in
 * plains and is never used up. The biome's humidity (see {@link #humidity}) scales that: almost nothing in a desert,
 * more by a river, none where water evaporates (the Nether). An Air Filter doubles the output and wears 1 point
 * per {@link #MB_PER_FILTER_WEAR} mB. Water goes out of the faces set to Output.
 */
public class AtmosphericWaterGeneratorBlockEntity extends BaseContainerBlockEntity
        implements WorldlyContainer, TickingMachine, ControllableMachine, BlockRemoval {
    public static final int SLOT_FILTER = 0;
    public static final int SLOT_COUNT = 1;
    private static final int[] SLOTS_FILTER = {SLOT_FILTER};
    private static final int[] SLOTS_NONE = {};

    public static final ConfigInt WATER_PER_SOURCE = MachineConfig.ATMOSPHERIC_WATER_GENERATOR_WATER_PER_SOURCE;
    public static final ConfigDouble HUMIDITY_MAX = MachineConfig.ATMOSPHERIC_WATER_GENERATOR_HUMIDITY_MAX;
    public static final ConfigDouble HUMIDITY_WATER_BIOME = MachineConfig.ATMOSPHERIC_WATER_GENERATOR_HUMIDITY_WATER_BIOME_MULTIPLIER;
    public static final ConfigDouble HUMIDITY_PER_DOWNFALL = MachineConfig.ATMOSPHERIC_WATER_GENERATOR_HUMIDITY_PER_DOWNFALL;
    public static final ConfigDouble HUMIDITY_BASE = MachineConfig.ATMOSPHERIC_WATER_GENERATOR_HUMIDITY_BASE;
    public static final ConfigDouble FILTER_MULTIPLIER = MachineConfig.ATMOSPHERIC_WATER_GENERATOR_FILTER_MULTIPLIER;
    public static final int FILTER_DURABILITY = 10_000;
    /** Plains' rainfall: the output numbers are for plains, other biomes are measured against it. */
    private static final float PLAINS_DOWNFALL = 0.4F;
    public static final ConfigInt MB_PER_FILTER_WEAR = MachineConfig.ATMOSPHERIC_WATER_GENERATOR_WATER_PER_FILTER_WEAR;
    public static final ConfigInt WATER_CAPACITY = MachineConfig.ATMOSPHERIC_WATER_GENERATOR_WATER_CAPACITY;
    /** Max mB pushed out per tick, across all output faces. */
    public static final ConfigInt MAX_WATER_OUTPUT = MachineConfig.ATMOSPHERIC_WATER_GENERATOR_MAX_WATER_OUTPUT;
    private static final int LIT_COOLDOWN = 10;

    // ContainerData indices, synced to the open GUI
    public static final int DATA_WATER = 0;
    public static final int DATA_WATER_CAPACITY = 1;
    public static final int DATA_SOURCES = 2;
    /** mB per tick, rounded. */
    public static final int DATA_RATE = 3;
    public static final int DATA_HUMIDITY = 4;
    public static final int DATA_REDSTONE = 5;
    public static final int DATA_SIDES = 6;
    public static final int DATA_COUNT = 7;

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private final MachineFluidTank tank = new MachineFluidTank(WATER_CAPACITY.get(),
            resource -> resource.is(NeoForgeMod.WATER_TYPE.value()), this::setChanged);
    private final MachineControls controls = new MachineControls(MachineControls.outputBelow(), this::onControlsChanged);
    private int sources;
    private float humidity;
    /** mB made per tick right now (for the GUI and Jade). */
    private float rate;
    /** Fractions of a mB made so far, and mB made since the filter last wore. */
    private float partial;
    private int sinceWear;
    private int litCooldown;

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_WATER -> tank.getAmount();
                case DATA_WATER_CAPACITY -> tank.getCapacity();
                case DATA_SOURCES -> sources;
                case DATA_RATE -> Math.round(rate);
                case DATA_HUMIDITY -> Math.round(humidity * 100);
                case DATA_REDSTONE -> controls.redstone().ordinal();
                case DATA_SIDES -> controls.packSides();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public AtmosphericWaterGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ATMOSPHERIC_WATER_GENERATOR.get(), pos, state);
    }

    /** Water can only be taken out, and only through output faces (and internal "no side" access). */
    public @Nullable IFluidHandler getFluidHandler(@Nullable Direction side) {
        if (side == null) {
            return tank;
        }
        return sideMode(side) == SideMode.OUTPUT ? tank.extractOnly() : null;
    }

    public MachineFluidTank getTank() {
        return tank;
    }

    /** Water source blocks beside it (0-2). */
    public int getSources() {
        return sources;
    }

    public float getHumidity() {
        return humidity;
    }

    /** mB made per tick right now. */
    public float getRate() {
        return rate;
    }

    public boolean hasFilter() {
        return items.get(SLOT_FILTER).is(ModItems.AIR_FILTER.get());
    }

    /**
     * How much water the air holds here, as a multiplier on the output: the biome's rainfall ("downfall") from 5%
     * (desert, badlands, savanna) up to 140% (jungle, swamp), half as much again by rivers, oceans and beaches,
     * and nothing where water evaporates (the Nether).
     */
    public static float humidity(Level level, BlockPos pos) {
        if (level.dimensionType().ultraWarm()) {
            return 0;
        }
        return humidity(level.getBiome(pos));
    }

    /** The biome part of {@link #humidity(Level, BlockPos)}. */
    public static float humidity(Holder<Biome> biome) {
        float humidity = HUMIDITY_BASE.getFloat() + HUMIDITY_PER_DOWNFALL.getFloat() * biome.value().getModifiedClimateSettings().downfall();
        if (biome.is(BiomeTags.IS_RIVER) || biome.is(BiomeTags.IS_OCEAN) || biome.is(BiomeTags.IS_BEACH)) {
            humidity *= HUMIDITY_WATER_BIOME.getFloat();
        }
        return Math.min(humidity, HUMIDITY_MAX.getFloat());
    }

    /** mB/t made here with a filter or without, given the water source blocks beside it. */
    public static float waterPerTick(int sources, float humidity, boolean filtered) {
        float plains = Math.max(0.01F, HUMIDITY_BASE.getFloat() + HUMIDITY_PER_DOWNFALL.getFloat() * PLAINS_DOWNFALL);
        return sources * WATER_PER_SOURCE.get() * humidity / plains * (filtered ? FILTER_MULTIPLIER.getFloat() : 1);
    }

    /** Water source blocks on the left and right of the front. */
    private static int countSources(ServerLevel level, BlockPos pos, BlockState state) {
        Direction left = state.getValue(MachineBlock.FACING).getClockWise();
        int sources = 0;
        for (Direction side : List.of(left, left.getOpposite())) {
            if (level.getFluidState(pos.relative(side)).isSourceOfType(Fluids.WATER)) {
                sources++;
            }
        }
        return sources;
    }

    // ---- Ticking ----

    @Override
    public MachineControls getControls() {
        return controls;
    }

    private void onControlsChanged() {
        setChanged();
        refreshFaces();
    }

    @Override
    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        sources = countSources(level, pos, state);
        humidity = humidity(level, pos);
        rate = 0;
        // Switched off by redstone: makes no water, but the water in its tank still goes out.
        if (controls.canRun(level, pos)) {
            makeWater(level);
        } else {
            litCooldown = 0;
        }

        pushWater(level, pos);

        if (litCooldown > 0) {
            litCooldown--;
        }
        boolean lit = litCooldown > 0;
        if (state.getValue(MachineBlock.LIT) != lit) {
            level.setBlock(pos, state.setValue(MachineBlock.LIT, lit), Block.UPDATE_ALL);
        }
    }

    /** One tick of making water (and wearing the filter). */
    private void makeWater(ServerLevel level) {
        boolean filtered = hasFilter();
        float perTick = waterPerTick(sources, humidity, filtered);
        if (perTick > 0 && tank.getSpace() > 0) {
            rate = perTick;
            partial += perTick;
            int whole = (int) partial;
            partial -= whole;
            int made = whole > 0 ? tank.fill(Fluids.WATER, whole) : 0;
            litCooldown = LIT_COOLDOWN;
            if (filtered) {
                sinceWear += made;
                if (sinceWear >= MB_PER_FILTER_WEAR.get()) {
                    items.get(SLOT_FILTER).hurtAndBreak(sinceWear / MB_PER_FILTER_WEAR.get(), level, null, item -> {});
                    sinceWear %= MB_PER_FILTER_WEAR.get();
                }
            }
        }
    }

    /** Offers water to every neighbour on an output face, up to {@link #MAX_WATER_OUTPUT} mB per tick in total. */
    private void pushWater(ServerLevel level, BlockPos pos) {
        int budget = Math.min(MAX_WATER_OUTPUT.get(), tank.getAmount());
        for (Direction direction : Direction.values()) {
            if (budget <= 0) {
                return;
            }
            if (sideMode(direction) != SideMode.OUTPUT) {
                continue;
            }
            IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, pos.relative(direction), direction.getOpposite());
            if (target != null) {
                budget -= Transfer.fluid(tank, target, budget);
            }
        }
    }

    /** Breaking it drops the filter. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null) {
            Containers.dropContents(level, pos, this);
        }
    }

    // ---- Wrench pickup: the item keeps the settings and the water (see WrenchItem) ----

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        tank.saveTo(components);
        controls.saveTo(components);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        tank.loadFrom(components.get(ModDataComponents.STORED_FLUID.get()));
        controls.loadFrom(components.get(ModDataComponents.MACHINE_SETTINGS.get()));
    }

    // ---- Saving ----

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
        tank.readFromNBT(registries, tag.getCompound("water"));
        sinceWear = tag.getInt("since_wear");
        controls.load(tag);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.put("water", tank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("since_wear", sinceWear);
        controls.save(tag);
    }

    // ---- Container ----

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.comminutioncraft.atmospheric_water_generator");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new AtmosphericWaterGeneratorMenu(containerId, inventory, this, dataAccess);
    }

    @Override
    public int getContainerSize() {
        return SLOT_COUNT;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.is(ModItems.AIR_FILTER.get());
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    // ---- Sided automation: input faces take filters ----

    @Override
    public int[] getSlotsForFace(Direction side) {
        return sideMode(side) == SideMode.INPUT ? SLOTS_FILTER : SLOTS_NONE;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return sideMode(side) == SideMode.INPUT && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return false;
    }
}
