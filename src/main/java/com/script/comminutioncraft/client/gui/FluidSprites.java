package com.script.comminutioncraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

/** A fluid's own still texture and tint (water takes the biome's colour), for drawing it in GUIs. */
public final class FluidSprites {
    private static final int TILE = 16;

    private FluidSprites() {
    }

    public static TextureAtlasSprite sprite(Fluid fluid) {
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(IClientFluidTypeExtensions.of(fluid).getStillTexture());
    }

    public static int tint(Fluid fluid) {
        Minecraft minecraft = Minecraft.getInstance();
        IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(fluid);
        if (minecraft.level == null || minecraft.player == null) {
            return extensions.getTintColor() | 0xFF000000;
        }
        FluidState state = fluid.defaultFluidState();
        return extensions.getTintColor(state, minecraft.level, minecraft.player.blockPosition()) | 0xFF000000;
    }

    /** Fills the rectangle with the fluid's texture, tiled up from the bottom edge (so it stays put as the level changes). */
    public static void fill(GuiGraphics graphics, Fluid fluid, int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        TextureAtlasSprite sprite = sprite(fluid);
        int color = tint(fluid);
        int bottom = y + height;
        graphics.enableScissor(x, y, x + width, bottom);
        graphics.setColor(((color >> 16) & 0xFF) / 255F, ((color >> 8) & 0xFF) / 255F, (color & 0xFF) / 255F, ((color >>> 24) & 0xFF) / 255F);
        for (int tileY = bottom - TILE; tileY > y - TILE; tileY -= TILE) {
            for (int tileX = x; tileX < x + width; tileX += TILE) {
                graphics.blit(tileX, tileY, 0, TILE, TILE, sprite);
            }
        }
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.disableScissor();
    }
}
