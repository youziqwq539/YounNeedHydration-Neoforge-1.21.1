package com.pomelo.ynh.foundation.event;

import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.hydration.HydrationEntry;
import com.pomelo.ynh.foundation.network.HydrationClientCache;
import com.pomelo.ynh.foundation.network.HydrationDataSyncPacket;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

@EventBusSubscriber(modid = YouNeedHydration.MODID)
public class HydrationSyncHandler {
    
    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            syncHydrationData(serverPlayer);
        }
    }
    
    @SubscribeEvent
    public static void onPlayerChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            syncHydrationData(serverPlayer);
        }
    }
    
    private static void syncHydrationData(ServerPlayer player) {
        var dataManager = YouNeedHydration.getHydrationDataManager();
        if (dataManager != null) {
            List<HydrationEntry> entries = List.copyOf(dataManager.getAllEntries());
            PacketDistributor.sendToPlayer(player, new HydrationDataSyncPacket(entries));
        }
    }
}
