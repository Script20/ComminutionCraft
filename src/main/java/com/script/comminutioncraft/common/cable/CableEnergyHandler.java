package com.script.comminutioncraft.common.cable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

/**
 * What a cable exposes as its FE capability. Cables store nothing: energy inserted into any cable is handed
 * straight to the FE blocks on the same network (except the one it came from), split evenly between those with room:
 * whatever one can't take goes to the others.
 * A whole network carries at most {@code transferRate} FE per tick, however many blocks push into it
 * (see {@link CableNetworks.Network#budget}); the rate comes from the cable block ({@link EnergyCableBlock}).
 */
public record CableEnergyHandler(Level level, BlockPos pos, @Nullable Direction side, int transferRate) implements EnergyHandler {
    @Override
    public long getAmountAsLong() {
        return 0;
    }

    @Override
    public long getCapacityAsLong() {
        return transferRate;
    }

    @Override
    public int insert(int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        if (amount == 0 || level.isClientSide()) {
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
            List<Target> targets = findTargets(network, offered, transaction);
            int remaining = offered;
            for (int i = 0; i < targets.size() && remaining > 0; i++) {
                // Even split, least room first: whatever a nearly full block can't take is shared among the ones after it.
                Target target = targets.get(i);
                int share = Math.min(target.room(), Math.ceilDiv(remaining, targets.size() - i));
                remaining -= target.handler().insert(share, transaction);
            }
            int moved = offered - remaining;
            budget.use(level.getGameTime(), moved, transaction);
            return moved;
        } finally {
            network.busy = false;
        }
    }

    /** A block that can take up to {@code room} of what's offered. */
    private record Target(EnergyHandler handler, int room) {}

    /** The blocks that can take some of {@code offered}, least room first. */
    private List<Target> findTargets(CableNetworks.Network network, int offered, TransactionContext transaction) {
        BlockPos source = side != null ? pos.relative(side) : null;
        List<Target> targets = new ArrayList<>();
        for (CableNetworks.Endpoint endpoint : network.endpoints()) {
            if (endpoint.pos().equals(source) || !level.isLoaded(endpoint.pos())) {
                continue;
            }
            EnergyHandler handler = level.getCapability(Capabilities.Energy.BLOCK, endpoint.pos(), endpoint.face());
            if (handler == null || handler instanceof CableEnergyHandler) {
                continue;
            }
            int room;
            try (Transaction probe = Transaction.open(transaction)) { // only asks: never committed
                room = handler.insert(offered, probe);
            }
            if (room > 0) {
                targets.add(new Target(handler, room));
            }
        }
        targets.sort(Comparator.comparingInt(Target::room));
        return targets;
    }

    @Override
    public int extract(int amount, TransactionContext transaction) {
        return 0;
    }
}
