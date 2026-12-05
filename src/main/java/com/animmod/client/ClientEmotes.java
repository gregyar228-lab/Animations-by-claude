package com.animmod.client;

import com.animmod.network.EmoteRequestPacket;
import com.animmod.network.ModNetwork;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Client side state: who plays which animation since when, and the camera of the local player. */
public class ClientEmotes {
    public record Active(int id, int start) {
    }

    private static final Map<UUID, Active> ACTIVE = new HashMap<>();
    private static CameraType previousCamera;

    public static Active get(UUID player) {
        return ACTIVE.get(player);
    }

    public static boolean isLocalActive() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && ACTIVE.containsKey(player.getUUID());
    }

    /** The local player starts an animation: show it at once, tell the server, move the camera. */
    public static void startLocal(int id) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        ACTIVE.put(player.getUUID(), new Active(id, player.tickCount));
        if (previousCamera == null) {
            previousCamera = mc.options.getCameraType();
        }
        mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        ModNetwork.CHANNEL.sendToServer(new EmoteRequestPacket(id));
    }

    public static void stopLocal() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player != null && ACTIVE.remove(player.getUUID()) != null) {
            ModNetwork.CHANNEL.sendToServer(new EmoteRequestPacket(-1));
        }
        restoreCamera();
    }

    private static void restoreCamera() {
        if (previousCamera != null) {
            Minecraft.getInstance().options.setCameraType(previousCamera);
            previousCamera = null;
        }
    }

    /** Message from the server about another player (the local player is handled locally). */
    public static void onNetwork(UUID uuid, int id) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || (mc.player != null && mc.player.getUUID().equals(uuid))) {
            return;
        }
        if (id < 0) {
            ACTIVE.remove(uuid);
            return;
        }
        Active old = ACTIVE.get(uuid);
        if (old != null && old.id() == id) {
            return;
        }
        Player other = mc.level.getPlayerByUUID(uuid);
        ACTIVE.put(uuid, new Active(id, other != null ? other.tickCount : 0));
    }

    /** Forget players that left and stop the local animation when the player moves. */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            clear();
            return;
        }
        ACTIVE.keySet().removeIf(uuid -> mc.level.getPlayerByUUID(uuid) == null);
        if (isLocalActive()) {
            boolean moving = mc.options.keyUp.isDown() || mc.options.keyDown.isDown()
                    || mc.options.keyLeft.isDown() || mc.options.keyRight.isDown()
                    || mc.options.keyJump.isDown() || mc.options.keyShift.isDown()
                    || mc.player.isPassenger() || !mc.player.isAlive();
            if (moving) {
                stopLocal();
            }
        } else {
            restoreCamera();
        }
    }

    public static void clear() {
        ACTIVE.clear();
        restoreCamera();
    }
}
