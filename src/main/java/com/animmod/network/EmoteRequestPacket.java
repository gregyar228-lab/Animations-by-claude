package com.animmod.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

/** Client -> server: "I start animation id" (-1 = stop). The server tells everybody who sees the player. */
public class EmoteRequestPacket {
    private final int id;

    public EmoteRequestPacket(int id) {
        this.id = id;
    }

    public static void encode(EmoteRequestPacket message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.id + 1);
    }

    public static EmoteRequestPacket decode(FriendlyByteBuf buffer) {
        return new EmoteRequestPacket(buffer.readVarInt() - 1);
    }

    public static void handle(EmoteRequestPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender == null || message.id < -1 || message.id >= EmoteIds.COUNT) {
                return;
            }
            ModNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> sender),
                    new EmoteSyncPacket(sender.getUUID(), message.id));
        });
        context.setPacketHandled(true);
    }
}
