package com.pomelo.ynh;

import com.pomelo.ynh.foundation.client.HydrationTooltipHandler;
import com.pomelo.ynh.foundation.client.ThirstTooltipRenderer;
import com.pomelo.ynh.foundation.gui.ThirstBarRenderer;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = YouNeedHydration.MODID, dist = Dist.CLIENT)
public class YouNeedHydrationClient {
    public YouNeedHydrationClient(ModContainer container, IEventBus modEventBus) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        
        modEventBus.addListener(YouNeedHydrationClient::registerTooltipComponents);
        modEventBus.addListener(YouNeedHydrationClient::registerGuiLayers);
    }
    
    private static void registerTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        ThirstTooltipRenderer.registerTooltipComponents(event);
        HydrationTooltipHandler.registerTooltipComponents(event);
    }
    
    private static void registerGuiLayers(RegisterGuiLayersEvent event) {
        ThirstBarRenderer.registerThirstOverlay(event);
    }
}
