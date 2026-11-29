package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.config.ConfigInt;
import com.script.comminutioncraft.common.config.MachineConfig;
import com.script.comminutioncraft.common.fluid.MachineFluidTank;
import com.script.comminutioncraft.common.machine.control.SideMode;
import com.script.comminutioncraft.common.registry.ModDataComponents;
import com.script.comminutioncraft.common.registry.ModFluids;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/**
 * A tier-3 processing machine that also uses plasma (the Circuit Assembler): the electric machine plus a plasma tank.
 * Each operation needs {@link #getPlasmaPerOperation()} mB of plasma on top of its FE; without either it pauses
 * (progress kept). Plasma comes in through Input faces (pipes, tanks, a Plasma Generator's Output face), like items do.
 * The other tier-3 machines run on FE alone.
 */
public abstract class PlasmaMachineBlockEntity extends ElectricMachineBlockEntity {
    public static final ConfigInt PLASMA_CAPACITY = MachineConfig.CIRCUIT_ASSEMBLER_PLASMA_CAPACITY;

    // ContainerData indices after the electric machine's (plasma fits in one 16-bit slot)
    public static final int DATA_PLASMA = ElectricMachineBlockEntity.DATA_COUNT;
    public static final int DATA_PLASMA_CAPACITY = DATA_PLASMA + 1;
    public static final int DATA_COUNT = DATA_PLASMA_CAPACITY + 1;

    private final MachineFluidTank tank = new MachineFluidTank(PLASMA_CAPACITY.get(),
            resource -> resource.is(ModFluids.PLASMA_TYPE.get()), this::setChanged);

    protected PlasmaMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, TIER3_ENERGY_CAPACITY.get(), TIER3_MAX_ENERGY_INPUT.get());
    }

    /** mB of plasma one operation uses (taken when it finishes). */
    protected abstract int getPlasmaPerOperation();

    public MachineFluidTank getTank() {
        return tank;
    }

    /** The fluid capability on a face: plasma goes in through Input faces; nothing comes out. */
    public @Nullable IFluidHandler getFluidHandler(@Nullable Direction side) {
        if (side == null) {
            return tank;
        }
        return sideMode(side) == SideMode.INPUT ? tank.insertOnly() : null;
    }

    @Override
    protected Collection<Fluid> consumedFluids() {
        return List.of(ModFluids.PLASMA.get());
    }

    @Override
    protected boolean hasOperationResources() {
        return tank.getAmount() >= fluidCost(ModFluids.PLASMA.get(), getPlasmaPerOperation());
    }

    @Override
    protected void onOperationDone() {
        tank.drain(fluidCost(ModFluids.PLASMA.get(), getPlasmaPerOperation()));
    }

    @Override
    protected int getData(int index) {
        return switch (index) {
            case DATA_PLASMA -> tank.getAmount();
            case DATA_PLASMA_CAPACITY -> tank.getCapacity();
            default -> super.getData(index);
        };
    }

    @Override
    protected int getDataCount() {
        return DATA_COUNT;
    }

    // ---- Wrench pickup keeps the plasma too ----

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        tank.saveTo(components);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        tank.loadFrom(components.get(ModDataComponents.STORED_FLUID.get()));
    }

    // ---- Saving ----

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tank.readFromNBT(registries, tag.getCompound("plasma"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("plasma", tank.writeToNBT(registries, new CompoundTag()));
    }
}
