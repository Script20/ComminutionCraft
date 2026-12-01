package com.script.comminutioncraft.common.recipe;

import com.script.comminutioncraft.common.machine.upgrade.UpgradeType;
import com.script.comminutioncraft.common.registry.ModDataComponents;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;

/**
 * A wrench-picked machine carries its upgrade cards on the item ({@code comminutioncraft:upgrades}). When it is crafted
 * into something else (the next tier, a factory), the cards come back in the crafting grid instead of vanishing
 * (owner, 2026-12-01): the first lands where the machine was, the rest in other slots the craft empties. A card with no
 * free slot left goes to the player's inventory (or is dropped), as vanilla does with leftovers.
 */
public final class UpgradeCards {
    private UpgradeCards() {
    }

    /** Puts the upgrade cards of every machine in {@code input} into {@code remaining} (vanilla's leftovers per slot). */
    public static NonNullList<ItemStack> giveBack(CraftingInput input, NonNullList<ItemStack> remaining) {
        for (int slot = 0; slot < input.size(); slot++) {
            List<ItemStack> cards = cardsOf(input.getItem(slot));
            for (ItemStack card : cards) {
                int target = freeSlot(input, remaining, slot);
                if (target >= 0) {
                    remaining.set(target, card);
                }
            }
        }
        return remaining;
    }

    /** The cards stored on a machine item, one stack per upgrade type. */
    public static List<ItemStack> cardsOf(ItemStack machine) {
        List<Integer> counts = machine.get(ModDataComponents.UPGRADES.get());
        List<ItemStack> cards = new ArrayList<>();
        if (counts == null) {
            return cards;
        }
        for (UpgradeType type : UpgradeType.values()) {
            int count = type.ordinal() < counts.size() ? Math.clamp(counts.get(type.ordinal()), 0, UpgradeType.MAX) : 0;
            if (count > 0) {
                cards.add(new ItemStack(type.item(), count));
            }
        }
        return cards;
    }

    /**
     * Where a card goes: the machine's own slot first, then an empty slot or one whose single item the craft uses up,
     * then any slot without a leftover yet (the game hands that one to the player, since the slot still holds items).
     * -1 = none.
     */
    private static int freeSlot(CraftingInput input, NonNullList<ItemStack> remaining, int machineSlot) {
        if (remaining.get(machineSlot).isEmpty()) {
            return machineSlot;
        }
        for (int slot = 0; slot < remaining.size(); slot++) {
            if (remaining.get(slot).isEmpty() && input.getItem(slot).getCount() <= 1) { // empty, or emptied by the craft
                return slot;
            }
        }
        for (int slot = 0; slot < remaining.size(); slot++) {
            if (remaining.get(slot).isEmpty()) {
                return slot;
            }
        }
        return -1;
    }
}
