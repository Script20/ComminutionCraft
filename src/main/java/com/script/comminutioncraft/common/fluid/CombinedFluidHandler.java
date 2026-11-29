package com.script.comminutioncraft.common.fluid;

import java.util.List;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * Several fluid handlers seen as one (a machine's tanks on one face): their tanks one after another; a fill goes into
 * the first that takes it (then the next, with what's left), a drain takes that fluid from each in turn.
 * Stands in for 26.1's {@code CombinedResourceHandler}.
 */
public final class CombinedFluidHandler implements IFluidHandler {
    private final List<? extends IFluidHandler> handlers;

    public CombinedFluidHandler(List<? extends IFluidHandler> handlers) {
        this.handlers = List.copyOf(handlers);
    }

    public CombinedFluidHandler(IFluidHandler... handlers) {
        this(List.of(handlers));
    }

    @Override
    public int getTanks() {
        int tanks = 0;
        for (IFluidHandler handler : handlers) {
            tanks += handler.getTanks();
        }
        return tanks;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        for (IFluidHandler handler : handlers) {
            if (tank < handler.getTanks()) {
                return handler.getFluidInTank(tank);
            }
            tank -= handler.getTanks();
        }
        return FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
        for (IFluidHandler handler : handlers) {
            if (tank < handler.getTanks()) {
                return handler.getTankCapacity(tank);
            }
            tank -= handler.getTanks();
        }
        return 0;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        for (IFluidHandler handler : handlers) {
            if (tank < handler.getTanks()) {
                return handler.isFluidValid(tank, stack);
            }
            tank -= handler.getTanks();
        }
        return false;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (resource.isEmpty()) {
            return 0;
        }
        int filled = 0;
        for (IFluidHandler handler : handlers) {
            if (filled >= resource.getAmount()) {
                break;
            }
            filled += handler.fill(resource.copyWithAmount(resource.getAmount() - filled), action);
        }
        return filled;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty()) {
            return FluidStack.EMPTY;
        }
        int drained = 0;
        for (IFluidHandler handler : handlers) {
            if (drained >= resource.getAmount()) {
                break;
            }
            drained += handler.drain(resource.copyWithAmount(resource.getAmount() - drained), action).getAmount();
        }
        return drained == 0 ? FluidStack.EMPTY : resource.copyWithAmount(drained);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        for (IFluidHandler handler : handlers) {
            FluidStack offered = handler.drain(maxDrain, FluidAction.SIMULATE);
            if (!offered.isEmpty()) {
                return drain(offered.copyWithAmount(maxDrain), action);
            }
        }
        return FluidStack.EMPTY;
    }
}
