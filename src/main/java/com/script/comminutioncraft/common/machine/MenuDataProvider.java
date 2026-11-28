package com.script.comminutioncraft.common.machine;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.MenuProvider;

/** A machine whose menu needs extra data when it opens (a factory's lane layout); {@link MachineBlock} sends it. */
public interface MenuDataProvider extends MenuProvider {
    /** Whether this one sends data (a plain machine sharing the class doesn't). */
    boolean hasMenuData();

    void writeMenuData(RegistryFriendlyByteBuf buf);
}
