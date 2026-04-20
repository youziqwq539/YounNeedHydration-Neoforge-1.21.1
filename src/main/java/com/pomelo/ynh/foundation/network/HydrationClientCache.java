package com.pomelo.ynh.foundation.network;

import com.pomelo.ynh.foundation.hydration.HydrationEntry;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class HydrationClientCache {
    private static final Map<ResourceLocation, HydrationEntry> clientEntries = new ConcurrentHashMap<>();
    
    public static void setEntries(List<HydrationEntry> entries) {
        clientEntries.clear();
        for (HydrationEntry entry : entries) {
            clientEntries.put(entry.itemId(), entry);
        }
    }
    
    public static List<HydrationEntry> getEntries() {
        return new ArrayList<>(clientEntries.values());
    }
    
    public static HydrationEntry getEntry(ResourceLocation itemId) {
        return clientEntries.get(itemId);
    }
    
    public static boolean hasEntry(ResourceLocation itemId) {
        return clientEntries.containsKey(itemId);
    }
}
