package com.script.comminutioncraft.common.cable;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

/**
 * What a cable exposes as its FE capability. Cables store nothing: energy inserted into any cable is handed
 * straight to every FE block on the same network (except the one it came from), split evenly.
 * A whole network carries at most {@code transferRate} FE per tick, however many blocks push into it
 * (see {@link CableNetworks.Network#budget}); the rate comes from the cable block ({@link EnergyCableBlock}).
 * Simulated inserts ask the targets with simulate too and use up none of the budget.
 */
public record CableEnergyHandler(Level level, BlockPos pos, @Nullable Direction side, int transferRate) implements IEnergyStorage {
    @Override
    public int receiveEnergy(int amount, boolean simulate) {
        if (amount <= 0 || level.isClientSide()) {
            return 0;
        }
        CableNetworks.Network network = CableNetworks.get(level, pos);
        if (network.busy) {
            return 0;
        }
        network.busy = true;
        try {
            CableNetworks.TickBudget budget = network.budget;
            int offered = Math.min(amount, budget.remaining(level.getGameTime(), transferRate));
            if (offered <= 0) {
                return 0;
            }
            List<IEnergyStorage> targets = findTargets(network);
            int remaining = offered;
            for (int i = 0; i < targets.size() && remaining > 0; i++) {
                // Even split; whatever one target refuses is offered to the ones after it.
                int share = Math.ceilDiv(remaining, targets.size() - i);
                remaining -= targets.get(i).receiveEnergy(share, simulate);
            }
            int moved = offered - remaining;
            if (!simulate) {
                budget.use(level.getGameTime(), moved);
            }
            return moved;
        } finally {
            network.busy = false;
        }
    }

    private List<IEnergyStorage> findTargets(CableNetworks.Network network) {
        BlockPos source = side != null ? pos.relative(side) : null;
        List<IEnergyStorage> targets = new ArrayList<>();
        for (CableNetworks.Endpoint endpoint : network.endpoints()) {
            if (endpoint.pos().equals(source) || !level.isLoaded(endpoint.pos())) {
                continue;
            }
            IEnergyStorage handler = level.getCapability(Capabilities.EnergyStorage.BLOCK, endpoint.pos(), endpoint.face());
            if (handler != null && !(handler instanceof CableEnergyHandler) && handler.canReceive()) {
                targets.add(handler);
            }
        }
        return targets;
    }

    @Override
    public int extractEnergy(int amount, boolean simulate) {
        return 0;
    }

    @Override
    public int getEnergyStored() {
        return 0;
    }

    @Override
    public int getMaxEnergyStored() {
        return transferRate;
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public boolean canReceive() {
        return true;
    }
}
