package com.script.comminutioncraft.common.pipe;

import com.script.comminutioncraft.common.cable.CableConnection;
import com.script.comminutioncraft.common.cable.ConduitBlock;
import com.script.comminutioncraft.common.config.ConfigInt;
import com.script.comminutioncraft.common.config.MachineConfig;
import com.script.comminutioncraft.common.machine.BlockRemoval;
import com.script.comminutioncraft.common.registry.ModBlockEntities;
import com.script.comminutioncraft.common.registry.ModItems;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

/**
 * Item Pipe (tier 2): its six sides' settings and the stacks travelling through it. Extract sides pull a stack every
 * {@link #EXTRACT_INTERVAL} ticks (when redstone allows) and send it to the nearest Insert side with room, or, with a
 * circuit and round robin on, to each target in turn. Stacks cross a pipe in {@link #TICKS_PER_BLOCK} ticks and are
 * handed from pipe to pipe along their route. Pulls only take what the target can hold, counting what's already on its
 * way. If the target is gone or full anyway they find another, or go back where they came from; failing both they stay
 * in the pipe's core and the pipe is stuffed ({@link ItemPipeBlock#STUFFED}) until somewhere takes them (tried every
 * {@link #RETRY_TICKS} ticks).
 */
public class ItemPipeBlockEntity extends BlockEntity implements BlockRemoval {
    public static final ConfigInt EXTRACT_INTERVAL = MachineConfig.ITEM_PIPE_EXTRACT_INTERVAL;
    public static final ConfigInt EXTRACT_AMOUNT = MachineConfig.ITEM_PIPE_EXTRACT_AMOUNT;
    public static final ConfigInt TICKS_PER_BLOCK = MachineConfig.ITEM_PIPE_TICKS_PER_BLOCK;
    public static final ConfigInt INSTANT_EXTRACT_INTERVAL = MachineConfig.FUSION_ITEM_PIPE_EXTRACT_INTERVAL;
    public static final ConfigInt INSTANT_EXTRACT_AMOUNT = MachineConfig.FUSION_ITEM_PIPE_EXTRACT_AMOUNT;

    private final Map<Direction, PipeSide> sides = new EnumMap<>(Direction.class);
    public static final int RETRY_TICKS = 20;

    private final List<TravellingItem> items = new ArrayList<>();
    /** Items with nowhere to go, waiting in the core. */
    private final List<TravellingItem> stuck = new ArrayList<>();
    private int retry;
    private boolean syncNeeded;

