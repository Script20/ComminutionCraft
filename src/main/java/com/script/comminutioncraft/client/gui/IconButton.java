package com.script.comminutioncraft.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * A 20x20 vanilla button with a 16x16 icon sprite; the icon and the hover text follow the setting it shows (the
 * click cycles it). Greyed out (and unclickable) while {@code active} says no.
 */
public class IconButton extends AbstractButton {
    public static final int SIZE = 20;

    private final Supplier<ResourceLocation> icon;
    private final Supplier<Component> tooltip;
    private final BooleanSupplier enabled;
    private final Runnable onPress;
    private Component shownTooltip;

    public IconButton(int x, int y, Supplier<ResourceLocation> icon, Supplier<Component> tooltip, BooleanSupplier enabled, Runnable onPress) {
        super(x, y, SIZE, SIZE, tooltip.get());
        this.icon = icon;
        this.tooltip = tooltip;
        this.enabled = enabled;
        this.onPress = onPress;
    }

    @Override
    public void onPress() {
        onPress.run();
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float a) {
        active = enabled.getAsBoolean();
        Component current = tooltip.get();
        if (!current.equals(shownTooltip)) {
            shownTooltip = current;
            setMessage(current);
            setTooltip(Tooltip.create(current));
        }
        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        graphics.blitSprite(SPRITES.get(active, isHoveredOrFocused()), getX(), getY(), getWidth(), getHeight());
        graphics.setColor(1.0F, 1.0F, 1.0F, active ? 1.0F : 0.4F);
        graphics.blitSprite(icon.get(), getX() + 2, getY() + 2, 16, 16);
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
