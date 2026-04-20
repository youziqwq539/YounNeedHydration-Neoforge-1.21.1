package com.pomelo.ynh.foundation.event;

import com.pomelo.ynh.content.registry.DataComponentInit;
import com.pomelo.ynh.content.registry.ItemInit;
import com.pomelo.ynh.foundation.item.WaterBottleData;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber
public class WaterBottleSpoilageHandler {
    
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (player.tickCount % 20 != 0) {
                return;
            }
            
            long gameTime = player.level().getGameTime();
            
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack stack = player.getInventory().getItem(i);
                
                if (isVanillaWaterBottle(stack)) {
                    WaterBottleData data = stack.get(DataComponentInit.WATER_BOTTLE_DATA.get());
                    
                    if (data == null) {
                        stack.set(DataComponentInit.WATER_BOTTLE_DATA.get(), WaterBottleData.create(gameTime));
                    } else if (data.shouldBecomeDirty(gameTime)) {
                        int count = stack.getCount();
                        ItemStack dirtyBottle = new ItemStack(ItemInit.DIRTY_WATER_BOTTLE.get(), count);
                        player.getInventory().setItem(i, dirtyBottle);
                    }
                }
            }
        }
    }
    
    private static boolean isVanillaWaterBottle(ItemStack stack) {
        if (stack.is(Items.POTION)) {
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            return contents != null && contents.is(Potions.WATER);
        }
        return false;
    }
}
