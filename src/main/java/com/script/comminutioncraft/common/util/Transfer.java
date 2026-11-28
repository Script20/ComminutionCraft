package com.script.comminutioncraft.common.util;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Moving items, fluid and FE between two handlers (1.21.1 has no transfer API: simulate both ends, then do it).
 * Stands in for 26.1's {@code ResourceHandlerUtil.move} / {@code EnergyHandlerUtil.move}.
 */
public final class Transfer {
    /** Moves up to {@code max} items from {@code from} to {@code to}, slot by slot; returns how many moved. */
    public static int items(IItemHandler from, IItemHandler to, int max) {
        int moved = 0;
        for (int slot = 0; slot < from.getSlots() && moved < max; slot++) {
            moved += itemsFromSlot(from, slot, to, max - moved);
        }
        return moved;
    }

    /** Moves up to {@code max} items out of one slot of {@code from}; returns how many moved. */
    public static int itemsFromSlot(IItemHandler from, int slot, IItemHandler to, int max) {
        ItemStack offered = from.extractItem(slot, max, true);
        if (offered.isEmpty()) {
            return 0;
        }
        ItemStack left = ItemHandlerHelper.insertItemStacked(to, offered, true);
        int fits = offered.getCount() - left.getCount();
        if (fits <= 0) {
            return 0;
        }
        ItemStack taken = from.extractItem(slot, fits, false);
        ItemStack rest = ItemHandlerHelper.insertItemStacked(to, taken, false);
        if (!rest.isEmpty()) {
            // Shouldn't happen after the simulation; put it back rather than lose it.
            from.insertItem(slot, rest, false);
        }
        return taken.getCount() - rest.getCount();
    }

    /** Moves up to {@code max} mB of whatever {@code from} gives; returns how much moved. */
    public static int fluid(IFluidHandler from, IFluidHandler to, int max) {
        return max <= 0 ? 0 : FluidUtil.tryFluidTransfer(to, from, max, true).getAmount();
    }

    /** Moves up to {@code max} FE; returns how much moved. */
    public static int energy(IEnergyStorage from, IEnergyStorage to, int max) {
        int offered = from.extractEnergy(max, true);
        if (offered <= 0) {
            return 0;
        }
        int accepted = to.receiveEnergy(offered, true);
        if (accepted <= 0) {
            return 0;
        }
        int taken = from.extractEnergy(accepted, false);
        return to.receiveEnergy(taken, false);
    }

    private Transfer() {}
}
