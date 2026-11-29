package com.script.comminutioncraft.common.pipe;

import com.script.comminutioncraft.common.machine.control.RedstoneMode;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * One side of an Item Pipe that touches a block: Insert (default) or Extract (None = the side is cut, see
 * {@link ItemPipeBlock}), the redstone mode for Extract (starts at High), and, with an Electronic Circuit in, a 9-item
 * filter (whitelist or blacklist) and, on Extract, round robin instead of closest first.
 */
public final class PipeSide {
    public static final int FILTER_SLOTS = 9;

    /** The circuit this pipe takes (Electronic for the Item Pipe, Fusion for the Fusion Item Pipe). */
    private final Item circuitItem;

    boolean extract;
    RedstoneMode redstone = RedstoneMode.HIGH;
    ItemStack circuit = ItemStack.EMPTY;
    final NonNullList<ItemStack> filter = NonNullList.withSize(FILTER_SLOTS, ItemStack.EMPTY);
    boolean blacklist;
    /** With a circuit: round robin (true, the default) or closest first. Without one it's always closest first. */
    boolean roundRobin = true;
    /** Round robin: which target is next. */
    int robin;
    /**
     * Which slot of the source the next pull starts at: the slot it's emptying, then the one after it, so pulls go round
     * all the slots instead of always starting at the first one with anything in it (a machine topping that slot up kept
     * the others from ever draining - owner, 2026-11-22), but finish one slot before the next (owner, 2026-11-29).
     */
    int nextSlot;
    /** Ticks until this Extract side pulls again. */
    int cooldown;

    public boolean isExtract() {
        return extract;
    }

    public RedstoneMode redstone() {
        return redstone;
    }

    public boolean isBlacklist() {
        return blacklist;
    }

    public boolean isRoundRobin() {
        return roundRobin;
    }

    PipeSide(Item circuitItem) {
        this.circuitItem = circuitItem;
    }

    public boolean hasCircuit() {
        return isCircuit(circuit);
    }

    public boolean isCircuit(ItemStack stack) {
        return stack.is(circuitItem);
    }

    /** Whether this side lets the item through: always without a circuit, else by its whitelist / blacklist. */
    public boolean passes(ItemStack stack) {
        if (!hasCircuit()) {
            return true;
        }
        return blacklist != lists(stack);
    }

    /** Whether the item is in the filter (any count or components). */
    public boolean lists(ItemStack stack) {
        for (ItemStack entry : filter) {
            if (!entry.isEmpty() && ItemStack.isSameItem(entry, stack)) {
                return true;
            }
        }
        return false;
    }

    /** Extract side: spreads items over its targets in turn (needs a circuit). */
    public boolean spreads() {
        return hasCircuit() && roundRobin;
    }

    void save(CompoundTag tag, RegistryOps<Tag> ops) {
        tag.putBoolean("extract", extract);
        tag.putInt("redstone", redstone.ordinal());
        if (!circuit.isEmpty()) {
            ItemStack.CODEC.encodeStart(ops, circuit).result().ifPresent(item -> tag.put("circuit", item));
        }
        ItemStack.OPTIONAL_CODEC.listOf().encodeStart(ops, filter).result().ifPresent(list -> tag.put("filter", list));
        tag.putBoolean("blacklist", blacklist);
        tag.putBoolean("round_robin", roundRobin);
        tag.putInt("robin", robin);
    }

    void load(CompoundTag tag, RegistryOps<Tag> ops) {
        extract = tag.getBoolean("extract");
        redstone = RedstoneMode.byOrdinal((tag.contains("redstone") ? tag.getInt("redstone") : RedstoneMode.HIGH.ordinal()));
        circuit = tag.contains("circuit") ? ItemStack.CODEC.parse(ops, tag.get("circuit")).result().orElse(ItemStack.EMPTY) : ItemStack.EMPTY;
        List<ItemStack> list = tag.contains("filter")
                ? ItemStack.OPTIONAL_CODEC.listOf().parse(ops, tag.get("filter")).result().orElse(List.of()) : List.of();
        for (int i = 0; i < FILTER_SLOTS; i++) {
            filter.set(i, i < list.size() ? list.get(i) : ItemStack.EMPTY);
        }
        blacklist = tag.getBoolean("blacklist");
        roundRobin = !tag.contains("round_robin") || tag.getBoolean("round_robin");
        robin = tag.getInt("robin");
    }
}
