package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.energy.EnergySync;
import com.script.comminutioncraft.common.machine.control.ControllableMenu;
import com.script.comminutioncraft.common.machine.control.MachineControls;
import com.script.comminutioncraft.common.machine.control.RedstoneMode;
import com.script.comminutioncraft.common.machine.control.RelativeSide;
import com.script.comminutioncraft.common.machine.control.SideMode;
import com.script.comminutioncraft.common.menu.InventoryMenu;
import com.script.comminutioncraft.common.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Battery GUI: the player inventory, the charge slot (after it), the energy bar and the in/out rates. */
public class EnergyBatteryMenu extends InventoryMenu implements ControllableMenu {
    private static final int INV_END = 27;
    private static final int HOTBAR_END = INV_END + 9;
    /** The charge slot, after the player inventory. */
    public static final int CHARGE_SLOT = HOTBAR_END;
    public static final int CHARGE_X = 150;
    public static final int CHARGE_Y = 30;

    /** The battery itself on the server; null on the client, which only sees the synced data. */
    private final @Nullable EnergyBatteryBlockEntity battery;
    private final ContainerData data;

    // Client-side constructors (called when the server tells the client to open the GUI)
    public static EnergyBatteryMenu client(int containerId, Inventory inventory) {
        return new EnergyBatteryMenu(ModMenus.ENERGY_BATTERY.get(), containerId, inventory, null,
                new SimpleContainer(1), new SimpleContainerData(EnergyBatteryBlockEntity.DATA_COUNT));
    }





    public static EnergyBatteryMenu clientPlasma(int containerId, Inventory inventory) {
        return new EnergyBatteryMenu(ModMenus.PLASMA_ENERGY_BATTERY.get(), containerId, inventory, null,
                new SimpleContainer(1), new SimpleContainerData(EnergyBatteryBlockEntity.DATA_COUNT));
    }

    public static EnergyBatteryMenu clientFusion(int containerId, Inventory inventory) {
        return new EnergyBatteryMenu(ModMenus.FUSION_ENERGY_BATTERY.get(), containerId, inventory, null,
                new SimpleContainer(1), new SimpleContainerData(EnergyBatteryBlockEntity.DATA_COUNT));
    }

    public static EnergyBatteryMenu clientAntimatter(int containerId, Inventory inventory) {
        return new EnergyBatteryMenu(ModMenus.ANTIMATTER_ENERGY_BATTERY.get(), containerId, inventory, null,
                new SimpleContainer(1), new SimpleContainerData(EnergyBatteryBlockEntity.DATA_COUNT));
    }

    public static EnergyBatteryMenu clientSingularity(int containerId, Inventory inventory) {
        return new EnergyBatteryMenu(ModMenus.SINGULARITY_ENERGY_BATTERY.get(), containerId, inventory, null,
                new SimpleContainer(1), new SimpleContainerData(EnergyBatteryBlockEntity.DATA_COUNT));
    }

    public EnergyBatteryMenu(MenuType<?> type, int containerId, Inventory inventory, @Nullable EnergyBatteryBlockEntity battery,
                             Container charge, ContainerData data) {
        super(type, containerId);
        checkContainerDataCount(data, EnergyBatteryBlockEntity.DATA_COUNT);
        this.battery = battery;
        this.data = data;
        addStandardInventorySlots(inventory, 8, 84);
        addSlot(new Slot(charge, 0, CHARGE_X, CHARGE_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return EnergyBatteryBlockEntity.canCharge(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        addDataSlots(data);
    }

    // ---- Redstone / side settings (synced through data slots, changed with button clicks) ----

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        return battery != null && battery.getControls().handleButton(buttonId);
    }

    @Override
    public RedstoneMode getRedstoneMode() {
        return RedstoneMode.byOrdinal(data.get(EnergyBatteryBlockEntity.DATA_REDSTONE));
    }

    @Override
    public SideMode getSideMode(RelativeSide side) {
        return MachineControls.unpackSide(data.get(EnergyBatteryBlockEntity.DATA_SIDES), side);
    }

    @Override
    public boolean stillValid(Player player) {
        return battery == null || Container.stillValidBlockEntity(battery, player);
    }

    /** Shift-click: the charge slot to the inventory; a chargeable item into the charge slot; else inventory <-> hotbar. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved;
        if (index == CHARGE_SLOT) {
            moved = moveItemStackTo(stack, 0, HOTBAR_END, false);
        } else if (EnergyBatteryBlockEntity.canCharge(stack) && moveItemStackTo(stack, CHARGE_SLOT, CHARGE_SLOT + 1, false)) {
            moved = true;
        } else {
            moved = index < INV_END
                    ? moveItemStackTo(stack, INV_END, HOTBAR_END, false)
                    : moveItemStackTo(stack, 0, INV_END, false);
        }
        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    // ---- GUI helpers ----

    public int getEnergy() {
        return EnergySync.join(data.get(EnergyBatteryBlockEntity.DATA_ENERGY_LOW), data.get(EnergyBatteryBlockEntity.DATA_ENERGY_HIGH));
    }

    public int getEnergyCapacity() {
        return EnergySync.join(data.get(EnergyBatteryBlockEntity.DATA_CAPACITY_LOW), data.get(EnergyBatteryBlockEntity.DATA_CAPACITY_HIGH));
    }

    public int getReceived() {
        return EnergySync.join(data.get(EnergyBatteryBlockEntity.DATA_RECEIVED), data.get(EnergyBatteryBlockEntity.DATA_RECEIVED_HIGH));
    }

    public int getSent() {
        return EnergySync.join(data.get(EnergyBatteryBlockEntity.DATA_SENT), data.get(EnergyBatteryBlockEntity.DATA_SENT_HIGH));
    }
}
