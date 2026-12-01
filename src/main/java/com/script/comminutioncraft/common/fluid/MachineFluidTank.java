package com.script.comminutioncraft.common.fluid;

import com.script.comminutioncraft.common.registry.ModDataComponents;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/**
 * One-fluid tank for a machine. Other blocks go through {@link IFluidHandler} (or the {@link #insertOnly()} /
 * {@link #extractOnly()} views for one-way faces); the machine itself uses {@link #fill(FluidStack, int)} /
 * {@link #drain(int)}, like {@code MachineEnergyStorage}.
 */
public class MachineFluidTank extends FluidTank {
    private final Runnable onChanged;
    private final IFluidHandler insertOnly = new OneWay(true);
    private final IFluidHandler extractOnly = new OneWay(false);

    public MachineFluidTank(int capacity, Predicate<FluidStack> accepts, Runnable onChanged) {
        super(capacity, accepts);
        this.onChanged = onChanged;
    }

    @Override
    protected void onContentsChanged() {
        onChanged.run();
    }

    public int getAmount() {
        return fluid.getAmount();
    }

    /** A copy of what's in the tank. */
    public FluidStack getStack() {
        return fluid.copy();
    }

    /** True if the tank holds (or could start holding) this fluid. */
    public boolean accepts(Fluid type) {
        return isFluidValid(new FluidStack(type, 1));
    }

    /** Adds up to {@code amount} of {@code type}'s fluid, returning how much fit. */
    public int fill(FluidStack type, int amount) {
        if (type.isEmpty() || amount <= 0) {
            return 0;
        }
        return fill(type.copyWithAmount(amount), FluidAction.EXECUTE);
    }

    /** Adds up to {@code amount} of {@code type}, returning how much fit. */
    public int fill(Fluid type, int amount) {
        return fill(new FluidStack(type, 1), amount);
    }

    /** Removes up to {@code amount}, returning how much came out. */
    public int drain(int amount) {
        return amount <= 0 ? 0 : drain(amount, FluidAction.EXECUTE).getAmount();
    }

    /** Replaces the contents (loading, creative tanks). */
    public void set(FluidStack stack) {
        setFluid(stack.isEmpty() ? FluidStack.EMPTY : stack.copyWithAmount(Math.min(stack.getAmount(), capacity)));
        onContentsChanged();
    }

    /** For faces that only take fluid in. */
    public IFluidHandler insertOnly() {
        return insertOnly;
    }

    /** For faces that only give fluid out. */
    public IFluidHandler extractOnly() {
        return extractOnly;
    }

    // ---- Kept on the item when picked up with the wrench ----

    public void saveTo(DataComponentMap.Builder components) {
        if (getAmount() > 0) {
            components.set(ModDataComponents.STORED_FLUID.get(), SimpleFluidContent.copyOf(fluid));
        }
    }

    /** From the placed item's {@code comminutioncraft:stored_fluid}, if it has one. */
    public void loadFrom(@Nullable SimpleFluidContent saved) {
        if (saved != null && !saved.isEmpty()) {
            set(saved.copy());
        }
    }

    private class OneWay implements IFluidHandler {
        private final boolean in;

        OneWay(boolean in) {
            this.in = in;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return MachineFluidTank.this.getFluidInTank(tank);
        }

        @Override
        public int getTankCapacity(int tank) {
            return MachineFluidTank.this.getTankCapacity(tank);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            // what the tank holds, either way: pipes ask this to decide whether to join an Output face (fill() refuses)
            return MachineFluidTank.this.isFluidValid(tank, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return in ? MachineFluidTank.this.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return in ? FluidStack.EMPTY : MachineFluidTank.this.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return in ? FluidStack.EMPTY : MachineFluidTank.this.drain(maxDrain, action);
        }
    }
}
