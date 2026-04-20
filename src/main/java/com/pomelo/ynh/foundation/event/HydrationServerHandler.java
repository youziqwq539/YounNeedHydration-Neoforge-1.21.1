package com.pomelo.ynh.foundation.event;

import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.hydration.HydrationConfigManager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@EventBusSubscriber(modid = YouNeedHydration.MODID)
public class HydrationServerHandler {
    
    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        var dataManager = YouNeedHydration.getHydrationDataManager();
        if (dataManager != null) {
            dataManager.setSavePath(event.getServer());
        }
        
        HydrationConfigManager configManager = new HydrationConfigManager();
        configManager.setConfigPath(event.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT));
        YouNeedHydration.setHydrationConfigManager(configManager);
    }
}
