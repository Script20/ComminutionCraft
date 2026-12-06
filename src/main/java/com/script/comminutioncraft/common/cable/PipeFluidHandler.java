package com.script.comminutioncraft.common.cable;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/**
 * What a pipe exposes as its fluid capability. Like {@link CableEnergyHandler}, pipes store nothing: fluid inserted
 * into any pipe is handed straight to every fluid block on the same network (except the one it came from) that
 * accepts that fluid, split evenly. Different fluids never mix because nothing waits inside the pipe.
 * Each insert carries at most the pipe block's transfer rate, and only fluids that pipe carries (see {@link FluidPipeBlock}),
 * and only into Insert sides whose filter lets it through ({@link FluidPipeBlockEntity#takes}).
 */
public record PipeFluidHandler(Level level, BlockPos pos, @Nullable Direction side, FluidPipeBlock pipe) implements IFluidHandler {
    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
        return pipe.getTransferRate();
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return pipe.carries(stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (resource.isEmpty() || level.isClientSide() || !pipe.carries(resource)) {
            return 0;
        }
        CableNetworks.Network network = CableNetworks.get(level, pos);
        if (network.busy) {
            return 0;
        }
        network.busy = true;
        try {
            List<IFluidHandler> targets = findTargets(network, resource);
            int offered = Math.min(resource.getAmount(), pipe.getTransferRate());
            int remaining = offered;
            for (int i = 0; i < targets.size() && remaining > 0; i++) {
                // Even split; whatever one target refuses is offered to the ones after it.
                int share = Math.ceilDiv(remaining, targets.size() - i);
                remaining -= targets.get(i).fill(resource.copyWithAmount(share), action);
            }
            return offered - remaining;
        } finally {
            network.busy = false;
        }
    }

    private List<IFluidHandler> findTargets(CableNetworks.Network network, FluidStack resource) {
        BlockPos source = side != null ? pos.relative(side) : null;
        List<IFluidHandler> targets = new ArrayList<>();
        for (CableNetworks.Endpoint endpoint : network.endpoints()) {
            if (endpoint.pos().equals(source) || !level.isLoaded(endpoint.pos())
                    || !FluidPipeBlockEntity.takes(level, endpoint.pos().relative(endpoint.face()), endpoint.face().getOpposite(), resource)) {
                continue;
            }
            IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, endpoint.pos(), endpoint.face());
            if (handler != null && !(handler instanceof PipeFluidHandler)) {
                targets.add(handler);
            }
        }
        return targets;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return FluidStack.EMPTY;
    }
}
