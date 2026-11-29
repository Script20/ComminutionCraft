package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.registry.ModBlockEntities;
import com.script.comminutioncraft.common.registry.ModDataComponents;
import com.script.comminutioncraft.common.util.Transfer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Creative Chest (creative only, no recipe): endless items of one picked kind. Anything can pull as many as it likes,
 * and every tick it pushes a full stack into the block on each face. It takes nothing in. The item is picked in its
 * one-slot GUI (or dragged in from JEI) and kept on a wrench pickup.
 */
public class CreativeChestBlockEntity extends BlockEntity implements MenuProvider, TickingMachine {
    /** The picked item (one of it; EMPTY = nothing). */
    private ItemStack item = ItemStack.EMPTY;
    /** What the GUI slot shows: one of the picked item (the menu syncs it like any slot). */
    private final SimpleContainer shown = new SimpleContainer(1);
    private final IItemHandler endless = new Endless();

    public CreativeChestBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CREATIVE_CHEST.get(), pos, state);
    }

    public ItemStack getItem() {
        return item;
    }

    /** Picks the item it gives (EMPTY = nothing). */
    public void setItem(ItemStack picked) {
        item = picked.isEmpty() ? ItemStack.EMPTY : picked.copyWithCount(1);
        shown.setItem(0, item.copy());
        setChanged();
    }

    SimpleContainer shown() {
        return shown;
    }

    /** Every face (and "no side") gives the item endlessly. */
    public IItemHandler getItemHandler(@Nullable Direction side) {
        return endless;
    }

    @Override
    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        if (item.isEmpty()) {
            return;
        }
        for (Direction direction : Direction.values()) {
            IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(direction), direction.getOpposite());
            if (target != null && target != endless) {
                Transfer.items(endless, target, item.getMaxStackSize());
            }
        }
    }

    /** Always holds a full stack of the picked item, gives any amount of it, takes nothing. */
    private final class Endless implements IItemHandler {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return item.isEmpty() ? ItemStack.EMPTY : item.copyWithCount(item.getMaxStackSize());
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return item.isEmpty() || amount <= 0 ? ItemStack.EMPTY : item.copyWithCount(Math.min(amount, item.getMaxStackSize()));
        }

        @Override
        public int getSlotLimit(int slot) {
            return item.isEmpty() ? 64 : item.getMaxStackSize();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    }

    // ---- Saving, and the wrench pickup ----

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        setItem(ItemStack.parseOptional(registries, tag.getCompound("creative_item")));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!item.isEmpty()) {
            tag.put("creative_item", item.save(registries));
        }
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!item.isEmpty()) {
            components.set(ModDataComponents.CREATIVE_ITEM.get(), item);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        setItem(components.getOrDefault(ModDataComponents.CREATIVE_ITEM.get(), ItemStack.EMPTY));
    }

    // ---- GUI ----

    @Override
    public Component getDisplayName() {
        return Component.translatable(getBlockState().getBlock().getDescriptionId());
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new CreativeChestMenu(containerId, inventory, this);
    }
}
