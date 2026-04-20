package com.pomelo.ynh.foundation.event;

import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.content.registry.EffectInit;
import com.pomelo.ynh.foundation.capability.ModCapabilities;
import com.pomelo.ynh.foundation.hydration.HydrationEntry;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

@EventBusSubscriber(modid = YouNeedHydration.MODID)
public class HydrationItemEventHandler {
    
    @SubscribeEvent
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        
        if (player.level().isClientSide()) {
            return;
        }
        
        ItemStack stack = event.getItem();
        var dataManager = YouNeedHydration.getHydrationDataManager();
        
        if (dataManager == null) {
            YouNeedHydration.LOGGER.warn("HydrationDataManager is null when player {} used item {}", player.getName().getString(), stack.getItem());
            return;
        }
        
        HydrationEntry entry = dataManager.getEntry(stack.getItem()).orElse(null);
        
        if (entry == null) {
            return;
        }
        
        if (!entry.enabled()) {
            return;
        }
        
        YouNeedHydration.LOGGER.info("Applying hydration for item {}: thirst={}, quenched={}", 
            stack.getItem(), entry.thirstRestoration(), entry.quenchedRestoration());
        
        var thirst = ModCapabilities.getThirst(player);
        if (thirst != null) {
            thirst.drink(entry.thirstRestoration(), entry.quenchedRestoration());
            
            if (entry.isDirty()) {
                player.addEffect(new MobEffectInstance(EffectInit.THIRST, entry.getEffectDurationTicks(), 0, false, true));
            }
            
            if (player instanceof ServerPlayer serverPlayer) {
                com.pomelo.ynh.foundation.network.ThirstSyncPacket.sendToClient(serverPlayer);
            }
        } else {
            YouNeedHydration.LOGGER.warn("Thirst capability is null for player {}", player.getName().getString());
        }
    }
}
