package com.script.comminutioncraft.common.menu;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;

/** A menu with the player's inventory in the usual place. Brings back 26.1's {@code addStandardInventorySlots}. */
public abstract class InventoryMenu extends AbstractContainerMenu {
    protected InventoryMenu(@Nullable MenuType<?> type, int containerId) {
        super(type, containerId);
    }

    /** The 27 main inventory slots from ({@code left}, {@code top}), then the hotbar 58 px lower (36 slots in all). */
    protected void addStandardInventorySlots(Container inventory, int left, int top) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, left + col * 18, top + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, left + col * 18, top + 58));
        }
    }
}
