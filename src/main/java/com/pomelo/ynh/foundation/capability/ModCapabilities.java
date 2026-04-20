package com.pomelo.ynh.foundation.capability;

import com.pomelo.ynh.content.thirst.PlayerThirst;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public class ModCapabilities {
    public static final EntityCapability<IThirst, Void> THIRST_CAPABILITY = 
        EntityCapability.createVoid(
            ResourceLocation.fromNamespaceAndPath("you_need_hydration", "thirst"), 
            IThirst.class
        );
    
    // 存储每个玩家的口渴度实例
    private static final java.util.WeakHashMap<Player, PlayerThirst> thirstInstances = new java.util.WeakHashMap<>();
    
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerEntity(
            THIRST_CAPABILITY, 
            EntityType.PLAYER, 
            (player, context) -> {
                // 确保每个玩家只有一个实例
                return thirstInstances.computeIfAbsent(player, p -> new PlayerThirst(p));
            }
        );
    }
    
    public static IThirst getThirst(Player player) {
        return player.getCapability(THIRST_CAPABILITY);
    }
}