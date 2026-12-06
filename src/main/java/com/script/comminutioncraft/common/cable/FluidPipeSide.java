package com.script.comminutioncraft.common.cable;

import com.script.comminutioncraft.common.machine.control.RedstoneMode;
import com.script.comminutioncraft.common.pipe.PipeSide;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * One side of a fluid pipe that touches a block, like the Item Pipe's {@link PipeSide} (owner, 2026-12-06): Insert
 * (default) or Extract (None = the side is cut), the redstone mode for Extract (starts at High) and, with a circuit in,
 * a fluid filter (whitelist or blacklist) of 9 to 32 slots and, on Extract, round robin instead of closest first.
 */
public final class FluidPipeSide {
    boolean extract;
    RedstoneMode redstone = RedstoneMode.HIGH;
    ItemStack circuit = ItemStack.EMPTY;
    /** Entries past what the circuit opens are kept (a bigger circuit brings them back) but not used. */
    final List<FluidStack> filter = new ArrayList<>(Collections.nCopies(PipeSide.FILTER_SLOTS, FluidStack.EMPTY));
    boolean blacklist;
    /** With a circuit: round robin or closest first (the default); a side without a circuit is closest first. */
    boolean roundRobin;
    /** Round robin: which target goes first next time. */
    int robin;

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

    public ItemStack circuit() {
        return circuit;
    }

    public boolean hasCircuit() {
        return PipeSide.isCircuit(circuit);
    }

    /** The filter slots this side's circuit opens (0 without one). */
    public int filterSlots() {
        return PipeSide.filterSlotsFor(circuit);
    }

    public FluidStack filter(int index) {
        return filter.get(index);
    }

    /** Puts in or takes out the circuit; without one the side is back on closest first. */
    void setCircuit(ItemStack stack) {
        circuit = stack;
        if (!hasCircuit()) {
            roundRobin = false;
        }
    }

    /** Whether this side lets the fluid through: always without a circuit, else by its whitelist / blacklist. */
    public boolean passes(FluidStack resource) {
        return !hasCircuit() || blacklist != lists(resource);
    }

    /** Whether the fluid is in the slots the circuit opens (any components). */
    public boolean lists(FluidStack resource) {
        for (int i = 0; i < filterSlots(); i++) {
            FluidStack entry = filter.get(i);
            if (!entry.isEmpty() && entry.getFluid().isSame(resource.getFluid())) {
                return true;
            }
        }
        return false;
    }

    /** Extract side: hands each pull to its targets in turn (needs a circuit). */
    public boolean spreads() {
        return hasCircuit() && roundRobin;
    }

    /** Nothing set (most pipe sides): not saved, so plain pipe runs stay small on disk and in chunk packets. */
    boolean isDefault() {
        return !extract && redstone == RedstoneMode.HIGH && circuit.isEmpty() && !blacklist && !roundRobin
                && filter.stream().allMatch(FluidStack::isEmpty);
    }

    void save(CompoundTag tag, RegistryOps<Tag> ops) {
        tag.putBoolean("extract", extract);
        tag.putInt("redstone", redstone.ordinal());
        if (!circuit.isEmpty()) {
            ItemStack.CODEC.encodeStart(ops, circuit).result().ifPresent(item -> tag.put("circuit", item));
        }
        FluidStack.OPTIONAL_CODEC.listOf().encodeStart(ops, filter).result().ifPresent(list -> tag.put("filter", list));
        tag.putBoolean("blacklist", blacklist);
        tag.putBoolean("round_robin", roundRobin);
        tag.putInt("robin", robin);
    }

    void load(CompoundTag tag, RegistryOps<Tag> ops) {
        extract = tag.getBoolean("extract");
        redstone = RedstoneMode.byOrdinal(tag.contains("redstone") ? tag.getInt("redstone") : RedstoneMode.HIGH.ordinal());
        circuit = tag.contains("circuit") ? ItemStack.CODEC.parse(ops, tag.get("circuit")).result().orElse(ItemStack.EMPTY) : ItemStack.EMPTY;
        List<FluidStack> list = tag.contains("filter")
                ? FluidStack.OPTIONAL_CODEC.listOf().parse(ops, tag.get("filter")).result().orElse(List.of()) : List.of();
        for (int i = 0; i < PipeSide.FILTER_SLOTS; i++) {
            filter.set(i, i < list.size() ? list.get(i) : FluidStack.EMPTY);
        }
        blacklist = tag.getBoolean("blacklist");
        roundRobin = hasCircuit() && tag.getBoolean("round_robin");
        robin = tag.getInt("robin");
    }
}
