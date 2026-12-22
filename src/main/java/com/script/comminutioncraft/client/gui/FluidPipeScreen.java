package com.script.comminutioncraft.client.gui;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.cable.FluidPipeMenu;
import com.script.comminutioncraft.common.pipe.ItemPipeBlock;
import com.script.comminutioncraft.common.registry.ModBlocks;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

/**
 * Fluid pipe GUI (owner-approved mock-up design/previews/fluid_pipe_gui.png): the Item Pipe's screen (side tabs, Mode /
 * Whitelist / Closest first buttons, circuit slot, redstone tab on Extract sides) with fluid swatches in the filter
 * cells. Click a cell with a bucket or tank to set it, empty-handed to clear it; JEI can drop fluids on it too.
 */
public class FluidPipeScreen extends AbstractContainerScreen<FluidPipeMenu> {
    /** The Item Pipe's sheet has the same layout: circuit slot, the 9 x 4 grid, the inventory and the hatched cell. */
    private static final Identifier TEXTURE = ComminutionCraft.id("textures/gui/container/item_pipe.png");
    private static final int BLUE = 0xFF40C4FF;
    private static final int MAGENTA = 0xFFFF50D2;
    private static final int ICY = 0xFFD6E4FF;
    private static final int TITLE_COLOR = 0xFFE4E6EC;
    private static final int LABEL_COLOR = 0xFF9EA4B0;
    private static final int HATCH_U = 176;
    private static final List<Direction> TABS = List.of(Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST,
            Direction.UP, Direction.DOWN);

    private MachineTab redstoneTab;
    private IconButton spreadButton;

