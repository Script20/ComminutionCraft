package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.registry.ModBlockEntities;
import com.script.comminutioncraft.common.util.Transfer;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Creative Fluid Tank (creative only, no recipe): endless fluid of the kind picked in its GUI. It stays full, pushes
 * up to a full tank's worth out of every face each tick, and anything can drain it (it refills straight away). It
 * takes nothing in. Built on the Fluid Tank, so the same renderer draws its contents.
 */
public class CreativeFluidTankBlockEntity extends FluidTankBlockEntity implements MenuProvider {
    /** Index 0 in the GUI is "no fluid"; data slot: the picked fluid's position in {@link #fluids()} + 1, or 0. */
    public static final int DATA_FLUID = 0;
    public static final int DATA_COUNT = 1;

    private static @Nullable List<Fluid> fluids;
    private @Nullable Fluid fluid;

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return fluid == null ? 0 : fluids().indexOf(fluid) + 1;
        }

        @Override
        public void set(int index, int value) {}

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public CreativeFluidTankBlockEntity(BlockPos pos, BlockState state) {
        // any fluid, antimatter included (it's creative): it only ever pushes out, so containment still decides
        super(ModBlockEntities.CREATIVE_FLUID_TANK.get(), pos, state, CAPACITY.get(), resource -> true);
    }

    /** Every fluid that can be picked: the still form of every registered fluid, in registry order (same on both sides). */
    public static List<Fluid> fluids() {
        if (fluids == null) {
            fluids = BuiltInRegistries.FLUID.stream()
                    .filter(f -> f != Fluids.EMPTY && f.isSource(f.defaultFluidState()))
                    .toList();
        }
        return fluids;
    }

    public @Nullable Fluid getFluid() {
        return fluid;
    }

    /** Picks the fluid it makes (null = none) and fills (or empties) the tank to match. */
    public void setFluid(@Nullable Fluid picked) {
        fluid = picked;
        getTank().drain(CAPACITY.get());
        refill();
        setChanged();
    }

    private void refill() {
        if (fluid != null) {
            getTank().fill(fluid, CAPACITY.get());
        }
    }

    /** Every face (and "no side") can drain it; nothing goes in. */
    @Override
    public @Nullable IFluidHandler getFluidHandler(@Nullable Direction side) {
        return side == null ? getTank() : getTank().extractOnly();
    }

    @Override
    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        refill();
        if (fluid != null) {
            for (Direction direction : Direction.values()) {
                IFluidHandler target = level.getCapability(Capabilities.FluidHandler.BLOCK, pos.relative(direction), direction.getOpposite());
                if (target != null) {
                    Transfer.fluid(getTank(), target, CAPACITY.get());
                    refill();
                }
            }
        }
        super.serverTick(level, pos, state); // client sync, comparator
        refill();
    }

    // ---- Saving: which fluid it makes ----

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        fluid = Optional.of(tag.getString("creative_fluid"))
                .filter(id -> !id.isEmpty())
                .map(ResourceLocation::tryParse)
                .flatMap(id -> id == null ? Optional.empty() : BuiltInRegistries.FLUID.getOptional(id))
                .orElse(null);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (fluid != null) {
            tag.putString("creative_fluid", BuiltInRegistries.FLUID.getKey(fluid).toString());
        }
    }

    // ---- GUI: the fluid picker ----

    @Override
    public Component getDisplayName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new CreativeFluidTankMenu(containerId, inventory, this, dataAccess);
    }
}
