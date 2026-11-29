package com.script.comminutioncraft.common.cable;

import com.script.comminutioncraft.common.config.ConfigInt;
import com.script.comminutioncraft.common.config.MachineConfig;
import com.script.comminutioncraft.common.registry.ModFluids;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * A fluid conduit; fluid moves through {@link PipeFluidHandler}. The Fluid Pipe carries any fluid, the Plasma Cable
 * only plasma (and faster). A pipe connects to any block with a fluid handler on that side that can hold something it
 * carries (so a Plasma Cable ignores a water generator), but never to another kind of conduit.
 */
public class FluidPipeBlock extends ConduitBlock {
    /** Fluid Pipe: any fluid. */
    public static final ConfigInt FLUID_PIPE_RATE = MachineConfig.CABLES_FLUID_PIPE;
    /** Plasma Cable: plasma only. */
    /** Tier 5 Magnetic Conduit (antimatter only). */
    public static final ConfigInt MAGNETIC_CONDUIT_RATE = MachineConfig.CABLES_MAGNETIC_CONDUIT;
    public static final ConfigInt PLASMA_CABLE_RATE = MachineConfig.CABLES_PLASMA_CABLE;

    private final IntSupplier transferRate;
    private final Predicate<FluidStack> carries;
    /** A fluid this pipe carries, used to ask neighbours whether they could hold it (EMPTY = any fluid). */
    private final Supplier<FluidStack> sample;

    public FluidPipeBlock(Properties properties, IntSupplier transferRate, Predicate<FluidStack> carries,
                          Supplier<FluidStack> sample) {
        super(properties);
        this.transferRate = transferRate;
        this.carries = carries;
        this.sample = sample;
    }

    /** A pipe for any fluid. */
    public FluidPipeBlock(Properties properties, IntSupplier transferRate) {
        this(properties, transferRate, resource -> !ModFluids.isAntimatter(resource),
                () -> FluidStack.EMPTY);
    }

    /** Most mB one insert carries. */
    public int getTransferRate() {
        return transferRate.getAsInt();
    }

    public boolean carries(FluidStack resource) {
        return carries.test(resource);
    }

    @Override
    protected boolean connectsTo(Level level, BlockPos neighbourPos, Direction side) {
        if (level.getBlockState(neighbourPos).getBlock() instanceof ConduitBlock) {
            return false;
        }
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, neighbourPos, side);
        if (handler == null) {
            return false;
        }
        FluidStack fluid = sample.get();
        if (fluid.isEmpty()) {
            return true;
        }
        for (int i = 0; i < handler.getTanks(); i++) {
            if (handler.isFluidValid(i, fluid)) {
                return true;
            }
        }
        return false;
    }
}
