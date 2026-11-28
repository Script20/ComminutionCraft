package com.script.comminutioncraft.client.registry;

import com.script.comminutioncraft.client.gui.CoalGranulatorScreen;
import com.script.comminutioncraft.client.gui.CoalSmelterScreen;
import com.script.comminutioncraft.client.gui.ElectricGeneratorScreen;
import com.script.comminutioncraft.client.gui.ElectricMachineScreen;
import com.script.comminutioncraft.client.gui.EnergyBatteryScreen;
import com.script.comminutioncraft.common.registry.ModMenus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * Which screen opens for each menu, by tier. Machines whose menu type is declared as {@code ElectricMachineMenu} but
 * holds a subclass (washer, purifier...) cast it for their own screen.
 * <p>PORT: tiers 3-6, the creative blocks, item pipes, ore miners and factories come back with their stages.
 */
public final class ModScreens {
    private ModScreens() {
    }

    public static void register(RegisterMenuScreensEvent event) {
        // Tier 1 - Coal
        event.register(ModMenus.COAL_GRANULATOR.get(), CoalGranulatorScreen::new);
        event.register(ModMenus.COAL_SMELTER.get(), CoalSmelterScreen::new);

        // Tier 2 - Electric
        event.register(ModMenus.ELECTRIC_GRANULATOR.get(), ElectricMachineScreen::granulator);
        event.register(ModMenus.ELECTRIC_SMELTER.get(), ElectricMachineScreen::smelter);
        event.register(ModMenus.ELECTRIC_GENERATOR.get(), ElectricGeneratorScreen::new);
        event.register(ModMenus.ENERGY_BATTERY.get(), EnergyBatteryScreen::electric);
    }
}
