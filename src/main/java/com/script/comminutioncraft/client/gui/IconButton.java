package com.script.comminutioncraft.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.script.comminutioncraft.ComminutionCraft;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * A 20x20 Dark Chassis button (design/previews/gui_icons.png) with a 16x16 {@link Icon}; the icon and the hover text
 * follow the setting it shows (the click cycles it). Greyed out (and unclickable) while {@code enabled} says no.
 */
public class IconButton extends AbstractButton {
    public static final int SIZE = 20;

    private static final int OUTLINE = 0xFF101114;
    private static final int OUTLINE_HOVER = 0xFFD6DAE2;
    private static final int FILL_TOP = 0xFF4A4F5A;
    private static final int FILL_BOTTOM = 0xFF2E3139;
    private static final int OFF_TOP = 0xFF2C2F36;
    private static final int OFF_BOTTOM = 0xFF24262C;
    private static final int HIGHLIGHT = 0xFF707683;
    private static final int SHADOW = 0xFF1C1E23;

    private final Supplier<Icon> icon;
    private final Supplier<Component> tooltip;
    private final BooleanSupplier enabled;
    private final Runnable onPress;
    private Component shownTooltip;

    public IconButton(int x, int y, Supplier<Icon> icon, Supplier<Component> tooltip, BooleanSupplier enabled, Runnable onPress) {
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
        int x = getX();
        int y = getY();
        int x1 = x + SIZE;
        int y1 = y + SIZE;
        int outline = active && isHoveredOrFocused() ? OUTLINE_HOVER : OUTLINE;
        graphics.fill(x + 1, y, x1 - 1, y1, outline);
        graphics.fill(x, y + 1, x1, y1 - 1, outline);
        graphics.fillGradient(x + 1, y + 1, x1 - 1, y1 - 1, active ? FILL_TOP : OFF_TOP, active ? FILL_BOTTOM : OFF_BOTTOM);
        if (active) {
            graphics.fill(x + 1, y + 1, x1 - 1, y + 2, HIGHLIGHT);
            graphics.fill(x + 1, y1 - 2, x1 - 1, y1 - 1, SHADOW);
        }
        icon.get().draw(graphics, x + 2, y + 2, active);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }

    /** What a button shows: a GUI sprite, or an item the way the inventory draws it (blocks in 3D). */
    @FunctionalInterface
    public interface Icon {
        void draw(GuiGraphics graphics, int x, int y, boolean active);

        static Icon sprite(String name) {
            ResourceLocation id = ComminutionCraft.id(name);
            return (graphics, x, y, active) -> {
                RenderSystem.enableBlend();
                graphics.setColor(1.0F, 1.0F, 1.0F, active ? 1.0F : 0.4F);
                graphics.blitSprite(id, x, y, 16, 16);
                graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            };
        }

        /** An item doesn't fade, so it's only for buttons that are always enabled. */
        static Icon item(ItemLike item) {
            return (graphics, x, y, active) -> graphics.renderItem(new ItemStack(item), x, y);
        }
    }
}
