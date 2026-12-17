package com.script.comminutioncraft.common.pipe;

import com.script.comminutioncraft.common.machine.control.RedstoneMode;
import com.script.comminutioncraft.common.registry.ModItems;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;

/**
 * One side of an Item Pipe that touches a block: Insert (default) or Extract (None = the side is cut, see
 * {@link ItemPipeBlock}), the redstone mode for Extract (starts at High), and, with a circuit in, a filter (whitelist
 * or blacklist) whose size the circuit sets (owner, 2026-12-17: nine more per tier, Electronic 9, Plasma 18, Fusion 27, Antimatter 36) and,
 * on Extract, round robin instead of closest first.
 */
public final class PipeSide {
    /** The most filter slots a circuit opens (the Antimatter Circuit's). */
    public static final int FILTER_SLOTS = 36;

    boolean extract;
    RedstoneMode redstone = RedstoneMode.HIGH;
    ItemStack circuit = ItemStack.EMPTY;
    /** Entries past what the circuit opens are kept (a bigger circuit brings them back) but not used. */
    final NonNullList<ItemStack> filter = NonNullList.withSize(FILTER_SLOTS, ItemStack.EMPTY);
    boolean blacklist;
    /**
     * With a circuit: round robin or closest first (the default). A side without a circuit goes back to closest first,
     * so a circuit going in never turns round robin on by itself (owner, 2026-12-05).
     */
    boolean roundRobin;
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

    /** How many filter slots a circuit opens: Electronic 9, Plasma 18, Fusion 27, Antimatter 36; 0 = not a pipe circuit. */
    public static int filterSlotsFor(ItemStack stack) {
        if (stack.is(ModItems.ANTIMATTER_CIRCUIT.get())) {
            return 36;
        } else if (stack.is(ModItems.FUSION_CIRCUIT.get())) {
            return 27;
        } else if (stack.is(ModItems.PLASMA_CIRCUIT.get())) {
            return 18;
        }
        return stack.is(ModItems.ELECTRONIC_CIRCUIT.get()) ? 9 : 0;
    }

    public static boolean isCircuit(ItemStack stack) {
        return filterSlotsFor(stack) > 0;
    }

    public boolean hasCircuit() {
        return isCircuit(circuit);
    }

    /** The filter slots this side's circuit opens (0 without one). */
    public int filterSlots() {
        return filterSlotsFor(circuit);
    }

    /** Puts in or takes out the circuit; without one the side is back on closest first. */
    void setCircuit(ItemStack stack) {
        circuit = stack;
        if (!hasCircuit()) {
            roundRobin = false;
        }
    }

    /** Whether this side lets the item through: always without a circuit, else by its whitelist / blacklist. */
    public boolean passes(ItemStack stack) {
        if (!hasCircuit()) {
            return true;
        }
        return blacklist != lists(stack);
    }

    /** Whether the item is in the slots the circuit opens (any count or components). */
    public boolean lists(ItemStack stack) {
        for (int i = 0; i < filterSlots(); i++) {
            ItemStack entry = filter.get(i);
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
        roundRobin = hasCircuit() && tag.getBoolean("round_robin");
        robin = tag.getInt("robin");
    }
}