    public ItemPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ITEM_PIPE.get(), pos, state);
        Item circuit = state.getBlock() instanceof ItemPipeBlock pipe ? pipe.circuit() : ModItems.ELECTRONIC_CIRCUIT.get();
        for (Direction direction : Direction.values()) {
            sides.put(direction, new PipeSide(circuit));
        }
    }

    /** The Fusion Item Pipe moves items straight into their target. */
    public boolean isInstant() {
        return getBlockState().getBlock() instanceof ItemPipeBlock pipe && pipe.isInstant();
    }

    private int extractInterval() {
        return (isInstant() ? INSTANT_EXTRACT_INTERVAL : EXTRACT_INTERVAL).get();
    }

    private int extractAmount() {
        return (isInstant() ? INSTANT_EXTRACT_AMOUNT : EXTRACT_AMOUNT).get();
    }

    public PipeSide side(Direction direction) {
        return sides.get(direction);
    }

    /** What's moving through the pipe right now (read-only view, for the renderer and tests). */
    public List<TravellingItem> items() {
        return List.copyOf(items);
    }

    /** Every Item Pipe joined to the one at {@code start} (itself included), up to 4,096; works on either side. */
    public static List<ItemPipeBlockEntity> network(Level level, BlockPos start) {
        List<ItemPipeBlockEntity> pipes = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>(List.of(start));
        ArrayDeque<BlockPos> queue = new ArrayDeque<>(List.of(start));
        while (!queue.isEmpty() && pipes.size() < 4096) {
            BlockPos pos = queue.poll();
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof ItemPipeBlock) || !(level.getBlockEntity(pos) instanceof ItemPipeBlockEntity pipe)) {
                continue;
            }
            pipes.add(pipe);
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (state.getValue(ConduitBlock.CONNECTIONS.get(direction)) == CableConnection.CABLE && seen.add(next)) {
                    queue.add(next);
                }
            }
        }
        return pipes;
    }

    /** What's stuck in the core (nowhere to go yet). */
    public List<ItemStack> stuck() {
        return stuck.stream().map(TravellingItem::stack).toList();
    }

    /** How many of {@code stack}'s item are travelling through this pipe towards that pipe side. */
    int comingTo(BlockPos pipe, Direction side, ItemStack stack) {
        int count = 0;
        for (TravellingItem item : items) {
            if (item.headsFor(pipe, side) && ItemStack.isSameItemSameComponents(item.stack, stack)) {
                count += item.stack.getCount();
            }
        }
        return count;
    }

    /** Settings changed (mode, filter...): save and tell clients (the renderer draws Extract plates). */
    public void settingsChanged() {
        setChanged();
        syncNeeded = true;
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            syncNeeded = false;
        }
    }

    private static float step() {
        return 1.0F / Math.max(1, TICKS_PER_BLOCK.get());
    }

    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        boolean powered = level.hasNeighborSignal(pos);
        for (Direction direction : Direction.values()) {
            PipeSide side = sides.get(direction);
            if (!side.extract || state.getValue(ConduitBlock.CONNECTIONS.get(direction)) != CableConnection.MACHINE) {
                continue;
            }
            if (--side.cooldown <= 0) {
                side.cooldown = extractInterval();
                if (side.redstone.allows(powered)) {
                    pull(level, pos, direction, side);
                }
            }
        }
        float step = step();
        for (TravellingItem item : List.copyOf(items)) {
            item.progress += step;
            if (item.progress >= 1) {
                items.remove(item);
                arrive(level, pos, state, item);
                syncNeeded = true;
            }
        }
        if (!stuck.isEmpty() && ++retry >= RETRY_TICKS) {
            retry = 0;
            unstick(level, pos);
        }
        boolean stuffed = !stuck.isEmpty();
        if (state.getValue(ItemPipeBlock.STUFFED) != stuffed) {
            level.setBlock(pos, state.setValue(ItemPipeBlock.STUFFED, stuffed), Block.UPDATE_ALL);
            syncNeeded = true;
        }
        if (syncNeeded) {
            syncNeeded = false;
            setChanged();
            BlockState now = level.getBlockState(pos);
            level.sendBlockUpdated(pos, now, now, Block.UPDATE_CLIENTS);
        }
    }

    /** Sends stuck items on wherever they can go now. */
    private void unstick(ServerLevel level, BlockPos pos) {
        for (TravellingItem item : List.copyOf(stuck)) {
            ItemPipeRouting.Target target = destination(level, pos, item, item.stack);
            if (target != null) {
                stuck.remove(item);
                items.add(item.rerouted(item.stack, target));
                syncNeeded = true;
            }
        }
    }

    /** Client: keeps the stacks moving between server updates (they wait at the exit face for the hand-off). */
    public void clientTick() {
        float step = step();
        for (TravellingItem item : items) {
            item.progress = Math.min(1, item.progress + step);
        }
    }

    /**
     * Pulls up to the config amount out of the block on {@code direction}: starting at {@link PipeSide#nextSlot}, it
     * goes round the slots until the pull is full (2 from one slot, 6 from the next...). The next pull starts at the
     * first slot it took from that still has items, so a slot is emptied before the pipe moves on (owner, 2026-11-29);
     * once it's empty, the slot after it. Each slot's items travel as their own stack, to whatever target takes them.
     */
    private void pull(ServerLevel level, BlockPos pos, Direction direction, PipeSide side) {
        IItemHandler source = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(direction), direction.getOpposite());
        if (source == null) {
            return;
        }
        int size = source.getSlots();
        int budget = extractAmount();
        int start = side.nextSlot;
        int stay = -1;
        int after = -1;
        for (int i = 0; i < size && budget > 0; i++) {
            int slot = Math.floorMod(start + i, size);
            ItemStack resource = source.getStackInSlot(slot);
            if (resource.isEmpty()) {
                continue;
            }
            int have = Math.min(Math.min(resource.getCount(), budget), resource.getMaxStackSize());
            ItemStack probe = resource.copyWithCount(Math.max(have, 0));
            if (have <= 0 || !side.passes(probe)) {
                continue;
            }
            List<ItemPipeRouting.Target> targets = ItemPipeRouting.insertTargets(level, pos, probe, pos, direction);
            if (targets.isEmpty()) {
                continue;
            }
            ItemPipeRouting.Target target = side.spreads() ? targets.get(Math.floorMod(side.robin++, targets.size())) : targets.getFirst();
            int moved;
            if (isInstant()) {
                moved = moveNow(level, pos, source, slot, Math.min(have, target.fits()), target);
            } else {
                ItemStack taken = source.extractItem(slot, Math.min(have, target.fits()), false);
                moved = taken.getCount();
                if (moved > 0) {
                    items.add(new TravellingItem(taken, direction, target.route(), 0, pos, direction,
                            target.pipe(), target.side()));
                    syncNeeded = true;
                }
            }
            if (moved > 0) {
                budget -= moved;
                if (stay < 0) {
                    if (!source.getStackInSlot(slot).isEmpty()) {
                        stay = slot;
                    } else {
                        after = slot + 1;
                    }
                }
                setChanged();
            }
        }
        if (stay >= 0) {
            side.nextSlot = stay;
        } else if (after >= 0) {
            side.nextSlot = after;
        }
    }

    /**
     * Fusion Item Pipe: takes {@code amount} out of the source and puts it straight into the target; returns how many
     * moved. 26.1 does it in one transaction; here both sides are simulated first, so only what fits is taken (anything
     * the target turns away after all goes back to the source, or drops at the pipe as a last resort).
     */
    private static int moveNow(ServerLevel level, BlockPos pipe, IItemHandler source, int slot, int amount, ItemPipeRouting.Target target) {
        IItemHandler into = level.getCapability(Capabilities.ItemHandler.BLOCK, target.pipe().relative(target.side()),
                target.side().getOpposite());
        if (into == null || amount <= 0) {
            return 0;
        }
        ItemStack can = source.extractItem(slot, amount, true);
        if (can.isEmpty()) {
            return 0;
        }
        int fits = can.getCount() - ItemHandlerHelper.insertItemStacked(into, can, true).getCount();
        if (fits <= 0) {
            return 0;
        }
        ItemStack taken = source.extractItem(slot, fits, false);
        ItemStack rest = ItemHandlerHelper.insertItemStacked(into, taken, false);
        if (!rest.isEmpty()) {
            ItemStack back = source.insertItem(slot, rest, false);
            back = ItemHandlerHelper.insertItemStacked(source, back, false);
            if (!back.isEmpty()) {
                Containers.dropItemStack(level, pipe.getX() + 0.5, pipe.getY() + 0.5, pipe.getZ() + 0.5, back);
            }
        }
        return taken.getCount() - rest.getCount();
    }

    /** A stack reached its exit face: into the next pipe, or into the block at the end of its route. */
    private void arrive(ServerLevel level, BlockPos pos, BlockState state, TravellingItem item) {
        Direction exit = item.to();
        CableConnection connection = state.getValue(ConduitBlock.CONNECTIONS.get(exit));
        if (item.route.size() <= 1) {
            ItemStack left = item.stack;
            if (connection == CableConnection.MACHINE) {
                left = insert(level, pos, exit, item.stack);
            }
            if (!left.isEmpty()) {
                reroute(level, pos, item, left);
            }
            return;
        }
        if (connection == CableConnection.CABLE && level.getBlockEntity(pos.relative(exit)) instanceof ItemPipeBlockEntity next) {
            next.accept(item.next(item.progress - 1));
        } else {
            reroute(level, pos, item, item.stack);
        }
    }

    void accept(TravellingItem item) {
        items.add(item);
        syncNeeded = true;
        setChanged();
    }

    private static ItemStack insert(Level level, BlockPos pos, Direction side, ItemStack stack) {
        IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(side), side.getOpposite());
        if (handler == null) {
            return stack;
        }
        return ItemHandlerHelper.insertItemStacked(handler, stack, false);
    }

    /** Somewhere else for {@code left}: another target, else back to its source, else it waits in this pipe's core. */
    private void reroute(ServerLevel level, BlockPos pos, TravellingItem item, ItemStack left) {
        ItemPipeRouting.Target target = destination(level, pos, item, left);
        if (target != null) {
            items.add(item.rerouted(left, target));
        } else {
            stuck.add(item.stuck(left));
        }
    }

    private static ItemPipeRouting.@Nullable Target destination(ServerLevel level, BlockPos pos, TravellingItem item, ItemStack stack) {
        List<ItemPipeRouting.Target> targets = ItemPipeRouting.insertTargets(level, pos, stack, null, null);
        return targets.isEmpty() ? ItemPipeRouting.to(level, pos, stack, item.source, item.sourceSide) : targets.getFirst();
    }

    // ---- Breaking: the circuits and everything in transit drop ----

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null) {
            for (PipeSide side : sides.values()) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, side.circuit);
            }
            for (TravellingItem item : items) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, item.stack);
            }
            for (TravellingItem item : stuck) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, item.stack);
            }
            items.clear();
            stuck.clear();
        }
    }

    // ---- Saving and client sync ----

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
        for (Direction direction : Direction.values()) {
            if (tag.contains(direction.getSerializedName())) {
                sides.get(direction).load(tag.getCompound(direction.getSerializedName()), ops);
            }
        }
        items.clear();
        items.addAll(read(ops, tag, "items"));
        stuck.clear();
        stuck.addAll(read(ops, tag, "stuck"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        RegistryOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
        for (Direction direction : Direction.values()) {
            CompoundTag side = new CompoundTag();
            sides.get(direction).save(side, ops);
            tag.put(direction.getSerializedName(), side);
        }
        TravellingItem.CODEC.listOf().encodeStart(ops, items).result().ifPresent(list -> tag.put("items", list));
        TravellingItem.CODEC.listOf().encodeStart(ops, stuck).result().ifPresent(list -> tag.put("stuck", list));
    }

    private static List<TravellingItem> read(RegistryOps<Tag> ops, CompoundTag tag, String key) {
        return tag.contains(key) ? TravellingItem.CODEC.listOf().parse(ops, tag.get(key)).result().orElse(List.of()) : List.of();
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
