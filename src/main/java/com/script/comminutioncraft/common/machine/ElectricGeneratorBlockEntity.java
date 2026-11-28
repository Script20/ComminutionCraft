package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.config.ConfigDouble;
import com.script.comminutioncraft.common.config.ConfigInt;
import com.script.comminutioncraft.common.config.MachineConfig;
import com.script.comminutioncraft.common.energy.EnergySync;
import com.script.comminutioncraft.common.energy.MachineEnergyStorage;
import com.script.comminutioncraft.common.machine.control.ControllableMachine;
import com.script.comminutioncraft.common.machine.control.MachineControls;
import com.script.comminutioncraft.common.machine.control.SideMode;
import com.script.comminutioncraft.common.registry.ModBlockEntities;
import com.script.comminutioncraft.common.registry.ModDataComponents;
import com.script.comminutioncraft.common.util.Transfer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * Tier 2 generator: burns any furnace fuel into FE and pushes it out of every side
 * (into cables or straight into adjacent machines).
 * <p>
 * Makes 40 FE/t while burning. Fuel burns for half its furnace time, so one coal
 * (1600 ticks in a furnace) burns 800 ticks = 32,000 FE. It only lights new fuel when its buffer has room,
 * and pauses (keeping the current fuel) while the buffer is full.
 */
