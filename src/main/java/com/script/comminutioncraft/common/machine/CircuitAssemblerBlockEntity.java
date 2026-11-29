package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.config.ConfigInt;
import com.script.comminutioncraft.common.config.MachineConfig;
import com.script.comminutioncraft.common.fluid.CombinedFluidHandler;
import com.script.comminutioncraft.common.fluid.MachineFluidTank;
import com.script.comminutioncraft.common.machine.control.SideMode;
import com.script.comminutioncraft.common.recipe.AssemblingRecipe;
import com.script.comminutioncraft.common.registry.ModBlockEntities;
import com.script.comminutioncraft.common.registry.ModFluids;
import com.script.comminutioncraft.common.registry.ModMenus;
import com.script.comminutioncraft.common.registry.ModRecipes;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Tier 3 Circuit Assembler: stamps an Electronic Circuit into a Plasma Circuit ({@code comminutioncraft:assembling}
 * recipes). Each one takes 100 ticks at 20 FE/t (2,000 FE) and 100 mB of plasma.
 */
public class CircuitAssemblerBlockEntity extends PlasmaMachineBlockEntity {
    public static final ConfigInt PROCESS_TIME = MachineConfig.CIRCUIT_ASSEMBLER_PROCESS_TIME;
    public static final ConfigInt ENERGY_PER_TICK = MachineConfig.CIRCUIT_ASSEMBLER_ENERGY_PER_TICK;
    public static final ConfigInt PLASMA_PER_OPERATION = MachineConfig.CIRCUIT_ASSEMBLER_PLASMA_PER_OPERATION;
    public static final ConfigInt ANTIMATTER_CAPACITY = MachineConfig.CIRCUIT_ASSEMBLER_ANTIMATTER_CAPACITY;

    // ContainerData indices after the plasma machine's
    public static final int DATA_ANTIMATTER = PlasmaMachineBlockEntity.DATA_COUNT;
    public static final int DATA_ANTIMATTER_CAPACITY = DATA_ANTIMATTER + 1;
    public static final int DATA_COUNT = DATA_ANTIMATTER_CAPACITY + 1;

    /** Antimatter for recipes that ask for it (the Antimatter Circuit); fills through Input faces like the plasma. */
    private final MachineFluidTank antimatter = new MachineFluidTank(ANTIMATTER_CAPACITY.get(), ModFluids::isAntimatter, this::setChanged);
    private final IFluidHandler inputFaces = new CombinedFluidHandler(getTank().insertOnly(), antimatter.insertOnly());
    private final IFluidHandler allTanks = new CombinedFluidHandler(getTank(), antimatter);

    private final RecipeManager.CachedCheck<SingleRecipeInput, AssemblingRecipe> recipeCheck =
            RecipeManager.createCheck(ModRecipes.ASSEMBLING_TYPE.get());

    public CircuitAssemblerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CIRCUIT_ASSEMBLER.get(), pos, state);
    }

    @Override
    protected int getProcessTime() {
        return PROCESS_TIME.get();
    }

    @Override
    protected int getEnergyPerTick() {
        return ENERGY_PER_TICK.get();
    }

    @Override
    protected int getPlasmaPerOperation() {
        return PLASMA_PER_OPERATION.get();
    }

    @Override
    protected Optional<RecipeHolder<AssemblingRecipe>> findRecipe(ServerLevel level, ItemStack input) {
        return recipeCheck.getRecipeFor(new SingleRecipeInput(input), level);
    }

    public MachineFluidTank getAntimatter() {
        return antimatter;
    }

    private static int antimatterFor(RecipeHolder<? extends Recipe<SingleRecipeInput>> recipe) {
        return recipe != null && recipe.value() instanceof AssemblingRecipe assembling ? assembling.getAntimatter() : 0;
    }

    @Override
    protected Collection<Fluid> consumedFluids() {
        return List.of(ModFluids.PLASMA.get(), ModFluids.ANTIMATTER.get());
    }

    @Override
    protected boolean hasOperationResources(RecipeHolder<? extends Recipe<SingleRecipeInput>> recipe) {
        return hasOperationResources() && antimatter.getAmount() >= fluidCost(ModFluids.ANTIMATTER.get(), antimatterFor(recipe));
    }

    @Override
    protected void onOperationDone(RecipeHolder<? extends Recipe<SingleRecipeInput>> recipe) {
        super.onOperationDone(recipe);
        int used = fluidCost(ModFluids.ANTIMATTER.get(), antimatterFor(recipe));
        if (used > 0) {
            antimatter.drain(used);
        }
    }

    /** Plasma and antimatter both go in through Input faces. */
    @Override
    public @Nullable IFluidHandler getFluidHandler(@Nullable Direction side) {
        if (side == null) {
            return allTanks;
        }
        return sideMode(side) == SideMode.INPUT ? inputFaces : null;
    }

    @Override
    protected int getData(int index) {
        return switch (index) {
            case DATA_ANTIMATTER -> antimatter.getAmount();
            case DATA_ANTIMATTER_CAPACITY -> antimatter.getCapacity();
            default -> super.getData(index);
        };
    }

    @Override
    protected int getDataCount() {
        return DATA_COUNT;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        antimatter.readFromNBT(registries, tag.getCompound("antimatter"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("antimatter", antimatter.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.comminutioncraft.circuit_assembler");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new PlasmaMachineMenu(ModMenus.CIRCUIT_ASSEMBLER.get(), containerId, inventory, this, dataAccess);
    }
}
