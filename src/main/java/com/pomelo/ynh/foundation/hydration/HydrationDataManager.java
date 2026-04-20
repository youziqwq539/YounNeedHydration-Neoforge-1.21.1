package com.pomelo.ynh.foundation.hydration;

import com.google.common.collect.ImmutableMap;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.pomelo.ynh.YouNeedHydration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class HydrationDataManager extends SimpleJsonResourceReloadListener {
    private static final String FOLDER = "hydration_items";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String SAVE_FILE_NAME = "hydration_overrides.json";
    
    private static HydrationDataManager instance;
    
    private Map<ResourceLocation, HydrationEntry> hydrationEntries = new HashMap<>();
    private Map<ResourceLocation, HydrationEntry> runtimeOverrides = new HashMap<>();
    private Set<ResourceLocation> removedEntries = new HashSet<>();
    private Path savePath;

    public HydrationDataManager() {
        super(GSON, FOLDER);
        instance = this;
    }

    public static HydrationDataManager getInstance() {
        return instance;
    }
    
    public void setSavePath(MinecraftServer server) {
        this.savePath = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("data").resolve(SAVE_FILE_NAME);
        loadOverrides();
    }
    
    private void loadOverrides() {
        if (savePath == null || !Files.exists(savePath)) {
            return;
        }
        
        try (BufferedReader reader = Files.newBufferedReader(savePath)) {
            JsonObject json = GSON.fromJson(reader, JsonObject.class);
            runtimeOverrides.clear();
            removedEntries.clear();
            
            for (String key : json.keySet()) {
                try {
                    ResourceLocation itemId = ResourceLocation.parse(key);
                    JsonObject entryJson = json.getAsJsonObject(key);
                    
                    if (entryJson.has("removed") && entryJson.get("removed").getAsBoolean()) {
                        removedEntries.add(itemId);
                    } else {
                        int thirst = entryJson.get("thirst_restoration").getAsInt();
                        int quenched = entryJson.get("quenched_restoration").getAsInt();
                        boolean isDirty = entryJson.has("is_dirty") && entryJson.get("is_dirty").getAsBoolean();
                        boolean enabled = !entryJson.has("enabled") || entryJson.get("enabled").getAsBoolean();
                        int effectDuration = entryJson.has("thirst_effect_duration") 
                            ? entryJson.get("thirst_effect_duration").getAsInt() 
                            : HydrationEntry.DEFAULT_EFFECT_DURATION;
                        
                        runtimeOverrides.put(itemId, new HydrationEntry(itemId, thirst, quenched, isDirty, enabled, effectDuration));
                    }
                } catch (Exception e) {
                    YouNeedHydration.LOGGER.error("Failed to load override for {}", key, e);
                }
            }
            
            YouNeedHydration.LOGGER.info("Loaded {} hydration overrides and {} removed entries from {}", 
                runtimeOverrides.size(), removedEntries.size(), savePath);
        } catch (IOException e) {
            YouNeedHydration.LOGGER.error("Failed to load hydration overrides", e);
        }
    }
    
    private void saveOverrides() {
        if (savePath == null) {
            return;
        }
        
        try {
            Files.createDirectories(savePath.getParent());
            
            JsonObject json = new JsonObject();
            
            for (ResourceLocation removed : removedEntries) {
                JsonObject entryJson = new JsonObject();
                entryJson.addProperty("removed", true);
                json.add(removed.toString(), entryJson);
            }
            
            for (Map.Entry<ResourceLocation, HydrationEntry> entry : runtimeOverrides.entrySet()) {
                JsonObject entryJson = new JsonObject();
                entryJson.addProperty("thirst_restoration", entry.getValue().thirstRestoration());
                entryJson.addProperty("quenched_restoration", entry.getValue().quenchedRestoration());
                entryJson.addProperty("is_dirty", entry.getValue().isDirty());
                entryJson.addProperty("enabled", entry.getValue().enabled());
                entryJson.addProperty("thirst_effect_duration", entry.getValue().thirstEffectDuration());
                json.add(entry.getKey().toString(), entryJson);
            }
            
            try (BufferedWriter writer = Files.newBufferedWriter(savePath)) {
                GSON.toJson(json, writer);
            }
            
            YouNeedHydration.LOGGER.debug("Saved hydration overrides to {}", savePath);
        } catch (IOException e) {
            YouNeedHydration.LOGGER.error("Failed to save hydration overrides", e);
        }
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> data, ResourceManager resourceManager, ProfilerFiller profiler) {
        ImmutableMap.Builder<ResourceLocation, HydrationEntry> builder = ImmutableMap.builder();
        
        data.forEach((location, jsonElement) -> {
            try {
                if (jsonElement.isJsonObject()) {
                    var json = jsonElement.getAsJsonObject();
                    ResourceLocation itemId = ResourceLocation.parse(json.get("item").getAsString());
                    int thirst = json.get("thirst_restoration").getAsInt();
                    int quenched = json.get("quenched_restoration").getAsInt();
                    boolean isDirty = json.has("is_dirty") && json.get("is_dirty").getAsBoolean();
                    boolean enabled = !json.has("enabled") || json.get("enabled").getAsBoolean();
                    int effectDuration = json.has("thirst_effect_duration") 
                        ? json.get("thirst_effect_duration").getAsInt() 
                        : HydrationEntry.DEFAULT_EFFECT_DURATION;
                    
                    HydrationEntry entry = new HydrationEntry(itemId, thirst, quenched, isDirty, enabled, effectDuration);
                    builder.put(itemId, entry);
                    
                    YouNeedHydration.LOGGER.debug("Loaded hydration entry for item: {} -> thirst: {}, quenched: {}", 
                        itemId, thirst, quenched);
                }
            } catch (Exception e) {
                YouNeedHydration.LOGGER.error("Failed to parse hydration entry from {}", location, e);
            }
        });
        
        hydrationEntries = builder.build();
        YouNeedHydration.LOGGER.info("Loaded {} hydration item entries", hydrationEntries.size());
    }

    public Optional<HydrationEntry> getEntry(ResourceLocation itemId) {
        if (removedEntries.contains(itemId)) {
            return Optional.empty();
        }
        if (runtimeOverrides.containsKey(itemId)) {
            return Optional.of(runtimeOverrides.get(itemId));
        }
        return Optional.ofNullable(hydrationEntries.get(itemId));
    }

    public Optional<HydrationEntry> getEntry(Item item) {
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
        return getEntry(itemId);
    }

    public boolean hasHydration(Item item) {
        return getEntry(item).isPresent();
    }

    public int getThirstRestoration(Item item) {
        return getEntry(item).map(HydrationEntry::thirstRestoration).orElse(0);
    }

    public int getQuenchedRestoration(Item item) {
        return getEntry(item).map(HydrationEntry::quenchedRestoration).orElse(0);
    }

    public boolean isDirty(Item item) {
        return getEntry(item).map(HydrationEntry::isDirty).orElse(false);
    }

    public boolean isEnabled(Item item) {
        return getEntry(item).map(HydrationEntry::enabled).orElse(false);
    }

    public void setRuntimeOverride(ResourceLocation itemId, HydrationEntry entry) {
        removedEntries.remove(itemId);
        runtimeOverrides.put(itemId, entry);
        YouNeedHydration.LOGGER.info("setRuntimeOverride: itemId={}, runtimeOverrides size={}", itemId, runtimeOverrides.size());
        saveOverrides();
    }

    public void removeRuntimeOverride(ResourceLocation itemId) {
        runtimeOverrides.remove(itemId);
        if (hydrationEntries.containsKey(itemId)) {
            removedEntries.add(itemId);
        }
        saveOverrides();
    }

    public void clearRuntimeOverrides() {
        runtimeOverrides.clear();
        removedEntries.clear();
        saveOverrides();
    }

    public Collection<HydrationEntry> getAllEntries() {
        Map<ResourceLocation, HydrationEntry> all = new HashMap<>();
        for (Map.Entry<ResourceLocation, HydrationEntry> entry : hydrationEntries.entrySet()) {
            if (!removedEntries.contains(entry.getKey())) {
                all.put(entry.getKey(), entry.getValue());
            }
        }
        all.putAll(runtimeOverrides);
        return all.values();
    }

    public Map<ResourceLocation, HydrationEntry> getAllEntriesMap() {
        Map<ResourceLocation, HydrationEntry> all = new HashMap<>();
        for (Map.Entry<ResourceLocation, HydrationEntry> entry : hydrationEntries.entrySet()) {
            if (!removedEntries.contains(entry.getKey())) {
                all.put(entry.getKey(), entry.getValue());
            }
        }
        all.putAll(runtimeOverrides);
        return all;
    }
    
    public Collection<HydrationEntry> getRuntimeEntries() {
        return new ArrayList<>(runtimeOverrides.values());
    }
    
    public void applyProfile(HydrationConfigProfile profile) {
        runtimeOverrides.clear();
        removedEntries.clear();
        
        for (HydrationEntry entry : profile.getEntries()) {
            runtimeOverrides.put(entry.itemId(), entry);
        }
        
        YouNeedHydration.LOGGER.info("applyProfile: profile={}, entries loaded={}, runtimeOverrides size={}", 
            profile.getName(), profile.getEntries().size(), runtimeOverrides.size());
        
        saveOverrides();
        YouNeedHydration.LOGGER.info("Applied profile '{}' with {} entries", profile.getName(), profile.getEntries().size());
    }
}
