package com.pomelo.ynh.foundation.event;

import com.pomelo.ynh.foundation.capability.ModCapabilities;
import com.pomelo.ynh.foundation.network.ThirstSyncPacket;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = "you_need_hydration")
public class ThirstEventHandler {
    
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        
        if (!player.level().isClientSide()) {
            var thirst = ModCapabilities.getThirst(player);
            if (thirst != null) {
                thirst.tick();
                
                if (player.tickCount % 20 == 0) {
                    if (player instanceof ServerPlayer serverPlayer) {
                        ThirstSyncPacket.sendToClient(serverPlayer);
                    }
                }
            }
        }
    }
    
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (!event.isEndConquered()) {
            Player player = event.getEntity();
            if (!player.level().isClientSide()) {
                var thirst = ModCapabilities.getThirst(player);
                if (thirst != null) {
                    thirst.setThirst(20);
                    thirst.setQuenched(5);
                    thirst.setExhaustion(0);
                    
                    if (player instanceof ServerPlayer serverPlayer) {
                        ThirstSyncPacket.sendToClient(serverPlayer);
                    }
                }
            }
        }
    }
}