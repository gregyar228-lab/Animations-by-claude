package com.animmod.client;

import com.animmod.AnimMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AnimMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientForgeEvents {

    /** M opens the menu; the state of the animations is updated every tick. */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        while (ClientModEvents.MENU_KEY.consumeClick()) {
            if (mc.player != null && mc.screen == null) {
                mc.setScreen(new EmoteScreen());
            }
        }
        ClientEmotes.tick();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientEmotes.clear();
    }

    /**
     * Whole-body movement of the animation (jump, lean, spin, lying down) around the hips.
     * Done in the frame of the player's body, so "forward" is where the player faces.
     */
    @SubscribeEvent
    public static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        ClientEmotes.Active active = ClientEmotes.get(player.getUUID());
        Emotes.Emote emote = active == null ? null : Emotes.get(active.id());
        if (emote == null) {
            return;
        }
        float partial = event.getPartialTick();
        EmoteCtx ctx = EmoteCtx.scratch();
        ctx.t = player.tickCount + partial - active.start();
        emote.apply().accept(ctx);

        float bodyYaw = Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot);
        PoseStack pose = event.getPoseStack();
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - bodyYaw));
        pose.translate(ctx.dx, ctx.dy, ctx.dz);
        pose.translate(0.0F, 0.75F, 0.0F);
        pose.mulPose(Axis.YP.rotationDegrees(ctx.yaw));
        pose.mulPose(Axis.ZP.rotationDegrees(ctx.roll));
        pose.mulPose(Axis.XP.rotationDegrees(-ctx.lean));
        pose.translate(0.0F, -0.75F, 0.0F);
        pose.mulPose(Axis.YP.rotationDegrees(-(180.0F - bodyYaw)));
    }
}
