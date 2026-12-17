package com.script.comminutioncraft.common.cable;

import com.script.comminutioncraft.common.machine.control.RedstoneMode;
import com.script.comminutioncraft.common.pipe.PipeSide;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

/**
 * One side of a fluid pipe that touches a block, like the Item Pipe's {@link PipeSide} (owner, 2026-12-06): Insert
 * (default) or Extract (None = the side is cut), the redstone mode for Extract (starts at High) and, with a circuit in,
 * a fluid filter (whitelist or blacklist) of 9 to 36 slots and, on Extract, round robin instead of closest first.
 */
public final class FluidPipeSide {
    boolean extract;
    RedstoneMode redstone = RedstoneMode.HIGH;
    ItemStack circuit = ItemStack.EMPTY;
    /** Entries past what the circuit opens are kept (a bigger circuit brings them back) but not used. */
    final List<FluidResource> filter = new ArrayList<>(Collections.nCopies(PipeSide.FILTER_SLOTS, FluidResource.EMPTY));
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

    public FluidResource filter(int index) {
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
    public boolean passes(FluidResource resource) {
        return !hasCircuit() || blacklist != lists(resource);
    }

    /** Whether the fluid is in the slots the circuit opens (any components). */
    public boolean lists(FluidResource resource) {
        for (int i = 0; i < filterSlots(); i++) {
            FluidResource entry = filter.get(i);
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
                && filter.stream().allMatch(FluidResource::isEmpty);
    }

    void save(ValueOutput output) {
        output.putBoolean("extract", extract);
        output.putInt("redstone", redstone.ordinal());
        if (!circuit.isEmpty()) {
            output.store("circuit", ItemStack.CODEC, circuit);
        }
        output.store("filter", FluidResource.OPTIONAL_CODEC.listOf(), filter);
        output.putBoolean("blacklist", blacklist);
        output.putBoolean("round_robin", roundRobin);
        output.putInt("robin", robin);
    }

    void load(ValueInput input) {
        extract = input.getBooleanOr("extract", false);
        redstone = RedstoneMode.byOrdinal(input.getIntOr("redstone", RedstoneMode.HIGH.ordinal()));
        circuit = input.read("circuit", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        List<FluidResource> list = input.read("filter", FluidResource.OPTIONAL_CODEC.listOf()).orElse(List.of());
        for (int i = 0; i < PipeSide.FILTER_SLOTS; i++) {
            filter.set(i, i < list.size() ? list.get(i) : FluidResource.EMPTY);
        }
        blacklist = input.getBooleanOr("blacklist", false);
        roundRobin = hasCircuit() && input.getBooleanOr("round_robin", false);
        robin = input.getIntOr("robin", 0);
    }
}
