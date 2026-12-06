package com.script.comminutioncraft.common.machine;

import com.script.comminutioncraft.common.machine.control.ControllableMenu;
import com.script.comminutioncraft.common.machine.control.MachineControls;
import com.script.comminutioncraft.common.machine.control.RedstoneMode;
import com.script.comminutioncraft.common.machine.control.RelativeSide;
import com.script.comminutioncraft.common.machine.control.SideMode;
import com.script.comminutioncraft.common.registry.ModMenus;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Fluid Tank / Containment Cell (owner, 2026-12-06): right-click opens the side config cube straight away. No slots;
 * the tank's redstone and side settings are synced through two data slots and changed with menu button clicks.
 */
public class FluidTankMenu extends AbstractContainerMenu implements ControllableMenu {
    private static final int DATA_REDSTONE = 0;
    private static final int DATA_SIDES = 1;
    private static final int DATA_COUNT = 2;

    private final @Nullable FluidTankBlockEntity tank;
    /** The block's id path (fluid_tank, containment_cell): names the cube's textures. */
    private final String block;
    private final ContainerData data;

    // Client-side constructor (called when the server tells the client to open the GUI)
    public static FluidTankMenu client(int containerId, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        return new FluidTankMenu(containerId, null, buffer.readUtf(), new SimpleContainerData(DATA_COUNT));
    }

    public FluidTankMenu(int containerId, FluidTankBlockEntity tank) {
        this(containerId, tank, blockName(tank), new ContainerData() {
            @Override
            public int get(int index) {
                return index == DATA_REDSTONE ? tank.getControls().redstone().ordinal() : tank.getControls().packSides();
            }

            @Override
            public void set(int index, int value) {}

            @Override
            public int getCount() {
                return DATA_COUNT;
            }
        });
    }

    private FluidTankMenu(int containerId, @Nullable FluidTankBlockEntity tank, String block, ContainerData data) {
        super(ModMenus.FLUID_TANK.get(), containerId);
        this.tank = tank;
        this.block = block;
        this.data = data;
        addDataSlots(data);
    }

    /** What the server sends when it opens the menu. */
    public static String blockName(FluidTankBlockEntity tank) {
        return BuiltInRegistries.BLOCK.getKey(tank.getBlockState().getBlock()).getPath();
    }

    @Override
    public @Nullable String blockName() {
        return block;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        return tank != null && tank.getControls().handleButton(buttonId);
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
        return tank == null || Container.stillValidBlockEntity(tank, player);
    }
}
