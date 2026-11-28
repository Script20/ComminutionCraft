package com.script.comminutioncraft.common.energy;

import com.script.comminutioncraft.common.registry.ModDataComponents;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.energy.EnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * FE buffer for a machine. Other blocks go through {@link #receiveEnergy}/{@link #extractEnergy} (with their per-call
 * limits); the machine itself uses {@link #consume}/{@link #generate}, which ignore those limits.
 */
public class MachineEnergyStorage extends EnergyStorage {
    private final Runnable onChanged;

    private final int baseCapacity;
    private final int baseMaxInsert;

    public MachineEnergyStorage(int capacity, int maxInsert, int maxExtract, Runnable onChanged) {
        super(capacity, maxInsert, maxExtract);
        this.onChanged = onChanged;
        this.baseCapacity = capacity;
        this.baseMaxInsert = maxInsert;
    }

    /** Scales the buffer and the per-insert limit from the values it was made with (machine upgrades). */
    public void scale(double capacityFactor, double insertFactor) {
        capacity = (int) Math.min(Integer.MAX_VALUE, Math.round(baseCapacity * capacityFactor));
        maxReceive = (int) Math.min(Integer.MAX_VALUE, Math.round(baseMaxInsert * insertFactor));
        if (energy > capacity) {
            set(capacity);
        }
    }

    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
        int received = super.receiveEnergy(toReceive, simulate);
        if (received > 0 && !simulate) {
            onChanged.run();
        }
        return received;
    }

    @Override
    public int extractEnergy(int toExtract, boolean simulate) {
        int extracted = super.extractEnergy(toExtract, simulate);
        if (extracted > 0 && !simulate) {
            onChanged.run();
        }
        return extracted;
    }

    /** Sets the stored FE directly (loading, the machine's own bookkeeping). */
    public void set(int amount) {
        int clamped = Mth.clamp(amount, 0, capacity);
        if (clamped != energy) {
            energy = clamped;
            onChanged.run();
        }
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

    /** Most FE other blocks can put in with one call. */
    public int getMaxInsert() {
        return maxReceive;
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

    /** Restores the FE from the item the machine was placed from ({@code comminutioncraft:stored_energy}), if it has any. */
    public void loadFrom(@Nullable Integer saved) {
        if (saved != null) {
            set(saved);
        }
    }

    /** Uses {@code amount} FE if it's all there; otherwise uses nothing. */
    public boolean consume(int amount) {
        if (energy < amount) {
            return false;
        }
        set(energy - amount);
        return true;
    }

    /** Adds up to {@code amount} FE, returning how much fit. */
    public int generate(int amount) {
        int added = Math.min(getSpace(), amount);
        if (added > 0) {
            set(energy + added);
        }
        return added;
    }
}
