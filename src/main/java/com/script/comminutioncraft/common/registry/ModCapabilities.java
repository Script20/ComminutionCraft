package com.script.comminutioncraft.common.registry;

import com.script.comminutioncraft.common.cable.CableConnection;
import com.script.comminutioncraft.common.cable.CableEnergyHandler;
import com.script.comminutioncraft.common.cable.EnergyCableBlock;
import com.script.comminutioncraft.common.machine.ElectricMachineBlockEntity;
import com.script.comminutioncraft.common.machine.EnergyBatteryBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;

/**
 * Who exposes what to hoppers, pipes, cables and other mods.
 * Items: tier 1 works like a vanilla furnace (top = input, sides = fuel, bottom = output); FE machines follow their side
 * configuration (default bottom = output, every other side = input); the generator takes fuel from any side.
 * Energy: FE machines accept it; generators give it on every side; batteries take it on Input faces and give it on Output
 * faces (none on None faces); cables on every side except ones cut with the wrench.
 * <p>PORT: tools (7), tiers 3-6, factories (7), ore miners (7), fluid/item pipes (3/7) and creative blocks (7) come back
 * with their stages (full list in {@code port/java/.../common/registry/ModCapabilities.java}).
 */
public final class ModCapabilities {
    private ModCapabilities() {
    }

    public static void register(RegisterCapabilitiesEvent event) {
        tier1(event);
        tier2(event);
        conduits(event);
    }

    private static void tier1(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.COAL_GRANULATOR.get(), SidedInvWrapper::new);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.COAL_SMELTER.get(), SidedInvWrapper::new);
    }

    private static void tier2(RegisterCapabilitiesEvent event) {
        processing(event, ModBlockEntities.ELECTRIC_GRANULATOR.get(), ModBlockEntities.ELECTRIC_SMELTER.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.ELECTRIC_GENERATOR.get(), SidedInvWrapper::new);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.ELECTRIC_GENERATOR.get(), (generator, side) -> generator.getEnergyHandler());
        battery(event, ModBlockEntities.ENERGY_BATTERY.get());
    }

    /** Cables store nothing: their handlers route straight to the network (not through a cut arm). */
    private static void conduits(RegisterCapabilitiesEvent event) {
        event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, blockEntity, side) ->
                side != null && state.getValue(EnergyCableBlock.CONNECTIONS.get(side)) == CableConnection.DISABLED
                        ? null : new CableEnergyHandler(level, pos, side, ((EnergyCableBlock) state.getBlock()).getTransferRate()),
                ModBlocks.ENERGY_CABLE.get());
    }

    // ---- Shared shapes ----

    /** FE processing machines: items through their side configuration, FE on every face. */
    @SafeVarargs
    private static void processing(RegisterCapabilitiesEvent event, BlockEntityType<? extends ElectricMachineBlockEntity>... types) {
        for (BlockEntityType<? extends ElectricMachineBlockEntity> type : types) {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, SidedInvWrapper::new);
            event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, type, (machine, side) -> machine.getEnergyHandler());
        }
    }

    private static void battery(RegisterCapabilitiesEvent event, BlockEntityType<EnergyBatteryBlockEntity> type) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, type, EnergyBatteryBlockEntity::getEnergyHandler);
    }
}
