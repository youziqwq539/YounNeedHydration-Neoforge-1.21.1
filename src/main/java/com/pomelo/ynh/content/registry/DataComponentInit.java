package com.pomelo.ynh.content.registry;

import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.item.KettleData;
import com.pomelo.ynh.foundation.item.WaterBottleData;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class DataComponentInit {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS = 
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, YouNeedHydration.MODID);
    
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<KettleData>> KETTLE_DATA = 
        DATA_COMPONENTS.registerComponentType("kettle_data", builder -> 
            builder.persistent(KettleData.CODEC).networkSynchronized(KettleData.STREAM_CODEC));
    
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<WaterBottleData>> WATER_BOTTLE_DATA = 
        DATA_COMPONENTS.registerComponentType("water_bottle_data", builder -> 
            builder.persistent(WaterBottleData.CODEC).networkSynchronized(WaterBottleData.STREAM_CODEC));
    
    public static void register(IEventBus eventBus) {
        DATA_COMPONENTS.register(eventBus);
    }
}
