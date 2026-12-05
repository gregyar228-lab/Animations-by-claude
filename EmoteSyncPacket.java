package com.animmod.network;

import com.animmod.client.ClientEmotes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/** Server -> clients: "player uuid plays animation id" (-1 = stopped). */
public class EmoteSyncPacket {
    private final UUID player;
    private final int id;

    public EmoteSyncPacket(UUID player, int id) {
        this.player = player;
        this.id = id;
    }

    public static void encode(EmoteSyncPacket message, FriendlyByteBuf buffer) {
        buffer.writeUUID(message.player);
        buffer.writeVarInt(message.id + 1);
    }

    public static EmoteSyncPacket decode(FriendlyByteBuf buffer) {
        return new EmoteSyncPacket(buffer.readUUID(), buffer.readVarInt() - 1);
    }

    public static void handle(EmoteSyncPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientEmotes.onNetwork(message.player, message.id)));
        context.setPacketHandled(true);
    }
}
