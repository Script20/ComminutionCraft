package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.machine.control.ControllableMachine;
import com.script.comminutioncraft.common.machine.control.MachineControls;
import com.script.comminutioncraft.common.machine.control.SideMode;
import com.script.comminutioncraft.common.recipe.ItemProcessingRecipe;
import com.script.comminutioncraft.common.registry.ModDataComponents;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Shared logic for every tier-1 (fuel-burning) machine: one input slot, one fuel slot,
 * one output slot. Works like a vanilla furnace, but the processing time and fuel
 * efficiency are set per machine instead of per recipe.
 */
public abstract class FuelMachineBlockEntity extends BaseContainerBlockEntity
        implements WorldlyContainer, TickingMachine, MachineExperience.Holder, ControllableMachine, BlockRemoval {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_FUEL = 1;
    public static final int SLOT_OUTPUT = 2;
    public static final int SLOT_COUNT = 3;

    // Faces set to input accept ores and fuel; output faces give results (and empty buckets from the fuel slot).
    private static final int[] SLOTS_INPUT_FACE = {SLOT_INPUT, SLOT_FUEL};
    private static final int[] SLOTS_OUTPUT_FACE = {SLOT_OUTPUT, SLOT_FUEL};
    private static final int[] SLOTS_NONE = {};

    // ContainerData indices, synced to the open GUI
    public static final int DATA_LIT_TIME = 0;
    public static final int DATA_LIT_DURATION = 1;
    public static final int DATA_PROGRESS = 2;
    public static final int DATA_PROGRESS_TOTAL = 3;
    public static final int DATA_REDSTONE = 4;
    public static final int DATA_SIDES = 5;
    public static final int DATA_COUNT = 6;

    protected NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private int litTimeRemaining;
    private int litTotalTime;
    /** Ticks of work done on the current operation. */
    private int progress;
    /** Operations finished on the current item, and how many it needs (9 for a block of raw ore, else 1). */
    private int operationsDone;
    private int operations = 1;
    private @Nullable Item lastInputItem;
    private final MachineExperience experience = new MachineExperience();
    private final MachineControls controls = new MachineControls(MachineControls.outputBelow(), this::onControlsChanged);

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_LIT_TIME -> litTimeRemaining;
                case DATA_LIT_DURATION -> litTotalTime;
                case DATA_PROGRESS -> getProgress();
                case DATA_PROGRESS_TOTAL -> getProcessTime();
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
                case DATA_PROGRESS -> progress = value;
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    protected FuelMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    // ---- Per-machine tuning ----

    /** Ticks needed to process one item. Vanilla furnace = 200. */
    protected abstract int getProcessTime();

    /**
     * Multiplier applied to an item's normal furnace burn time.
     * Combined with {@link #getProcessTime()} this sets how many operations one fuel item gives.
     */
    protected abstract double getBurnTimeMultiplier();

    /** Recipe type passed to NeoForge's fuel lookup (lets datapacks set per-machine burn times). */
    protected abstract RecipeType<?> getFuelRecipeType();

    /** The recipe this machine would run on this input, or empty if it can't process it. */
    protected abstract Optional<? extends RecipeHolder<? extends Recipe<SingleRecipeInput>>> findRecipe(ServerLevel level, ItemStack input);

    // ---- Ticking ----

    public boolean isLit() {
        return litTimeRemaining > 0;
    }

    /**
     * How far the current item is, out of {@link #getTotalProcessTime()} (the GUI and tooltips like Jade): an item that
     * takes several operations fills the arrow once, slower.
     */
    public int getProgress() {
        return (operationsDone * getProcessTime() + progress) / operations;
    }

    /** Ticks one item takes (for tooltips like Jade). */
    public int getTotalProcessTime() {
        return getProcessTime();
    }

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
        // Switched off by redstone: the work pauses (fuel doesn't burn down, progress is kept); finished items still go out.
        boolean on = controls.canRun(level, pos);
        boolean changed = on && process(level);
        boolean lit = on && isLit();

        if (state.getValue(MachineBlock.LIT) != lit) {
            changed = true;
            level.setBlock(pos, state.setValue(MachineBlock.LIT, lit), Block.UPDATE_ALL);
        }

        if (!items.get(SLOT_OUTPUT).isEmpty()) {
            pushItemsOut(level, pos);
        }

        if (changed) {
            setChanged();
        }
    }

    /** One tick of burning and work; true if the slots changed. */
    private boolean process(ServerLevel level) {
        boolean changed = false;

        if (isLit()) {
            litTimeRemaining--;
        }

        ItemStack input = items.get(SLOT_INPUT);
        ItemStack fuel = items.get(SLOT_FUEL);

        // Swapping the input item restarts progress, like a vanilla furnace.
        Item inputItem = input.isEmpty() ? null : input.getItem();
        if (inputItem != lastInputItem) {
            lastInputItem = inputItem;
            progress = 0;
            operationsDone = 0;
        }

        boolean hasInput = !input.isEmpty();
        boolean hasFuel = !fuel.isEmpty();

        if (isLit() || (hasFuel && hasInput)) {
            RecipeHolder<? extends Recipe<SingleRecipeInput>> recipe = hasInput ? findRecipe(level, input).orElse(null) : null;
            ItemStack result = recipe != null ? recipe.value().assemble(new SingleRecipeInput(input), level.registryAccess()) : ItemStack.EMPTY;
            boolean canProcess = !result.isEmpty() && MachineSlots.canFit(items, SLOT_OUTPUT, result, getMaxStackSize());

            operations = recipe != null ? ItemProcessingRecipe.operationsOf(recipe.value()) : 1;

            // Light a new piece of fuel only when there's work to do.
            if (!isLit() && canProcess) {
                int burnTime = getScaledBurnTime(fuel);
                litTimeRemaining = burnTime;
                litTotalTime = burnTime;
                if (isLit()) {
                    changed = true;
                    MachineSlots.consumeFuel(items, SLOT_FUEL);
                }
            }

            if (isLit() && canProcess) {
                progress++;
                if (progress >= getProcessTime()) {
                    progress = 0;
                    if (++operationsDone >= operations) {
                        operationsDone = 0;
                        MachineSlots.addTo(items, SLOT_OUTPUT, result);
                        input.shrink(1);
                        experience.recordRecipe(recipe);
                    }
                    changed = true;
                }
            } else {
                progress = 0;
                operationsDone = 0;
            }
        } else if (progress > 0) {
            // Out of fuel: progress drains back down, like a vanilla furnace.
            progress = Math.max(0, progress - 2);
        }
        return changed;
    }

    private int getScaledBurnTime(ItemStack fuel) {
        if (fuel.isEmpty()) {
            return 0;
        }
        int vanillaBurnTime = fuel.getBurnTime(getFuelRecipeType());
        return (int) Math.round(vanillaBurnTime * getBurnTimeMultiplier());
    }

    protected boolean isFuel(ItemStack stack) {
        return stack.getBurnTime(getFuelRecipeType()) > 0;
    }

    // ---- Experience ----

    @Override
    public void awardUsedRecipesAndPopExperience(ServerPlayer player) {
        experience.award(player, items);
    }

    /** Breaking the machine drops its slots and any XP still stored in it. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level instanceof ServerLevel serverLevel) {
            Containers.dropContents(serverLevel, pos, this);
            experience.pop(serverLevel, Vec3.atCenterOf(pos));
        }
    }

    // ---- Wrench pickup: the item keeps the settings (see WrenchItem) ----

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        controls.saveTo(components);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        controls.loadFrom(components.get(ModDataComponents.MACHINE_SETTINGS.get()));
    }

    // ---- Saving ----

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
        litTimeRemaining = tag.getInt("lit_time_remaining");
        litTotalTime = tag.getInt("lit_total_time");
        progress = tag.getInt("progress");
        operationsDone = tag.getInt("operations_done");
        lastInputItem = items.get(SLOT_INPUT).isEmpty() ? null : items.get(SLOT_INPUT).getItem();
        experience.load(tag);
        controls.load(tag);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, items, registries);
        tag.putInt("lit_time_remaining", litTimeRemaining);
        tag.putInt("lit_total_time", litTotalTime);
        tag.putInt("progress", progress);
        tag.putInt("operations_done", operationsDone);
        experience.save(tag);
        controls.save(tag);
    }

    // ---- Container ----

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
        return switch (slot) {
            case SLOT_OUTPUT -> false;
            case SLOT_FUEL -> isFuel(stack) || (stack.is(Items.BUCKET) && !items.get(SLOT_FUEL).is(Items.BUCKET));
            default -> !(level instanceof ServerLevel serverLevel) || findRecipe(serverLevel, stack).isPresent();
        };
    }

    // ---- Sided automation (hoppers, pipes): each face follows the side configuration ----

    @Override
    public int[] getSlotsForFace(Direction side) {
        return switch (sideMode(side)) {
            case INPUT -> SLOTS_INPUT_FACE;
            case OUTPUT -> SLOTS_OUTPUT_FACE;
            case NONE, BYPRODUCT -> SLOTS_NONE;
        };
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return slot != SLOT_OUTPUT && sideMode(side) == SideMode.INPUT && canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        // Output faces give results, plus empty buckets left over in the fuel slot.
        return sideMode(side) == SideMode.OUTPUT && (slot == SLOT_OUTPUT || (slot == SLOT_FUEL && stack.is(Items.BUCKET)));
    }
}
