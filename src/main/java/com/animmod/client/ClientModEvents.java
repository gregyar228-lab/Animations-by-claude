package com.animmod.client;

import com.animmod.AnimMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

@Mod.EventBusSubscriber(modid = AnimMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    public static final KeyMapping MENU_KEY = new KeyMapping(
            "key.animmod.menu",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_M,
            "key.categories.animmod");

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(MENU_KEY);
    }

    /** Replace the model of the player renderers with our model that can play animations. */
    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer == null) {
                continue;
            }
            boolean slim = skin.equals("slim");
            EmotePlayerModel model = new EmotePlayerModel(
                    event.getEntityModels().bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim);
            try {
                // The model field is protected; found by its type so the obfuscated name does not matter.
                for (Field field : LivingEntityRenderer.class.getDeclaredFields()) {
                    if (!Modifier.isStatic(field.getModifiers()) && EntityModel.class.isAssignableFrom(field.getType())) {
                        field.setAccessible(true);
                        field.set(renderer, model);
                        break;
                    }
                }
            } catch (Exception e) {
                System.err.println("[animmod] could not replace the player model: " + e);
            }
        }
    }
}
