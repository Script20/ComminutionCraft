package com.script.comminutioncraft.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.script.comminutioncraft.common.machine.FluidTankBlockEntity;
import com.script.comminutioncraft.common.registry.ModDataComponents;
import java.util.function.IntSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

/**
 * The inside of a Fluid Tank / Containment Cell as an item (owner, 2026-11-14): the tank's block model plus the same
 * inner walls and fluid box as the placed tank ({@link FluidTankRenderer}), filled to what the item's
 * {@code stored_fluid} component holds (a wrench pickup keeps the fluid). Without it you'd look straight through the
 * window of an item tank.
 * <p>26.1 does this with a special model renderer in the item definition; 1.21.1 with a BEWLR (the item model's parent
 * is {@code builtin/entity}, see ModItemModelProvider.tankItem), which draws the block model itself too.
 */
public class TankItemRenderer extends BlockEntityWithoutLevelRenderer {
    private final IntSupplier capacity;

    public TankItemRenderer(IntSupplier capacity) {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        this.capacity = capacity;
    }

    /** The client extension that hands this renderer to a tank item. */
    public static IClientItemExtensions extension(IntSupplier capacity) {
        return new IClientItemExtensions() {
            private TankItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new TankItemRenderer(capacity);
                }
                return renderer;
            }
        };
    }

    /** The plain Fluid Tank's size. */
    public static IClientItemExtensions fluidTank() {
        return extension(FluidTankBlockEntity.CAPACITY::get);
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffers,
                             int light, int overlay) {
        if (!(stack.getItem() instanceof BlockItem item)) {
            return;
        }
        Block block = item.getBlock();
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(block.defaultBlockState(), poseStack, buffers, light, overlay);

        VertexConsumer buffer = buffers.getBuffer(Sheets.translucentItemSheet());
        PoseStack.Pose pose = poseStack.last();
        FluidTankRenderer.drawWalls(buffer, pose, BuiltInRegistries.BLOCK.getKey(block), light);

        SimpleFluidContent content = stack.get(ModDataComponents.STORED_FLUID.get());
        FluidStack fluid = content == null ? FluidStack.EMPTY : content.copy();
        if (fluid.isEmpty()) {
            return;
        }
        IClientFluidTypeExtensions extensions = IClientFluidTypeExtensions.of(fluid.getFluid());
        float fill = Math.min(1.0F, (float) fluid.getAmount() / capacity.getAsInt());
        FluidTankRenderer.drawFluid(buffer, pose, FluidTankRenderer.sprite(extensions.getStillTexture(fluid)),
                extensions.getTintColor(fluid) | 0xFF000000, fill,
                fluid.getFluidType().getLightLevel(fluid) > 0 ? LightTexture.FULL_BRIGHT : light);
    }
}
