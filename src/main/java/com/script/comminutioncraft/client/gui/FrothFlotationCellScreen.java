package com.script.comminutioncraft.client.gui;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.machine.FrothFlotationCellMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Froth Flotation Cell GUI: the FE machine screen plus water (x 141) and oxygen (x 155) gauges on the right. */
public class FrothFlotationCellScreen extends ElectricMachineScreen {
    private static final int WATER_X = 141;

    private final FrothFlotationCellMenu cell;

    public FrothFlotationCellScreen(FrothFlotationCellMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, ComminutionCraft.id("textures/gui/container/froth_flotation_cell.png"), Tier.ANTIMATTER);
        this.cell = menu;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);
        drawGauge(graphics, WATER_X, WATER_FLUID, cell.getWater(), cell.getWaterCapacity());
        drawGauge(graphics, PLASMA_X, OXYGEN_FLUID, cell.getOxygen(), cell.getOxygenCapacity());
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
        gaugeTooltip(graphics, mouseX, mouseY, WATER_X, "gui.comminutioncraft.water", cell.getWater(), cell.getWaterCapacity());
        gaugeTooltip(graphics, mouseX, mouseY, PLASMA_X, "gui.comminutioncraft.oxygen", cell.getOxygen(), cell.getOxygenCapacity());
    }
}
