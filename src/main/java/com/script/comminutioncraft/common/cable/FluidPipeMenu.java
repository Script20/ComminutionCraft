package com.script.comminutioncraft.common.cable;

import com.script.comminutioncraft.common.machine.control.RedstoneMode;
import com.script.comminutioncraft.common.menu.GhostFluidMenu;
import com.script.comminutioncraft.common.pipe.ItemPipeBlock;
import com.script.comminutioncraft.common.pipe.PipeSide;
import com.script.comminutioncraft.common.registry.ModDataComponents;
import com.script.comminutioncraft.common.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import org.jspecify.annotations.Nullable;

/**
 * Fluid pipe GUI, one side at a time, laid out like the Item Pipe's: the circuit slot (a real slot), up to 32 fluid
 * filter cells in rows of 9 (the circuit opens 9 to 32, {@link PipeSide#filterSlotsFor}) and the player's inventory.
 * The filter cells aren't slots: clicking one sends {@link #BUTTON_FILTER} + its index and the server sets it to the
 * fluid in the carried item (a bucket, a Fluid Tank...), or clears it empty-handed; JEI drops fluids through
 * {@link GhostFluidMenu}. The cells' fluids reach the client as registry ids in data slots.
 */
public class FluidPipeMenu extends AbstractContainerMenu implements GhostFluidMenu {
    public static final int CIRCUIT_X = 150;
    public static final int CIRCUIT_Y = 19;
    public static final int FILTER_X = 8;
    public static final int FILTER_Y = 52;
    public static final int FILTER_COLUMNS = 9;
    public static final int FILTER_ROWS = 4;
    public static final int INVENTORY_Y = 138;
    public static final int BUTTON_SIDE = 0;
    public static final int BUTTON_MODE = 10;
    public static final int BUTTON_LIST = 11;
    public static final int BUTTON_SPREAD = 12;
    public static final int BUTTON_REDSTONE = 13;
    /** + the filter index: set that cell from the carried item. */
    public static final int BUTTON_FILTER = 100;
    public static final int CIRCUIT_SLOT = 0;
    private static final int INVENTORY_START = 1;
    private static final int DATA_SIDE = 0;
    private static final int DATA_MODE = 1;
    private static final int DATA_FLAGS = 2;
    private static final int DATA_REDSTONE = 3;
    private static final int DATA_SIDES = 4;
    private static final int DATA_FILTER = 5;
    private static final int DATA_COUNT = DATA_FILTER + PipeSide.FILTER_SLOTS;
    private static final int FLAG_BLACKLIST = 1;
    private static final int FLAG_ROUND_ROBIN = 2;

    private final @Nullable FluidPipeBlockEntity pipe;
    private final BlockPos pos;
    private Direction selected;
    private final ContainerData data;

    // Client-side constructor (called when the server tells the client to open the GUI)
    public static FluidPipeMenu client(int containerId, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        BlockPos pos = buffer.readBlockPos();
        Direction side = buffer.readEnum(Direction.class);
        SimpleContainerData data = new SimpleContainerData(DATA_COUNT);
        data.set(DATA_SIDE, side.ordinal()); // until the first sync
        return new FluidPipeMenu(containerId, inventory, null, pos, side, new SimpleContainer(1), data);
    }

    public FluidPipeMenu(int containerId, Inventory inventory, FluidPipeBlockEntity pipe, Direction side) {
        this(containerId, inventory, pipe, pipe.getBlockPos(), side, null, null);
    }

