package com.script.comminutioncraft.common.energy;

import com.script.comminutioncraft.common.registry.ModDataComponents;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;

/**
 * FE buffer for a machine. Other blocks go through {@link #insert}/{@link #extract} (with their per-call limits);
 * the machine itself uses {@link #consume}/{@link #generate}, which ignore those limits.
 */
public class MachineEnergyStorage extends SimpleEnergyHandler {
    private final Runnable onChanged;

    private final int baseCapacity;
    private final int baseMaxInsert;
    /** FE the machine used so far this tick, and in the whole last tick. */
    private int usedThisTick;
    private int usage;

    public MachineEnergyStorage(int capacity, int maxInsert, int maxExtract, Runnable onChanged) {
        super(capacity, maxInsert, maxExtract);
        this.onChanged = onChanged;
        this.baseCapacity = capacity;
        this.baseMaxInsert = maxInsert;
    }

    /** Scales the buffer and the per-insert limit from the values it was made with (machine upgrades). */
    public void scale(double capacityFactor, double insertFactor) {
        capacity = (int) Math.min(Integer.MAX_VALUE, Math.round(baseCapacity * capacityFactor));
        maxInsert = (int) Math.min(Integer.MAX_VALUE, Math.round(baseMaxInsert * insertFactor));
        if (energy > capacity) {
            set(capacity);
        }
    }

    @Override
    protected void onEnergyChanged(int previousAmount) {
        onChanged.run();
    }

    public int getEnergy() {
        return energy;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getSpace() {
        return capacity - energy;
    }

    /** Most FE other blocks can take out in one go. */
    public int getMaxExtract() {
        return maxExtract;
    }

    /** Puts the stored FE on the item a machine becomes when picked up with the wrench. */
    public void saveTo(DataComponentMap.Builder components) {
        if (energy > 0) {
            components.set(ModDataComponents.STORED_ENERGY.get(), energy);
        }
    }

    /** Restores the FE from the item the machine was placed from, if it has any. */
    public void loadFrom(DataComponentGetter components) {
        Integer saved = components.get(ModDataComponents.STORED_ENERGY.get());
        if (saved != null) {
            set(Math.clamp(saved, 0, capacity));
        }
    }

    /** Uses {@code amount} FE if it's all there; otherwise uses nothing. Call outside of transactions (e.g. in a tick). */
    public boolean consume(int amount) {
        if (energy < amount) {
            return false;
        }
        set(energy - amount);
        usedThisTick += amount;
        return true;
    }

    /** Call at the start of the machine's tick: closes the last tick's count of the FE it used. */
    public void startTick() {
        usage = usedThisTick;
        usedThisTick = 0;
    }

    /** FE the machine itself used last tick (0 while idle). */
    public int getUsage() {
        return usage;
    }

    /** Adds up to {@code amount} FE, returning how much fit. Call outside of transactions (e.g. in a tick). */
    public int generate(int amount) {
        int added = Math.min(getSpace(), amount);
        if (added > 0) {
            set(energy + added);
        }
        return added;
    }
}
