package com.pomelo.ynh.foundation.capability;

import net.minecraft.resources.ResourceLocation;

public interface IThirst {
    ResourceLocation CAPABILITY_ID = ResourceLocation.fromNamespaceAndPath("you_need_hydration", "thirst");
    
    int getThirst();
    void setThirst(int value);
    
    int getQuenched();
    void setQuenched(int value);
    
    float getExhaustion();
    void setExhaustion(float value);
    
    void setShouldTickThirst(boolean value);
    boolean getShouldTickThirst();
    
    void drink(int thirst, int quenched);
    void tick();
    
    void copyFrom(IThirst other);
}