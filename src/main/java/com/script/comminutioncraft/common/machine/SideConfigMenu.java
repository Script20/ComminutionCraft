package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.machine.control.ControllableMachine;
import com.script.comminutioncraft.common.machine.control.ControllableMenu;
import com.script.comminutioncraft.common.machine.control.MachineControls;
import com.script.comminutioncraft.common.machine.control.RedstoneMode;
import com.script.comminutioncraft.common.machine.control.RelativeSide;
import com.script.comminutioncraft.common.machine.control.SideMode;
import com.script.comminutioncraft.common.registry.ModMenus;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Blocks whose whole GUI is the side config cube: Fluid Tank / Containment Cell (owner, 2026-12-06) and Creative Energy
 * Battery (owner, 2026-12-22). No slots; the block's redstone and side settings are synced through two data slots and
 * changed with menu button clicks.
 */
public class SideConfigMenu extends AbstractContainerMenu implements ControllableMenu {
    private static final int DATA_REDSTONE = 0;
    private static final int DATA_SIDES = 1;
    private static final int DATA_COUNT = 2;

    private final @Nullable BlockEntity machine;
    /** The block's id path (fluid_tank, containment_cell, ...): names the cube's textures. */
    private final String block;
    private final boolean takesInput;
    private final ContainerData data;

    // Client-side constructor (called when the server tells the client to open the GUI)
    public static SideConfigMenu client(int containerId, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        return new SideConfigMenu(containerId, null, buffer.readUtf(), buffer.readBoolean(), new SimpleContainerData(DATA_COUNT));
    }

    public <T extends BlockEntity & ControllableMachine> SideConfigMenu(int containerId, T machine) {
        this(containerId, machine, blockName(machine), machine.getControls().takesInput(), new ContainerData() {
            @Override
            public int get(int index) {
                return index == DATA_REDSTONE ? machine.getControls().redstone().ordinal() : machine.getControls().packSides();
            }

            @Override
            public void set(int index, int value) {}

            @Override
            public int getCount() {
                return DATA_COUNT;
            }
        });
    }

    private SideConfigMenu(int containerId, @Nullable BlockEntity machine, String block, boolean takesInput, ContainerData data) {
        super(ModMenus.SIDE_CONFIG.get(), containerId);
        this.machine = machine;
        this.block = block;
        this.takesInput = takesInput;
        this.data = data;
        addDataSlots(data);
    }

    /** Opens a block's side config for the player (server side). */
    public static <T extends BlockEntity & ControllableMachine> void open(Player player, T machine) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new SideConfigMenu(id, machine),
                machine.getBlockState().getBlock().getName()), buffer -> {
            buffer.writeUtf(blockName(machine));
            buffer.writeBoolean(machine.getControls().takesInput());
        });
    }

    private static String blockName(BlockEntity machine) {
        return BuiltInRegistries.BLOCK.getKey(machine.getBlockState().getBlock()).getPath();
    }

    @Override
    public String blockName() {
        return block;
    }

    @Override
    public boolean hasInput() {
        return takesInput;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        return machine instanceof ControllableMachine controllable && controllable.getControls().handleButton(buttonId);
    }

    @Override
    public RedstoneMode getRedstoneMode() {
        return RedstoneMode.byOrdinal(data.get(DATA_REDSTONE));
    }

    @Override
    public SideMode getSideMode(RelativeSide side) {
        return MachineControls.unpackSide(data.get(DATA_SIDES), side);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return machine == null || Container.stillValidBlockEntity(machine, player);
    }
}
