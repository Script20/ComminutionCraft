package com.script.comminutioncraft.client.gui;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.machine.OreWasherMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Ore Washer GUI: the FE machine screen plus a water gauge on the right (fill sprite at (196, 31)). */
public class OreWasherScreen extends ElectricMachineScreen {
    private final OreWasherMenu washer;

    public OreWasherScreen(OreWasherMenu menu, Inventory inventory, Component title) {
        this(menu, inventory, title, "ore_washer", Tier.PLASMA);
    }

    private OreWasherScreen(OreWasherMenu menu, Inventory inventory, Component title, String sheet, Tier tier) {
        super(menu, inventory, title, ComminutionCraft.id("textures/gui/container/" + sheet + ".png"), tier);
        this.washer = menu;
    }

    public static OreWasherScreen antimatter(OreWasherMenu menu, Inventory inventory, Component title) {
        return new OreWasherScreen(menu, inventory, title, "antimatter_washer", Tier.ANTIMATTER);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);
        drawGauge(graphics, PLASMA_X, WATER_FLUID, washer.getWater(), washer.getWaterCapacity());
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
        gaugeTooltip(graphics, mouseX, mouseY, PLASMA_X, "gui.comminutioncraft.water", washer.getWater(), washer.getWaterCapacity());
    }
}
