package com.script.comminutioncraft.common.menu;

import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.fluids.FluidStack;

/** A menu with ghost fluid slots that JEI can drop fluids onto (see {@code SetGhostFluidPayload}). */
public interface GhostFluidMenu {
    /** Sets (or, with an empty resource, clears) ghost fluid slot {@code index}; server side. */
    void setGhostFluid(Player player, int index, FluidStack fluid);
}
