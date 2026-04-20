package com.pomelo.ynh.foundation.hydration;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class HydrationConfigProfile {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    
    private String name;
    private String description;
    private long createdAt;
    private long modifiedAt;
    private List<HydrationEntry> entries;
    
    public HydrationConfigProfile(String name) {
        this.name = name;
        this.description = "";
        this.createdAt = System.currentTimeMillis();
        this.modifiedAt = this.createdAt;
        this.entries = new ArrayList<>();
    }
    
    public HydrationConfigProfile(String name, String description, List<HydrationEntry> entries) {
        this.name = name;
        this.description = description != null ? description : "";
        this.createdAt = System.currentTimeMillis();
        this.modifiedAt = this.createdAt;
        this.entries = new ArrayList<>(entries);
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
        this.modifiedAt = System.currentTimeMillis();
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
        this.modifiedAt = System.currentTimeMillis();
    }
    
    public long getCreatedAt() {
        return createdAt;
    }
    
    public long getModifiedAt() {
        return modifiedAt;
    }
    
    public List<HydrationEntry> getEntries() {
        return new ArrayList<>(entries);
    }
    
    public void setEntries(List<HydrationEntry> entries) {
        this.entries = new ArrayList<>(entries);
        this.modifiedAt = System.currentTimeMillis();
    }
    
    public void addEntry(HydrationEntry entry) {
        entries.removeIf(e -> e.itemId().equals(entry.itemId()));
        entries.add(entry);
        this.modifiedAt = System.currentTimeMillis();
    }
    
    public void removeEntry(ResourceLocation itemId) {
        entries.removeIf(e -> e.itemId().equals(itemId));
        this.modifiedAt = System.currentTimeMillis();
    }
    
    public String toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("name", name);
        json.addProperty("description", description);
        json.addProperty("createdAt", createdAt);
        json.addProperty("modifiedAt", modifiedAt);
        
        JsonArray entriesArray = new JsonArray();
        for (HydrationEntry entry : entries) {
            JsonObject entryJson = new JsonObject();
            entryJson.addProperty("item", entry.itemId().toString());
            entryJson.addProperty("thirst_restoration", entry.thirstRestoration());
            entryJson.addProperty("quenched_restoration", entry.quenchedRestoration());
            entryJson.addProperty("is_dirty", entry.isDirty());
            entryJson.addProperty("enabled", entry.enabled());
            entryJson.addProperty("thirst_effect_duration", entry.thirstEffectDuration());
            entriesArray.add(entryJson);
        }
        json.add("entries", entriesArray);
        
        return GSON.toJson(json);
    }
    
    public static HydrationConfigProfile fromJson(String jsonString) {
        try {
            JsonObject json = GSON.fromJson(jsonString, JsonObject.class);
            String name = json.get("name").getAsString();
            String description = json.has("description") ? json.get("description").getAsString() : "";
            
            HydrationConfigProfile profile = new HydrationConfigProfile(name);
            profile.description = description;
            
            if (json.has("createdAt")) {
                profile.createdAt = json.get("createdAt").getAsLong();
            }
            if (json.has("modifiedAt")) {
                profile.modifiedAt = json.get("modifiedAt").getAsLong();
            }
            
            if (json.has("entries")) {
                JsonArray entriesArray = json.getAsJsonArray("entries");
                for (int i = 0; i < entriesArray.size(); i++) {
                    JsonObject entryJson = entriesArray.get(i).getAsJsonObject();
                    ResourceLocation itemId = ResourceLocation.parse(entryJson.get("item").getAsString());
                    int thirst = entryJson.get("thirst_restoration").getAsInt();
                    int quenched = entryJson.get("quenched_restoration").getAsInt();
                    boolean isDirty = entryJson.has("is_dirty") && entryJson.get("is_dirty").getAsBoolean();
                    boolean enabled = !entryJson.has("enabled") || entryJson.get("enabled").getAsBoolean();
                    int duration = entryJson.has("thirst_effect_duration") 
                        ? entryJson.get("thirst_effect_duration").getAsInt() 
                        : HydrationEntry.DEFAULT_EFFECT_DURATION;
                    
                    profile.entries.add(new HydrationEntry(itemId, thirst, quenched, isDirty, enabled, duration));
                }
            }
            
            return profile;
        } catch (Exception e) {
            return null;
        }
    }
    
    @Override
    public String toString() {
        return name;
    }
}
