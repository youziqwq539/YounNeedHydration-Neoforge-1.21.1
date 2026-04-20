package com.pomelo.ynh.content.registry;

import com.pomelo.ynh.content.purity.WaterPurity;
import com.pomelo.ynh.foundation.item.DrinkableItem;
import com.pomelo.ynh.foundation.item.LeatherKettleItem;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ItemInit {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "you_need_hydration");
    
    public static final DeferredHolder<Item, DrinkableItem> DIRTY_WATER_BOWL = ITEMS.register("dirty_water_bowl", 
        () -> new DrinkableItem(new Item.Properties()
            .stacksTo(16)
            .fireResistant(),
            net.minecraft.world.item.Items.BOWL, WaterPurity.DIRTY));
    
    public static final DeferredHolder<Item, DrinkableItem> PURIFIED_WATER_BOWL = ITEMS.register("purified_water_bowl", 
        () -> new DrinkableItem(new Item.Properties()
            .stacksTo(16),
            net.minecraft.world.item.Items.BOWL, WaterPurity.PURIFIED));
    
    public static final DeferredHolder<Item, DrinkableItem> DIRTY_WATER_BOTTLE = ITEMS.register("dirty_water_bottle", 
        () -> new DrinkableItem(new Item.Properties()
            .stacksTo(16)
            .fireResistant(),
            net.minecraft.world.item.Items.GLASS_BOTTLE, WaterPurity.DIRTY));
    
    public static final DeferredHolder<Item, DrinkableItem> PURIFIED_WATER_BOTTLE = ITEMS.register("purified_water_bottle", 
        () -> new DrinkableItem(new Item.Properties()
            .stacksTo(16),
            net.minecraft.world.item.Items.GLASS_BOTTLE, WaterPurity.PURIFIED));
    
    public static final DeferredHolder<Item, LeatherKettleItem> LEATHER_KETTLE = ITEMS.register("leather_kettle", 
        () -> new LeatherKettleItem(new Item.Properties()));
}