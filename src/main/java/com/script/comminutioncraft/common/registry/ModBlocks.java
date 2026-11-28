package com.script.comminutioncraft.common.registry;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.cable.EnergyCableBlock;
import com.script.comminutioncraft.common.machine.CoalGranulatorBlock;
import com.script.comminutioncraft.common.machine.CoalSmelterBlock;
import com.script.comminutioncraft.common.machine.ElectricGeneratorBlock;
import com.script.comminutioncraft.common.machine.ElectricGranulatorBlock;
import com.script.comminutioncraft.common.machine.ElectricSmelterBlock;
import com.script.comminutioncraft.common.machine.EnergyBatteryBlock;
import com.script.comminutioncraft.common.machine.MachineBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** PORT: stage 2 has tiers 1-2; tier 3-6 blocks, factories, miners, pipes, creative blocks, stone and wood come back with their stages. */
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
