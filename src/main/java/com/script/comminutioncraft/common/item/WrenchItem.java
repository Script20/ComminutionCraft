package com.script.comminutioncraft.common.item;

import com.google.common.base.Suppliers;
import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.cable.ConduitBlock;
import com.script.comminutioncraft.common.cable.FluidPipeBlock;
import com.script.comminutioncraft.common.machine.AcceleratorPortBlock;
import com.script.comminutioncraft.common.machine.HorizonPortBlock;
import com.script.comminutioncraft.common.machine.control.ControllableMachine;
import com.script.comminutioncraft.common.machine.control.RelativeSide;
import com.script.comminutioncraft.common.machine.control.SideMode;
import com.script.comminutioncraft.common.machine.upgrade.UpgradeHolder;
import com.script.comminutioncraft.common.network.SwitchWrenchModePayload;
import com.script.comminutioncraft.common.pipe.ItemPipeBlock;
import com.script.comminutioncraft.common.registry.ModBlocks;
import com.script.comminutioncraft.common.registry.ModDataComponents;
import com.script.comminutioncraft.common.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.Nullable;

/**
 * Three modes, cycled with the "Switch Wrench Mode" key (V by default, see {@link SwitchWrenchModePayload}):
 * <ul>
 *   <li><b>Rotate</b> - right-click a block to turn it (machines and anything else with a facing/axis).</li>
 *   <li><b>Cable</b> - right-click a cable's or pipe's arm to cut that connection; click again to restore it.</li>
 *   <li><b>Configure</b> - right-click a machine face to cycle it between Input, Output and None;
 *       sneak + right-click picks the machine up, keeping its settings and stored FE.</li>
 * </ul>
 * The wrench acts in {@link #onItemUseFirst}, before the block's own right-click, so machines don't open their GUI.
 */
public class WrenchItem extends Item {
    /** Key mapping name (registered on the client), also used for the "press V" tooltip. */
    public static final String MODE_KEY = "key.comminutioncraft.wrench_mode";
    /** Item property the wrench's model overrides read (the mode's ordinal; see ClientRegistries). */
    public static final ResourceLocation MODE_PROPERTY = ComminutionCraft.id("wrench_mode");

    public WrenchItem(Properties properties) {
        super(properties);
    }

