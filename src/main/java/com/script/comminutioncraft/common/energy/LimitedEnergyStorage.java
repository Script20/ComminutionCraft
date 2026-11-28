package com.script.comminutioncraft.common.energy;

import net.neoforged.neoforge.energy.IEnergyStorage;

/** A view of another FE store that caps what goes in / out per call (0 = that way is shut). 26.1's LimitingEnergyHandler. */
public record LimitedEnergyStorage(IEnergyStorage delegate, int maxInsert, int maxExtract) implements IEnergyStorage {
    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
        return maxInsert <= 0 ? 0 : delegate.receiveEnergy(Math.min(toReceive, maxInsert), simulate);
    }

    @Override
    public int extractEnergy(int toExtract, boolean simulate) {
        return maxExtract <= 0 ? 0 : delegate.extractEnergy(Math.min(toExtract, maxExtract), simulate);
    }

    @Override
    public int getEnergyStored() {
        return delegate.getEnergyStored();
    }

    @Override
    public int getMaxEnergyStored() {
        return delegate.getMaxEnergyStored();
    }

    @Override
    public boolean canExtract() {
        return maxExtract > 0;
    }

    @Override
    public boolean canReceive() {
        return maxInsert > 0;
    }
}