public class ElectricGeneratorBlockEntity extends BaseContainerBlockEntity
        implements WorldlyContainer, TickingMachine, ControllableMachine, BlockRemoval {
    public static final int SLOT_FUEL = 0;
    public static final int SLOT_COUNT = 1;
    private static final int[] SLOTS_FUEL = {SLOT_FUEL};
    private static final int[] SLOTS_NONE = {};

    public static final ConfigInt ENERGY_PER_TICK = MachineConfig.ELECTRIC_GENERATOR_ENERGY_PER_TICK;
    public static final ConfigDouble BURN_TIME_MULTIPLIER = MachineConfig.ELECTRIC_GENERATOR_BURN_TIME_MULTIPLIER;
    public static final ConfigInt ENERGY_CAPACITY = MachineConfig.ELECTRIC_GENERATOR_ENERGY_CAPACITY;
    /** Max FE pushed out per tick, across all sides. */
    public static final ConfigInt MAX_OUTPUT = MachineConfig.ELECTRIC_GENERATOR_MAX_OUTPUT;

    // ContainerData indices, synced to the open GUI (energy split in two, see EnergySync)
    public static final int DATA_LIT_TIME = 0;
    public static final int DATA_LIT_DURATION = 1;
    public static final int DATA_ENERGY_LOW = 2;
    public static final int DATA_ENERGY_HIGH = 3;
    public static final int DATA_CAPACITY_LOW = 4;
    public static final int DATA_CAPACITY_HIGH = 5;
    public static final int DATA_REDSTONE = 6;
    public static final int DATA_SIDES = 7;
    public static final int DATA_COUNT = 8;

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    // Nothing can be inserted from outside; extraction is what cables and machines pull through.
    private final MachineEnergyStorage energy = new MachineEnergyStorage(ENERGY_CAPACITY.get(), 0, MAX_OUTPUT.get(), this::setChanged);
    private final MachineControls controls = new MachineControls(MachineControls.outputBelow(), this::onControlsChanged);
    private int litTimeRemaining;
    private int litTotalTime;

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_LIT_TIME -> litTimeRemaining;
                case DATA_LIT_DURATION -> litTotalTime;
                case DATA_ENERGY_LOW -> EnergySync.low(energy.getEnergy());
                case DATA_ENERGY_HIGH -> EnergySync.high(energy.getEnergy());
                case DATA_CAPACITY_LOW -> EnergySync.low(energy.getCapacity());
                case DATA_CAPACITY_HIGH -> EnergySync.high(energy.getCapacity());
                case DATA_REDSTONE -> controls.redstone().ordinal();
                case DATA_SIDES -> controls.packSides();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case DATA_LIT_TIME -> litTimeRemaining = value;
                case DATA_LIT_DURATION -> litTotalTime = value;
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public ElectricGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ELECTRIC_GENERATOR.get(), pos, state);
    }

    public IEnergyStorage getEnergyHandler() {
        return energy;
    }

    public boolean isLit() {
        return litTimeRemaining > 0;
    }

    /** Burn ticks left on the current fuel item (for tooltips like Jade). */
    public int getLitTimeRemaining() {
        return litTimeRemaining;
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
        // Switched off by redstone: no burning (the fuel is kept), but the FE it already holds still goes out.
        boolean on = controls.canRun(level, pos);
        boolean changed = on && burn();
        boolean lit = on && isLit();

        pushEnergy(level, pos);

        if (state.getValue(MachineBlock.LIT) != lit) {
            changed = true;
            level.setBlock(pos, state.setValue(MachineBlock.LIT, lit), Block.UPDATE_ALL);
        }
        if (changed) {
            setChanged();
        }
    }

    /** One tick of burning; true if a new piece of fuel was used. */
    private boolean burn() {
        boolean changed = false;

        if (isLit()) {
            // Hold the flame while the buffer is full, so no fuel is wasted.
            if (energy.getSpace() >= ENERGY_PER_TICK.get()) {
                litTimeRemaining--;
                energy.generate(ENERGY_PER_TICK.get());
            }
        } else if (energy.getSpace() >= ENERGY_PER_TICK.get()) {
            ItemStack fuel = items.get(SLOT_FUEL);
            int burnTime = fuel.isEmpty() ? 0
                    : (int) Math.round(fuel.getBurnTime(RecipeType.SMELTING) * BURN_TIME_MULTIPLIER.get());
            if (burnTime > 0) {
                litTimeRemaining = burnTime;
                litTotalTime = burnTime;
                MachineSlots.consumeFuel(items, SLOT_FUEL);
                changed = true;
            }
        }
        return changed;
    }

    /** Offers energy to every neighbour that accepts FE, up to {@link #MAX_OUTPUT} per tick in total. */
    private void pushEnergy(ServerLevel level, BlockPos pos) {
        int budget = Math.min(MAX_OUTPUT.get(), energy.getEnergy());
        for (Direction direction : Direction.values()) {
            if (budget <= 0) {
                return;
            }
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK, pos.relative(direction), direction.getOpposite());
            if (target != null) {
                budget -= Transfer.energy(energy, target, budget);
            }
        }
    }

    private boolean isFuel(ItemStack stack) {
        return stack.getBurnTime(RecipeType.SMELTING) > 0;
    }

    /** Breaking the generator drops its fuel. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null) {
            Containers.dropContents(level, pos, this);
        }
    }

    // ---- Wrench pickup: the item keeps the settings and stored FE (see WrenchItem) ----

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        energy.saveTo(components);
        controls.saveTo(components);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        energy.loadFrom(components.get(ModDataComponents.STORED_ENERGY.get()));
        controls.loadFrom(components.get(ModDataComponents.MACHINE_SETTINGS.get()));
    }

    // ---- Saving ----

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
        energy.set(tag.getInt("energy"));
        litTimeRemaining = tag.getInt("lit_time_remaining");
        litTotalTime = tag.getInt("lit_total_time");
        controls.load(tag);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putInt("energy", energy.getEnergy());
        tag.putInt("lit_time_remaining", litTimeRemaining);
        tag.putInt("lit_total_time", litTotalTime);
        controls.save(tag);
    }

    // ---- Container ----

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.comminutioncraft.electric_generator");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new ElectricGeneratorMenu(containerId, inventory, this, dataAccess);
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
        return isFuel(stack) || (stack.is(Items.BUCKET) && !items.get(SLOT_FUEL).is(Items.BUCKET));
    }

    // ---- Sided automation: input faces take fuel, output faces give back empty buckets ----

    @Override
    public int[] getSlotsForFace(Direction side) {
        return sideMode(side) == SideMode.NONE ? SLOTS_NONE : SLOTS_FUEL;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return sideMode(side) == SideMode.INPUT && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return sideMode(side) == SideMode.OUTPUT && stack.is(Items.BUCKET);
    }
}
