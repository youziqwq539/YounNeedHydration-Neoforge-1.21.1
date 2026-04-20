package com.pomelo.ynh.foundation.client;

import com.mojang.datafixers.util.Either;
import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.hydration.HydrationEntry;
import com.pomelo.ynh.foundation.network.HydrationClientCache;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

@EventBusSubscriber(modid = YouNeedHydration.MODID, value = Dist.CLIENT)
public class HydrationTooltipEvent {
    
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onGatherTooltipComponents(RenderTooltipEvent.GatherComponents event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;
        
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        HydrationEntry entry = HydrationClientCache.getEntry(itemId);
        
        if (entry == null || !entry.enabled()) return;
        
        event.getTooltipElements().add(
            Either.right(new HydrationTooltipHandler.HydrationTooltip(
                entry.thirstRestoration(), 
                entry.quenchedRestoration(), 
                entry.isDirty()
            ))
        );
    }
}
