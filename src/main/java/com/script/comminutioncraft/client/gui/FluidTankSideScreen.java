package com.script.comminutioncraft.client.gui;

import com.script.comminutioncraft.common.machine.FluidTankMenu;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Fluid Tank / Containment Cell GUI (owner, 2026-12-06): just the side config cube, opened by right-clicking the tank.
 * Done or Esc closes it (there's no machine screen behind it). Seams: magenta tank, icy Containment Cell.
 */
public class FluidTankSideScreen extends SideConfigScreen implements MenuAccess<FluidTankMenu> {
    private final FluidTankMenu menu;

    public FluidTankSideScreen(FluidTankMenu menu, Inventory inventory, Component title) {
        super(null, menu, "containment_cell".equals(menu.blockName())
                ? MachineScreen.Tier.ANTIMATTER.seamOn : MachineScreen.Tier.PLASMA.seamOn);
        this.menu = menu;
    }

    @Override
    public FluidTankMenu getMenu() {
        return menu;
    }
}