    public FluidPipeScreen(FluidPipeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, FluidPipeMenu.INVENTORY_Y + 82);
    }

    /** The seam colour: the pipe's own (blue Fluid Pipe, magenta Plasma Cable, icy Magnetic Conduit). */
    private int seam() {
        Minecraft minecraft = Minecraft.getInstance();
        Block block = minecraft.level == null ? null : minecraft.level.getBlockState(menu.pos()).getBlock();
        if (block == ModBlocks.PLASMA_CABLE.get()) {
            return MAGENTA;
        }
        return block == ModBlocks.MAGNETIC_CONDUIT.get() ? ICY : BLUE;
    }

    private static IconButton.Icon icon(String name) {
        return IconButton.Icon.sprite("item_pipe/" + name);
    }

    private static Component sideName(Direction side) {
        return Component.translatable("gui.comminutioncraft.direction." + side.getSerializedName());
    }

    private static Component withDesc(Component name, String descKey) {
        return name.copy().append(CommonComponents.NEW_LINE).append(Component.translatable(descKey).withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void init() {
        super.init();
        int seam = seam();
        for (int i = 0; i < TABS.size(); i++) {
            Direction side = TABS.get(i);
            addRenderableWidget(new SideTab(leftPos - SideTab.SIZE + 2, topPos + 6 + i * (SideTab.SIZE + 2),
                    () -> live(side) ? neighbourIcon(side) : ItemStack.EMPTY,
                    Component.literal(side.getSerializedName().substring(0, 1).toUpperCase(Locale.ROOT)),
                    () -> Component.translatable("gui.comminutioncraft.item_pipe.side", sideName(side), live(side)
                            ? neighbourIcon(side).getHoverName() : Component.translatable("gui.comminutioncraft.item_pipe.no_block")),
                    () -> live(side),
                    () -> menu.side() == side,
                    seam,
                    () -> clickButton(FluidPipeMenu.BUTTON_SIDE + side.ordinal())));
        }
        addRenderableWidget(new IconButton(leftPos + 8, topPos + 18,
                () -> icon(menu.mode().name().toLowerCase(Locale.ROOT)),
                () -> withDesc(Component.translatable("gui.comminutioncraft.item_pipe.mode", menu.mode().displayName()),
                        "gui.comminutioncraft.fluid_pipe.mode." + menu.mode().name().toLowerCase(Locale.ROOT) + ".desc"),
                () -> true,
                () -> clickButton(FluidPipeMenu.BUTTON_MODE)));
        addRenderableWidget(new IconButton(leftPos + 31, topPos + 18,
                () -> icon(menu.blacklist() ? "blacklist" : "whitelist"),
                () -> circuitHint(withDesc(Component.translatable("gui.comminutioncraft.item_pipe." + (menu.blacklist() ? "blacklist" : "whitelist")),
                        "gui.comminutioncraft.fluid_pipe." + (menu.blacklist() ? "blacklist" : "whitelist") + ".desc")),
                menu::hasCircuit,
                () -> clickButton(FluidPipeMenu.BUTTON_LIST)));
        spreadButton = addRenderableWidget(new IconButton(leftPos + 54, topPos + 18,
                () -> icon(spreads() ? "round_robin" : "closest"),
                () -> circuitHint(withDesc(Component.translatable("gui.comminutioncraft.item_pipe." + (spreads() ? "round_robin" : "closest")),
                        "gui.comminutioncraft.fluid_pipe." + (spreads() ? "round_robin" : "closest") + ".desc")),
                menu::hasCircuit,
                () -> clickButton(FluidPipeMenu.BUTTON_SPREAD)));
        redstoneTab = addRenderableWidget(new MachineTab(leftPos + imageWidth - 2, topPos + 6,
                () -> new ItemStack(MachineScreen.redstoneIcon(menu.redstone())),
                () -> Component.translatable("gui.comminutioncraft.redstone", menu.redstone().displayName())
                        .append(CommonComponents.NEW_LINE).append(menu.redstone().description().copy().withStyle(ChatFormatting.GRAY)),
                seam,
                () -> clickButton(FluidPipeMenu.BUTTON_REDSTONE)));
    }

    private boolean spreads() {
        return menu.hasCircuit() && menu.roundRobin();
    }

    private Component circuitHint(Component text) {
        return menu.hasCircuit() ? text : text.copy().append(CommonComponents.NEW_LINE)
                .append(Component.translatable("gui.comminutioncraft.item_pipe.needs_circuit").withStyle(ChatFormatting.RED));
    }

    private boolean live(Direction side) {
        return (menu.tankSides() & (1 << side.ordinal())) != 0;
    }

    private ItemStack neighbourIcon(Direction side) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(minecraft.level.getBlockState(menu.pos().relative(side)).getBlock().asItem());
    }

    private void clickButton(int id) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        boolean extract = menu.mode() == ItemPipeBlock.Mode.EXTRACT;
        spreadButton.visible = extract;
        redstoneTab.visible = extract;
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
        if (!menu.hasCircuit()) {
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ComminutionCraft.id("item_pipe/circuit_ghost"),
                    leftPos + FluidPipeMenu.CIRCUIT_X, topPos + FluidPipeMenu.CIRCUIT_Y, 16, 16);
        }
        int open = menu.filterSlots();
        for (int i = 0; i < FluidPipeMenu.FILTER_COLUMNS * FluidPipeMenu.FILTER_ROWS; i++) {
            int x = leftPos + FluidPipeMenu.filterX(i);
            int y = topPos + FluidPipeMenu.filterY(i);
            if (i >= open) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, HATCH_U, 0, 16, 16, 256, 256);
            } else if (menu.filterFluid(i) != Fluids.EMPTY) {
                Fluid fluid = menu.filterFluid(i);
                graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FluidSprites.sprite(fluid), x, y, 16, 16, FluidSprites.tint(fluid));
            }
        }
        int hovered = cellAt(mouseX, mouseY);
        if (hovered >= 0) {
            int x = leftPos + FluidPipeMenu.filterX(hovered);
            int y = topPos + FluidPipeMenu.filterY(hovered);
            graphics.fill(x, y, x + 16, y + 16, 0x80FFFFFF);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int seam = seam();
        Component heading = Component.translatable("gui.comminutioncraft.item_pipe.title", title, sideName(menu.side()));
        int x = (imageWidth - font.width(heading)) / 2;
        graphics.text(font, heading, x, titleLabelY, TITLE_COLOR, false);
        graphics.fill(8, titleLabelY + 4, x - 4, titleLabelY + 5, seam);
        graphics.fill(x + font.width(heading) + 4, titleLabelY + 4, imageWidth - 8, titleLabelY + 5, seam);
        graphics.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, LABEL_COLOR, false);
        graphics.text(font, menu.hasCircuit() ? Component.translatable("gui.comminutioncraft.fluid_pipe.filter", menu.filterSlots())
                : Component.translatable("gui.comminutioncraft.fluid_pipe.filter_locked"), FluidPipeMenu.FILTER_X, FluidPipeMenu.FILTER_Y - 10, LABEL_COLOR, false);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        int x = mouseX - leftPos - FluidPipeMenu.CIRCUIT_X;
        int y = mouseY - topPos - FluidPipeMenu.CIRCUIT_Y;
        if (x >= 0 && x < 16 && y >= 0 && y < 16 && !menu.hasCircuit()) {
            graphics.setTooltipForNextFrame(Component.translatable("gui.comminutioncraft.item_pipe.circuit")
                    .append(CommonComponents.NEW_LINE)
                    .append(Component.translatable("gui.comminutioncraft.item_pipe.circuit_sizes").withStyle(ChatFormatting.GRAY)), mouseX, mouseY);
        }
        int cell = cellAt(mouseX, mouseY);
        if (cell >= 0 && menu.getCarried().isEmpty()) {
            Fluid fluid = menu.filterFluid(cell);
            Component hint = Component.translatable("gui.comminutioncraft.fluid_pipe.cell_hint").withStyle(ChatFormatting.GRAY);
            graphics.setTooltipForNextFrame(fluid == Fluids.EMPTY ? hint
                    : FluidResource.of(fluid).getHoverName().copy().append(CommonComponents.NEW_LINE).append(hint), mouseX, mouseY);
        }
    }

    /** The open filter cell under the mouse, or -1. */
    private int cellAt(double mouseX, double mouseY) {
        for (int i = 0; i < menu.filterSlots(); i++) {
            double x = mouseX - leftPos - FluidPipeMenu.filterX(i);
            double y = mouseY - topPos - FluidPipeMenu.filterY(i);
            if (x >= 0 && x < 16 && y >= 0 && y < 16) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int cell = cellAt(event.x(), event.y());
        if (cell >= 0 && event.button() == 0) {
            clickButton(FluidPipeMenu.BUTTON_FILTER + cell);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    /** Where JEI may drop fluids: the open filter cells, in screen coordinates. */
    public int filterScreenX(int index) {
        return leftPos + FluidPipeMenu.filterX(index);
    }

    public int filterScreenY(int index) {
        return topPos + FluidPipeMenu.filterY(index);
    }

    /** The side tabs stick out of the GUI's left edge, the redstone tab out of its right (for JEI's exclusion areas). */
    public List<Rect2i> extraAreas() {
        return List.of(new Rect2i(leftPos - SideTab.SIZE + 2, topPos + 6, SideTab.SIZE, TABS.size() * (SideTab.SIZE + 2)),
                new Rect2i(leftPos + imageWidth - 2, topPos + 6, MachineTab.SIZE, MachineTab.SIZE));
    }
}
