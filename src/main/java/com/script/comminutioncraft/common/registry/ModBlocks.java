package com.script.comminutioncraft.common.registry;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.cable.EnergyCableBlock;
import com.script.comminutioncraft.common.cable.FluidPipeBlock;
import com.script.comminutioncraft.common.machine.AtmosphericWaterGeneratorBlock;
import com.script.comminutioncraft.common.machine.CircuitAssemblerBlock;
import com.script.comminutioncraft.common.machine.CoalGranulatorBlock;
import com.script.comminutioncraft.common.machine.CoalSmelterBlock;
import com.script.comminutioncraft.common.machine.ElectricGeneratorBlock;
import com.script.comminutioncraft.common.machine.ElectricGranulatorBlock;
import com.script.comminutioncraft.common.machine.ElectricSmelterBlock;
import com.script.comminutioncraft.common.machine.ElectrolyserBlock;
import com.script.comminutioncraft.common.machine.EnergyBatteryBlock;
import com.script.comminutioncraft.common.machine.FluidTankBlock;
import com.script.comminutioncraft.common.machine.MachineBlock;
import com.script.comminutioncraft.common.machine.MhdGeneratorBlock;
import com.script.comminutioncraft.common.machine.OreWasherBlock;
import com.script.comminutioncraft.common.machine.PlasmaGeneratorBlock;
import com.script.comminutioncraft.common.machine.PlasmaGranulatorBlock;
import com.script.comminutioncraft.common.machine.PlasmaSmelterBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** PORT: stages 2-3 have tiers 1-3; tier 4-6 blocks, factories, miners, pipes, creative blocks, stone and wood come back with their stages. */
public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ComminutionCraft.MODID);

    // Tier 1 (coal)
    public static final DeferredBlock<CoalGranulatorBlock> COAL_GRANULATOR = BLOCKS.registerBlock(
            "coal_granulator", CoalGranulatorBlock::new, tier1MachineProperties());

    public static final DeferredBlock<CoalSmelterBlock> COAL_SMELTER = BLOCKS.registerBlock(
            "coal_smelter", CoalSmelterBlock::new, tier1MachineProperties());

    // Tier 2 (electric)
    public static final DeferredBlock<ElectricGranulatorBlock> ELECTRIC_GRANULATOR = BLOCKS.registerBlock(
            "electric_granulator", ElectricGranulatorBlock::new, tier2MachineProperties());

    public static final DeferredBlock<ElectricSmelterBlock> ELECTRIC_SMELTER = BLOCKS.registerBlock(
            "electric_smelter", ElectricSmelterBlock::new, tier2MachineProperties());

    public static final DeferredBlock<ElectricGeneratorBlock> ELECTRIC_GENERATOR = BLOCKS.registerBlock(
            "electric_generator", ElectricGeneratorBlock::new, tier2MachineProperties());

    public static final DeferredBlock<EnergyBatteryBlock> ENERGY_BATTERY = BLOCKS.registerBlock(
            "energy_battery", properties -> new EnergyBatteryBlock(properties, () -> ModBlockEntities.ENERGY_BATTERY.get()),
            tier2MachineProperties());

    public static final DeferredBlock<EnergyCableBlock> ENERGY_CABLE = BLOCKS.registerBlock(
            "energy_cable", properties -> new EnergyCableBlock(properties, EnergyCableBlock.ENERGY_CABLE_RATE), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(0.5F)
                    .sound(SoundType.COPPER)
                    .noOcclusion());

    // Tier 3 (plasma). Power chain: water generator -> electrolyser -> plasma generator -> MHD generator
    public static final DeferredBlock<AtmosphericWaterGeneratorBlock> ATMOSPHERIC_WATER_GENERATOR = BLOCKS.registerBlock(
            "atmospheric_water_generator", AtmosphericWaterGeneratorBlock::new, tier2MachineProperties());

    public static final DeferredBlock<ElectrolyserBlock> ELECTROLYSER = BLOCKS.registerBlock(
            "electrolyser", ElectrolyserBlock::new, tier2MachineProperties());

    public static final DeferredBlock<MhdGeneratorBlock> MHD_GENERATOR = BLOCKS.registerBlock(
            "mhd_generator", MhdGeneratorBlock::new, tier2MachineProperties());

    public static final DeferredBlock<PlasmaGeneratorBlock> PLASMA_GENERATOR = BLOCKS.registerBlock(
            "plasma_generator", PlasmaGeneratorBlock::new, tier2MachineProperties());

    public static final DeferredBlock<PlasmaGranulatorBlock> PLASMA_GRANULATOR = BLOCKS.registerBlock(
            "plasma_granulator", PlasmaGranulatorBlock::new, tier2MachineProperties());

    public static final DeferredBlock<PlasmaSmelterBlock> PLASMA_SMELTER = BLOCKS.registerBlock(
            "plasma_smelter", PlasmaSmelterBlock::new, tier2MachineProperties());

    public static final DeferredBlock<CircuitAssemblerBlock> CIRCUIT_ASSEMBLER = BLOCKS.registerBlock(
            "circuit_assembler", CircuitAssemblerBlock::new, tier2MachineProperties());

    public static final DeferredBlock<OreWasherBlock> ORE_WASHER = BLOCKS.registerBlock(
            "ore_washer", OreWasherBlock::new, tier2MachineProperties());

    public static final DeferredBlock<EnergyBatteryBlock> PLASMA_ENERGY_BATTERY = BLOCKS.registerBlock(
            "plasma_energy_battery", properties -> new EnergyBatteryBlock(properties, () -> ModBlockEntities.PLASMA_ENERGY_BATTERY.get()),
            tier2MachineProperties());

    /** A pipe for plasma only (faster than a Fluid Pipe); never joins Fluid Pipes or cables. */
    public static final DeferredBlock<FluidPipeBlock> PLASMA_CABLE = BLOCKS.registerBlock(
            "plasma_cable", properties -> new FluidPipeBlock(properties, FluidPipeBlock.PLASMA_CABLE_RATE,
                    stack -> stack.is(ModFluids.PLASMA_TYPE.get()), () -> new FluidStack(ModFluids.PLASMA.get(), 1)),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_MAGENTA)
                    .strength(0.5F)
                    .sound(SoundType.COPPER)
                    .noOcclusion());

    public static final DeferredBlock<FluidPipeBlock> FLUID_PIPE = BLOCKS.registerBlock(
            "fluid_pipe", properties -> new FluidPipeBlock(properties, FluidPipeBlock.FLUID_PIPE_RATE), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(0.5F)
                    .sound(SoundType.COPPER)
                    .noOcclusion());

    /** See-through (cutout) window, so it mustn't hide its neighbours' faces or suffocate. */
    public static final DeferredBlock<FluidTankBlock> FLUID_TANK = BLOCKS.registerBlock(
            "fluid_tank", FluidTankBlock::new, tier2MachineProperties()
                    .noOcclusion()
                    .isViewBlocking((state, level, pos) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .isRedstoneConductor((state, level, pos) -> false));

    /** Same feel as a vanilla furnace: needs a pickaxe, glows while burning. */
    private static BlockBehaviour.Properties tier1MachineProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .requiresCorrectToolForDrops()
                .strength(3.5F)
                .lightLevel(state -> state.getValue(MachineBlock.LIT) ? 13 : 0);
    }

    /** Metal machines: needs a pickaxe, softer glow while running. */
    private static BlockBehaviour.Properties tier2MachineProperties() {
        return BlockBehaviour.Properties.of()
                .mapColor(MapColor.METAL)
                .requiresCorrectToolForDrops()
                .strength(3.5F)
                .sound(SoundType.METAL)
                .lightLevel(state -> state.getValue(MachineBlock.LIT) ? 9 : 0);
    }

    private ModBlocks() {}
}
