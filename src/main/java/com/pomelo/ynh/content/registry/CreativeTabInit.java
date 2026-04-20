package com.pomelo.ynh.content.registry;

import com.pomelo.ynh.YouNeedHydration;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CreativeTabInit {
    public static final DeferredRegister<CreativeModeTab> TABS = 
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, YouNeedHydration.MODID);
    
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> HYDRATION_TAB = 
        TABS.register("hydration_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.you_need_hydration"))
            .icon(() -> new ItemStack(ItemInit.PURIFIED_WATER_BOWL.get()))
            .displayItems((parameters, output) -> {
                output.accept(ItemInit.DIRTY_WATER_BOWL.get());
                output.accept(ItemInit.PURIFIED_WATER_BOWL.get());
                output.accept(ItemInit.DIRTY_WATER_BOTTLE.get());
                output.accept(ItemInit.LEATHER_KETTLE.get());
            })
            .build());
}