    private FluidPipeMenu(int containerId, Inventory inventory, @Nullable FluidPipeBlockEntity pipe, BlockPos pos, Direction side,
                          @Nullable Container clientView, @Nullable ContainerData clientData) {
        super(ModMenus.FLUID_PIPE.get(), containerId);
        this.pipe = pipe;
        this.pos = pos;
        this.selected = side;
        Container view = clientView != null ? clientView : new CircuitView();
        this.data = clientData != null ? clientData : new ServerData();
        addSlot(new Slot(view, 0, CIRCUIT_X, CIRCUIT_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return PipeSide.isCircuit(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        addStandardInventorySlots(inventory, 8, INVENTORY_Y);
        addDataSlots(data);
    }

    /** Where filter cell {@code index} sits in the GUI. */
    public static int filterX(int index) {
        return FILTER_X + index % FILTER_COLUMNS * 18;
    }

    public static int filterY(int index) {
        return FILTER_Y + index / FILTER_COLUMNS * 18;
    }

    /** The fluid in an item: a bucket or other fluid container, or one of our tank items ({@code stored_fluid}). */
    public static FluidResource fluidIn(ItemStack stack) {
        FluidStack contained = FluidUtil.getFirstStackContained(stack);
        if (!contained.isEmpty()) {
            return FluidResource.of(contained);
        }
        SimpleFluidContent stored = stack.get(ModDataComponents.STORED_FLUID.get());
        return stored == null || stored.isEmpty() ? FluidResource.EMPTY : FluidResource.of(stored.copy());
    }

    // ---- What the screen reads ----

    public BlockPos pos() {
        return pos;
    }

    public Direction side() {
        return Direction.values()[Math.floorMod(data.get(DATA_SIDE), 6)];
    }

    public ItemPipeBlock.Mode mode() {
        return ItemPipeBlock.Mode.values()[Math.floorMod(data.get(DATA_MODE), 3)];
    }

    public boolean blacklist() {
        return (data.get(DATA_FLAGS) & FLAG_BLACKLIST) != 0;
    }

    public boolean roundRobin() {
        return (data.get(DATA_FLAGS) & FLAG_ROUND_ROBIN) != 0;
    }

    public RedstoneMode redstone() {
        return RedstoneMode.byOrdinal(data.get(DATA_REDSTONE));
    }

    /** Sides that touch a block the pipe joins (bit = direction ordinal). */
    public int tankSides() {
        return data.get(DATA_SIDES);
    }

    public boolean hasCircuit() {
        return PipeSide.isCircuit(getSlot(CIRCUIT_SLOT).getItem());
    }

    /** The filter cells the circuit in opens (0 without one). */
    public int filterSlots() {
        return PipeSide.filterSlotsFor(getSlot(CIRCUIT_SLOT).getItem());
    }

    /** The fluid in filter cell {@code index} (Fluids.EMPTY if none). */
    public Fluid filterFluid(int index) {
        return BuiltInRegistries.FLUID.byId(data.get(DATA_FILTER + index));
    }

    // ---- Server side ----

    private FluidPipeSide settings() {
        return pipe == null ? new FluidPipeSide() : pipe.side(selected);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (pipe == null || pipe.getLevel() == null) {
            return false;
        }
        if (id >= BUTTON_SIDE && id < BUTTON_SIDE + 6) {
            Direction side = Direction.values()[id - BUTTON_SIDE];
            if ((FluidPipeBlock.tankSides(pipe.getLevel(), pos) & (1 << side.ordinal())) != 0) {
                selected = side;
            }
            return true;
        }
        if (id >= BUTTON_FILTER && id < BUTTON_FILTER + PipeSide.FILTER_SLOTS) {
            setGhostFluid(player, id - BUTTON_FILTER, fluidIn(getCarried()));
            return true;
        }
        FluidPipeSide settings = settings();
        switch (id) {
            case BUTTON_MODE -> FluidPipeBlock.cycleMode(pipe.getLevel(), pos, selected);
            case BUTTON_LIST -> settings.blacklist = !settings.blacklist;
            case BUTTON_SPREAD -> settings.roundRobin = !settings.roundRobin;
            case BUTTON_REDSTONE -> settings.redstone = settings.redstone.next();
            default -> {
                return false;
            }
        }
        pipe.settingsChanged();
        return true;
    }

    /** Sets (or, with an empty fluid, clears) a filter cell, only the ones the circuit opens. */
    @Override
    public void setGhostFluid(Player player, int index, FluidResource fluid) {
        if (pipe == null || index < 0 || index >= settings().filterSlots()) {
            return;
        }
        settings().filter.set(index, fluid.isEmpty() ? FluidResource.EMPTY : FluidResource.of(fluid.getFluid()));
        pipe.settingsChanged();
    }

    /** Shift-click: a circuit goes into the circuit slot (and back out); a fluid container's fluid fills the next free cell. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        if (index == CIRCUIT_SLOT) {
            ItemStack original = stack.copy();
            if (!moveItemStackTo(stack, INVENTORY_START, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
            slot.setChanged();
            return original;
        }
        if (PipeSide.isCircuit(stack) && !getSlot(CIRCUIT_SLOT).hasItem()) {
            ItemStack original = stack.copy();
            moveItemStackTo(stack, CIRCUIT_SLOT, CIRCUIT_SLOT + 1, false);
            slot.setChanged();
            return original.getCount() == stack.getCount() ? ItemStack.EMPTY : original;
        }
        FluidResource fluid = fluidIn(stack);
        FluidPipeSide settings = settings();
        if (pipe == null || fluid.isEmpty() || settings.lists(fluid)) {
            return ItemStack.EMPTY;
        }
        for (int i = 0; i < settings.filterSlots(); i++) {
            if (settings.filter.get(i).isEmpty()) {
                setGhostFluid(player, i, fluid);
                break;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return pipe == null || Container.stillValidBlockEntity(pipe, player);
    }

    /** The selected side's circuit, straight from the pipe. */
    private final class CircuitView implements Container {
        @Override
        public int getContainerSize() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return settings().circuit.isEmpty();
        }

        @Override
        public ItemStack getItem(int slot) {
            return settings().circuit;
        }

        @Override
        public ItemStack removeItem(int slot, int count) {
            FluidPipeSide settings = settings();
            if (settings.circuit.isEmpty()) {
                return ItemStack.EMPTY;
            }
            ItemStack taken = settings.circuit.split(count);
            settings.setCircuit(settings.circuit);
            setChanged();
            return taken;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            return removeItem(slot, 64);
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            settings().setCircuit(stack);
            setChanged();
        }

        @Override
        public void setChanged() {
            if (pipe != null) {
                pipe.settingsChanged();
            }
        }

        @Override
        public boolean stillValid(Player player) {
            return FluidPipeMenu.this.stillValid(player);
        }

        @Override
        public void clearContent() {}
    }

    private final class ServerData implements ContainerData {
        @Override
        public int get(int index) {
            if (pipe == null || pipe.getLevel() == null) {
                return 0;
            }
            FluidPipeSide settings = settings();
            if (index >= DATA_FILTER) {
                FluidResource entry = settings.filter.get(index - DATA_FILTER);
                return BuiltInRegistries.FLUID.getId(entry.isEmpty() ? Fluids.EMPTY : entry.getFluid());
            }
            return switch (index) {
                case DATA_SIDE -> selected.ordinal();
                case DATA_MODE -> FluidPipeBlock.mode(pipe.getLevel(), pos, selected).ordinal();
                case DATA_FLAGS -> (settings.blacklist ? FLAG_BLACKLIST : 0) | (settings.roundRobin ? FLAG_ROUND_ROBIN : 0);
                case DATA_REDSTONE -> settings.redstone.ordinal();
                case DATA_SIDES -> FluidPipeBlock.tankSides(pipe.getLevel(), pos);
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    }
}
