package com.script.comminutioncraft.client.gui;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.machine.OrePurifierMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Ore Purifier GUI: the FE machine screen with an output and a by-product slot, and an oxygen gauge on the right. */
public class OrePurifierScreen extends ElectricMachineScreen {
    private final OrePurifierMenu purifier;

    public OrePurifierScreen(OrePurifierMenu menu, Inventory inventory, Component title) {
        this(menu, inventory, title, "ore_purifier", Tier.FUSION);
    }

    private OrePurifierScreen(OrePurifierMenu menu, Inventory inventory, Component title, String sheet, Tier tier) {
        super(menu, inventory, title, ComminutionCraft.id("textures/gui/container/" + sheet + ".png"), tier);
        this.purifier = menu;
    }

    public static OrePurifierScreen antimatter(OrePurifierMenu menu, Inventory inventory, Component title) {
        return new OrePurifierScreen(menu, inventory, title, "antimatter_purifier", Tier.ANTIMATTER);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);
        drawGauge(graphics, PLASMA_X, OXYGEN_FLUID, purifier.getOxygen(), purifier.getOxygenCapacity());
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
        gaugeTooltip(graphics, mouseX, mouseY, PLASMA_X, "gui.comminutioncraft.oxygen", purifier.getOxygen(), purifier.getOxygenCapacity());
    }
}
