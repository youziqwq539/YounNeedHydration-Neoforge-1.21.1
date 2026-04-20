package com.pomelo.ynh;

import com.pomelo.ynh.content.registry.*;
import com.pomelo.ynh.foundation.capability.ModCapabilities;
import com.pomelo.ynh.foundation.hydration.HydrationConfigManager;
import com.pomelo.ynh.foundation.hydration.HydrationDataManager;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(YouNeedHydration.MODID)
public class YouNeedHydration {
    public static final String MODID = "you_need_hydration";
    public static final Logger LOGGER = LogManager.getLogger();
    
    private static HydrationDataManager hydrationDataManager;
    private static HydrationConfigManager hydrationConfigManager;
    
    public YouNeedHydration(IEventBus modEventBus) {
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerCapabilities);
        
        ItemInit.ITEMS.register(modEventBus);
        EffectInit.EFFECTS.register(modEventBus);
        CreativeTabInit.TABS.register(modEventBus);
        DataComponentInit.DATA_COMPONENTS.register(modEventBus);
    }
    
    private void registerCapabilities(final RegisterCapabilitiesEvent event) {
        ModCapabilities.register(event);
    }
    
    private void commonSetup(final FMLCommonSetupEvent event) {
    }
    
    public static HydrationDataManager getHydrationDataManager() {
        if (hydrationDataManager == null) {
            hydrationDataManager = new HydrationDataManager();
        }
        return hydrationDataManager;
    }
    
    public static HydrationConfigManager getHydrationConfigManager() {
        if (hydrationConfigManager == null) {
            hydrationConfigManager = new HydrationConfigManager();
        }
        return hydrationConfigManager;
    }
    
    public static void setHydrationConfigManager(HydrationConfigManager manager) {
        hydrationConfigManager = manager;
    }
}
