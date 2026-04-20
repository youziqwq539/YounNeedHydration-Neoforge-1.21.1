package com.pomelo.ynh.content.registry;

import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.content.effect.ThirstEffect;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class EffectInit {
    public static final DeferredRegister<MobEffect> EFFECTS = 
        DeferredRegister.create(Registries.MOB_EFFECT, YouNeedHydration.MODID);
    
    public static final DeferredHolder<MobEffect, ThirstEffect> THIRST = 
        EFFECTS.register("thirst", ThirstEffect::new);
}
