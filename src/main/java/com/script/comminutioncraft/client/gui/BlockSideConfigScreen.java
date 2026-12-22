package com.script.comminutioncraft.client.gui;

import com.script.comminutioncraft.common.machine.SideConfigMenu;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Fluid Tank, Containment Cell and Creative Energy Battery GUI: just the side config cube, opened by right-clicking the
 * block. Done or Esc closes it (there's no machine screen behind it). Seams: magenta tank, icy cell, blue battery.
 */
public class BlockSideConfigScreen extends SideConfigScreen implements MenuAccess<SideConfigMenu> {
    private final SideConfigMenu menu;

    public BlockSideConfigScreen(SideConfigMenu menu, Inventory inventory, Component title) {
        super(null, menu, tier(menu).seamOn);
        this.menu = menu;
    }

    private static MachineScreen.Tier tier(SideConfigMenu menu) {
        return switch (menu.blockName()) {
            case "containment_cell" -> MachineScreen.Tier.ANTIMATTER;
            case "creative_energy_battery" -> MachineScreen.Tier.ELECTRIC;
            default -> MachineScreen.Tier.PLASMA;
        };
    }

    @Override
    public SideConfigMenu getMenu() {
        return menu;
    }
}
