package com.pomelo.ynh.foundation.hydration;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.pomelo.ynh.YouNeedHydration;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HydrationConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CONFIG_FOLDER = "hydration_configs";
    private static final String PROFILES_FILE = "profiles.json";
    
    private Path configPath;
    private Map<String, HydrationConfigProfile> profiles = new HashMap<>();
    private String activeProfileName = null;
    
    public HydrationConfigManager() {
    }
    
    public void setConfigPath(Path worldPath) {
        this.configPath = worldPath.resolve("data").resolve(CONFIG_FOLDER);
        loadProfiles();
    }
    
    public Path getConfigPath() {
        return configPath;
    }
    
    private void loadProfiles() {
        profiles.clear();
        
        if (configPath == null || !Files.exists(configPath)) {
            return;
        }
        
        Path profilesFile = configPath.resolve(PROFILES_FILE);
        if (Files.exists(profilesFile)) {
            try (BufferedReader reader = Files.newBufferedReader(profilesFile)) {
                JsonObject json = GSON.fromJson(reader, JsonObject.class);
                if (json.has("activeProfile")) {
                    activeProfileName = json.get("activeProfile").getAsString();
                }
                if (json.has("profiles")) {
                    JsonArray profilesArray = json.getAsJsonArray("profiles");
                    for (int i = 0; i < profilesArray.size(); i++) {
                        String profileName = profilesArray.get(i).getAsString();
                        Path profileFile = configPath.resolve(profileName + ".json");
                        if (Files.exists(profileFile)) {
                            try (BufferedReader profileReader = Files.newBufferedReader(profileFile)) {
                                String content = profileReader.lines().reduce("", (a, b) -> a + b + "\n");
                                HydrationConfigProfile profile = HydrationConfigProfile.fromJson(content);
                                if (profile != null) {
                                    profiles.put(profileName, profile);
                                }
                            }
                        }
                    }
                }
            } catch (IOException e) {
                YouNeedHydration.LOGGER.error("Failed to load profiles list", e);
            }
        }
        
        YouNeedHydration.LOGGER.info("Loaded {} hydration config profiles", profiles.size());
    }
    
    private void saveProfilesList() {
        if (configPath == null) {
            return;
        }
        
        try {
            Files.createDirectories(configPath);
            
            JsonObject json = new JsonObject();
            json.addProperty("activeProfile", activeProfileName != null ? activeProfileName : "");
            
            JsonArray profilesArray = new JsonArray();
            for (String profileName : profiles.keySet()) {
                profilesArray.add(profileName);
            }
            json.add("profiles", profilesArray);
            
            Path profilesFile = configPath.resolve(PROFILES_FILE);
            try (BufferedWriter writer = Files.newBufferedWriter(profilesFile)) {
                GSON.toJson(json, writer);
            }
        } catch (IOException e) {
            YouNeedHydration.LOGGER.error("Failed to save profiles list", e);
        }
    }
    
    private void saveProfile(HydrationConfigProfile profile) {
        if (configPath == null || profile == null) {
            return;
        }
        
        try {
            Files.createDirectories(configPath);
            
            Path profileFile = configPath.resolve(profile.getName() + ".json");
            try (BufferedWriter writer = Files.newBufferedWriter(profileFile)) {
                writer.write(profile.toJson());
            }
        } catch (IOException e) {
            YouNeedHydration.LOGGER.error("Failed to save profile: {}", profile.getName(), e);
        }
    }
    
    public List<String> getProfileNames() {
        return new ArrayList<>(profiles.keySet());
    }
    
    public List<HydrationConfigProfile> getProfiles() {
        return new ArrayList<>(profiles.values());
    }
    
    public HydrationConfigProfile getProfile(String name) {
        return profiles.get(name);
    }
    
    public String getActiveProfileName() {
        return activeProfileName;
    }
    
    public HydrationConfigProfile getActiveProfile() {
        if (activeProfileName == null) {
            return null;
        }
        return profiles.get(activeProfileName);
    }
    
    public void createProfile(String name) {
        createProfile(name, "");
    }
    
    public void createProfile(String name, String description) {
        if (profiles.containsKey(name)) {
            return;
        }
        
        HydrationConfigProfile profile = new HydrationConfigProfile(name, description, new ArrayList<>());
        profiles.put(name, profile);
        saveProfile(profile);
        saveProfilesList();
        
        YouNeedHydration.LOGGER.info("Created new hydration config profile: {}", name);
    }
    
    public void deleteProfile(String name) {
        if (name.equals(activeProfileName)) {
            activeProfileName = null;
        }
        
        profiles.remove(name);
        
        if (configPath != null) {
            Path profileFile = configPath.resolve(name + ".json");
            try {
                Files.deleteIfExists(profileFile);
            } catch (IOException e) {
                YouNeedHydration.LOGGER.error("Failed to delete profile file: {}", name, e);
            }
        }
        
        saveProfilesList();
        YouNeedHydration.LOGGER.info("Deleted hydration config profile: {}", name);
    }
    
    public void loadProfile(String name) {
        if (!profiles.containsKey(name)) {
            return;
        }
        
        activeProfileName = name;
        saveProfilesList();
        
        YouNeedHydration.LOGGER.info("Loaded hydration config profile: {}", name);
    }
    
    public void saveCurrentProfile(List<HydrationEntry> entries) {
        if (activeProfileName == null) {
            return;
        }
        
        HydrationConfigProfile profile = profiles.get(activeProfileName);
        if (profile != null) {
            profile.setEntries(entries);
            saveProfile(profile);
            YouNeedHydration.LOGGER.info("Saved current profile: {} with {} entries", activeProfileName, entries.size());
        }
    }
    
    public void updateProfile(String name, List<HydrationEntry> entries) {
        HydrationConfigProfile profile = profiles.get(name);
        if (profile != null) {
            profile.setEntries(entries);
            saveProfile(profile);
        }
    }
    
    public void renameProfile(String oldName, String newName) {
        if (!profiles.containsKey(oldName) || profiles.containsKey(newName)) {
            return;
        }
        
        HydrationConfigProfile profile = profiles.remove(oldName);
        profile.setName(newName);
        profiles.put(newName, profile);
        
        if (configPath != null) {
            try {
                Path oldFile = configPath.resolve(oldName + ".json");
                Files.deleteIfExists(oldFile);
            } catch (IOException e) {
                YouNeedHydration.LOGGER.error("Failed to delete old profile file", e);
            }
        }
        
        saveProfile(profile);
        saveProfilesList();
        
        if (oldName.equals(activeProfileName)) {
            activeProfileName = newName;
        }
    }
    
    public boolean hasActiveProfile() {
        return activeProfileName != null && profiles.containsKey(activeProfileName);
    }
}