    /** Crafting with the wrench (the guide book: a book + a wrench) gives it back. */
    @Override
    public boolean hasCraftingRemainingItem(ItemStack stack) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return stack.copyWithCount(1);
    }

    public static WrenchMode getMode(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.WRENCH_MODE.get(), WrenchMode.ROTATE);
    }

    /** A wrench stack in the given mode (e.g. for GUI icons). */
    public static ItemStack withMode(WrenchMode mode) {
        ItemStack stack = new ItemStack(ModItems.WRENCH.get());
        stack.set(ModDataComponents.WRENCH_MODE.get(), mode);
        return stack;
    }

    /** Runs before the clicked block's own right-click; PASS (nothing to do here) lets the block handle it as usual. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && !player.mayUseItemAt(context.getClickedPos(), context.getClickedFace(), stack)) {
            return InteractionResult.FAIL;
        }
        return switch (getMode(stack)) {
            case ROTATE -> rotate(context);
            case CABLE -> useOnCable(context);
            case CONFIGURE -> player != null && player.isSecondaryUseActive() ? pickUp(context, player) : configure(context);
        };
    }

    /** Server side: the next mode (sent by the client when the mode key is pressed). */
    public static void switchMode(Level level, Player player, ItemStack stack) {
        stack.set(ModDataComponents.WRENCH_MODE.get(), getMode(stack).next());
        player.displayClientMessage(getMode(stack).displayName(), true);
        level.playSound(null, player.blockPosition(), SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.PLAYERS, 0.6F, 1.4F);
    }

    // ---- Cable mode ----

    private static InteractionResult useOnCable(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!(level.getBlockState(pos).getBlock() instanceof ConduitBlock)) {
            return InteractionResult.PASS;
        }
        // The arm (or core face) that was clicked: whichever way the hit point sticks out from the centre most.
        Vec3 offset = context.getClickLocation().subtract(Vec3.atCenterOf(pos));
        Direction side = Direction.getNearest(offset.x, offset.y, offset.z);
        Block block = level.getBlockState(pos).getBlock();
        if (block instanceof ItemPipeBlock || block instanceof FluidPipeBlock) {
            if (level.isClientSide()) {
                return InteractionResult.SUCCESS;
            }
            ItemPipeBlock.Mode mode = block instanceof ItemPipeBlock ? ItemPipeBlock.cycleMode(level, pos, side)
                    : FluidPipeBlock.cycleMode(level, pos, side);
            if (mode != null) {
                if (context.getPlayer() != null) {
                    context.getPlayer().displayClientMessage(Component.translatable("message.comminutioncraft.wrench.pipe_mode", mode.displayName()), true);
                }
                level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.4F, 1.2F);
                return InteractionResult.SUCCESS;
            }
        }
        if (!level.isClientSide()) {
            boolean restored = ConduitBlock.toggleSide(level, pos, side);
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.translatable(restored
                        ? "message.comminutioncraft.wrench.cable_restored" : "message.comminutioncraft.wrench.cable_cut"), true);
            }
            level.playSound(null, pos, restored ? SoundEvents.COPPER_PLACE : SoundEvents.COPPER_BREAK, SoundSource.BLOCKS, 0.8F, 1.2F);
        }
        return InteractionResult.SUCCESS;
    }

    // ---- Configure mode ----

    /** Cycles the clicked face of a machine between Input, Output and None (same as the GUI's side config). */
    private static InteractionResult configure(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!(level.getBlockEntity(pos) instanceof ControllableMachine machine)) {
            return InteractionResult.PASS;
        }
        if (level.getBlockState(pos).getBlock() instanceof AcceleratorPortBlock) {
            // An Accelerator / Horizon Port is Input or Output as a whole: the wrench switches it.
            if (!level.isClientSide()) {
                boolean output = AcceleratorPortBlock.toggle(level, pos);
                if (context.getPlayer() != null) {
                    String port = level.getBlockState(pos).getBlock() instanceof HorizonPortBlock ? "horizon_port" : "port";
                    context.getPlayer().displayClientMessage(Component.translatable(
                            "message.comminutioncraft.wrench." + port + (output ? "_output" : "_input")), true);
                }
                level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.4F, 1.2F);
            }
            return InteractionResult.SUCCESS;
        }
        if (!level.isClientSide()) {
            RelativeSide side = RelativeSide.of(machine.getFacing(), context.getClickedFace());
            SideMode mode = machine.getControls().cycleSide(side);
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(Component.translatable("gui.comminutioncraft.side_config.tooltip",
                        side.displayName(), mode.displayName()), true);
            }
            level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.4F, 1.2F);
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * Sneak + right-click in Configure mode: the machine goes straight into the player's inventory with its settings
     * and stored FE on the item. Its slots and stored XP drop as if it were mined (only a pickaxe drop forgets the rest).
     */
    /** Marble, Volcanic Basalt and Purpleheart: building blocks, which the wrench leaves alone (owner, 2026-12-05). */
    private static final Supplier<Set<Block>> DECORATIVE = Suppliers.memoize(() -> Stream.concat(
                    ModBlocks.STONE_SETS.stream().flatMap(set -> set.all().stream()), ModBlocks.PURPLEHEART.all().stream())
            .map(DeferredBlock::get).collect(Collectors.toUnmodifiableSet()));

    /**
     * Sneak + right-click in Configure mode picks up any functional Comminution Craft block (not the decorative stone and
     * wood) into the inventory. Machines keep their
     * FE, fluid and settings on the item (contents drop). Anything else comes up as its drops rolled as if with Silk Touch
     * (cobbled marble stays marble, leaves stay leaves, a door gives one door), plus whatever its block entity keeps on
     * its item (e.g. the Creative Chest's item).
     */
    private static InteractionResult pickUp(UseOnContext context, Player player) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (!ComminutionCraft.MODID.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace())
                || DECORATIVE.get().contains(state.getBlock())) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        List<ItemStack> items;
        if (blockEntity instanceof ControllableMachine) {
            ItemStack item = new ItemStack(state.getBlock());
            // The contents drop on removal below, so they mustn't be copied onto the item too.
            item.applyComponents(blockEntity.collectComponents().filter(type -> type != DataComponents.CONTAINER));
            if (blockEntity instanceof UpgradeHolder holder) {
                holder.getUpgrades().clearContent(); // they're on the item now; don't drop them too
            }
            items = List.of(item);
        } else {
            items = new ArrayList<>(Block.getDrops(state, server, pos, blockEntity, player, silkTouch(server, context.getItemInHand())));
            Item own = state.getBlock().asItem();
            if (items.isEmpty() && own != Items.AIR) {
                items.add(new ItemStack(own)); // e.g. a door's upper half (its lower half drops the door)
            }
            if (blockEntity != null) {
                for (ItemStack item : items) {
                    if (item.is(own)) {
                        item.applyComponents(blockEntity.collectComponents().filter(type -> type != DataComponents.CONTAINER));
                    }
                }
            }
        }
        level.removeBlock(pos, false);
        for (ItemStack item : items) {
            if (!player.getInventory().add(item)) {
                player.drop(item, false);
            }
        }
        level.playSound(null, pos, state.getSoundType(level, pos, player).getBreakSound(), SoundSource.BLOCKS, 0.8F, 1.0F);
        return InteractionResult.SUCCESS;
    }

    /** The wrench as a Silk Touch tool, for rolling a block's drops. */
    private static ItemStack silkTouch(ServerLevel level, ItemStack wrench) {
        ItemStack tool = wrench.copy();
        tool.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1);
        return tool;
    }

    // ---- Rotate mode ----

    private static InteractionResult rotate(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        BlockState rotated = rotatedState(level, pos, state);
        if (rotated == null) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, Block.updateFromNeighbourShapes(rotated, level, pos), Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        return InteractionResult.SUCCESS;
    }

    /** The next orientation of this block, or null if it can't (or shouldn't) be turned. */
    private static @Nullable BlockState rotatedState(Level level, BlockPos pos, BlockState state) {
        // Multi-block things would tear in half.
        if (state.hasProperty(BlockStateProperties.BED_PART)
                || state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
                || state.getOptionalValue(BlockStateProperties.CHEST_TYPE).orElse(ChestType.SINGLE) != ChestType.SINGLE
                || state.getOptionalValue(BlockStateProperties.EXTENDED).orElse(false)) {
            return null;
        }

        if (state.hasProperty(BlockStateProperties.FACING)) {
            // Six-way blocks (observers, dispensers...): step through every direction they can survive in.
            Direction start = state.getValue(BlockStateProperties.FACING);
            Direction next = start;
            for (int i = 0; i < Direction.values().length - 1; i++) {
                next = Direction.from3DDataValue((next.get3DDataValue() + 1) % Direction.values().length);
                BlockState candidate = state.setValue(BlockStateProperties.FACING, next);
                if (candidate.canSurvive(level, pos)) {
                    return candidate;
                }
            }
            return null;
        }

        BlockState rotated;
        if (state.hasProperty(BlockStateProperties.AXIS)) {
            Direction.Axis axis = state.getValue(BlockStateProperties.AXIS);
            rotated = state.setValue(BlockStateProperties.AXIS, Direction.Axis.values()[(axis.ordinal() + 1) % 3]);
        } else {
            rotated = state.rotate(level, pos, Rotation.CLOCKWISE_90);
        }
        return rotated.equals(state) || !rotated.canSurvive(level, pos) ? null : rotated;
    }
}
