package com.script.comminutioncraft.client.gui;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.machine.CreativeChestMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Creative Chest GUI: the picked item's slot between two rainbow seams, its name or a hint under it. */
public class CreativeChestScreen extends AbstractContainerScreen<CreativeChestMenu> {
    private static final ResourceLocation TEXTURE = ComminutionCraft.id("textures/gui/container/creative_chest.png");
    private static final int TITLE_COLOR = 0xFFE4E6EC;
    private static final int LABEL_COLOR = 0xFF9EA4B0;

    public CreativeChestScreen(CreativeChestMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, TITLE_COLOR, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL_COLOR, false);
        ItemStack picked = menu.getSlot(0).getItem();
        Component line = picked.isEmpty() ? Component.translatable("gui.comminutioncraft.creative_chest.empty")
                : Component.translatable("gui.comminutioncraft.creative_chest.endless", picked.getHoverName());
        int room = imageWidth - 16;
        if (font.width(line) > room) {
            line = picked.getHoverName(); // long names: just the name, cut to fit
        }
        FormattedText fitted = font.width(line) > room ? FormattedText.composite(font.substrByWidth(line, room - font.width("...")),
                FormattedText.of("...")) : line;
        graphics.drawString(font, Language.getInstance().getVisualOrder(fitted), (imageWidth - font.width(fitted)) / 2, 60, LABEL_COLOR, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    /** Over the empty slot: how to pick an item. */
    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
        int x = mouseX - leftPos - CreativeChestMenu.SLOT_X;
        int y = mouseY - topPos - CreativeChestMenu.SLOT_Y;
        if (x >= 0 && x < 16 && y >= 0 && y < 16 && menu.getSlot(0).getItem().isEmpty()) {
            graphics.renderTooltip(font, Component.translatable("gui.comminutioncraft.creative_chest.hint"), mouseX, mouseY);
        }
    }

    /** Where JEI may drop an item: the slot, in screen coordinates. */
    public int slotScreenX() {
        return leftPos + CreativeChestMenu.SLOT_X;
    }

    public int slotScreenY() {
        return topPos + CreativeChestMenu.SLOT_Y;
    }
}
