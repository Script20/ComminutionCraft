package com.script.comminutioncraft.client.gui;

import com.script.comminutioncraft.ComminutionCraft;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** The Energy tab on a machine GUI's left edge: a red bolt, its seam dim while the panel is closed. */
public class EnergyTab extends SideTab {
    private static final Identifier BOLT = ComminutionCraft.id("energy");

    private final BooleanSupplier open;
    private final int dimSeam;

    public EnergyTab(int x, int y, BooleanSupplier open, int seamColor, Runnable onPress) {
        super(x, y, () -> ItemStack.EMPTY, CommonComponents.EMPTY, () -> Component.translatable("gui.comminutioncraft.energy_tab"),
                () -> true, open, seamColor, onPress);
        this.open = open;
        this.dimSeam = (seamColor & 0x00FFFFFF) | 0x80000000;
    }

    @Override
    protected void drawIcon(GuiGraphicsExtractor graphics, int x, int y) {
        if (!open.getAsBoolean() && !isHoveredOrFocused()) {
            graphics.fill(x + 1, y + 3, x + 2, y + SIZE - 3, dimSeam);
        }
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BOLT, x + 4, y + 3, 16, 16);
    }
}
