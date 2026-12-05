package com.animmod.network;

import com.animmod.AnimMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(AnimMod.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static void register() {
        CHANNEL.registerMessage(0, EmoteRequestPacket.class,
                EmoteRequestPacket::encode, EmoteRequestPacket::decode, EmoteRequestPacket::handle);
        CHANNEL.registerMessage(1, EmoteSyncPacket.class,
                EmoteSyncPacket::encode, EmoteSyncPacket::decode, EmoteSyncPacket::handle);
    }
}
