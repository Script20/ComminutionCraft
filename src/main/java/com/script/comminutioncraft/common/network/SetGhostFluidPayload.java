package com.script.comminutioncraft.common.network;

import com.script.comminutioncraft.ComminutionCraft;
import com.script.comminutioncraft.common.menu.GhostFluidMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

/** A fluid dragged from JEI onto a ghost fluid slot (client -> server): the open {@link GhostFluidMenu} decides what to do. */
public record SetGhostFluidPayload(int index, FluidResource fluid) implements CustomPacketPayload {
    public static final Type<SetGhostFluidPayload> TYPE = new Type<>(ComminutionCraft.id("set_ghost_fluid"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SetGhostFluidPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SetGhostFluidPayload::index,
            FluidResource.STREAM_CODEC, SetGhostFluidPayload::fluid,
            SetGhostFluidPayload::new);

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, SetGhostFluidPayload::handle);
    }

    /** Runs on the server thread (the registrar's default). */
    private static void handle(SetGhostFluidPayload payload, IPayloadContext context) {
        Player player = context.player();
        if (player.containerMenu instanceof GhostFluidMenu menu && player.containerMenu.stillValid(player)) {
            menu.setGhostFluid(player, payload.index(), payload.fluid());
        }
    }

    @Override
    public Type<SetGhostFluidPayload> type() {
        return TYPE;
    }
}
