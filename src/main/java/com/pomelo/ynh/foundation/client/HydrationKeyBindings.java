package com.pomelo.ynh.foundation.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.gui.HydrationConfigScreen;
import com.pomelo.ynh.foundation.network.OpenHydrationConfigPacket;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = YouNeedHydration.MODID, value = Dist.CLIENT)
public class HydrationKeyBindings {
    
    public static final KeyMapping OPEN_CONFIG = new KeyMapping(
        "key.you_need_hydration.open_config",
        KeyConflictContext.IN_GAME,
        InputConstants.Type.KEYSYM,
        org.lwjgl.glfw.GLFW.GLFW_KEY_H,
        "key.categories.you_need_hydration"
    );
    
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (OPEN_CONFIG.consumeClick()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.player.hasPermissions(2)) {
                mc.setScreen(new com.pomelo.ynh.foundation.gui.ConfigSelectionScreen());
                PacketDistributor.sendToServer(new OpenHydrationConfigPacket());
            }
        }
    }
    
    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_CONFIG);
    }
}
