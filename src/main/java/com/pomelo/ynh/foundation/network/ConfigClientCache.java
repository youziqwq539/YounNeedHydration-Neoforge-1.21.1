package com.pomelo.ynh.foundation.network;

import java.util.ArrayList;
import java.util.List;

public class ConfigClientCache {
    private static List<String> profileNames = new ArrayList<>();
    private static String activeProfileName = null;
    private static List<ConfigProfileListPacket.ProfileInfo> profiles = new ArrayList<>();
    
    public static void setProfileList(List<String> names, String active, List<ConfigProfileListPacket.ProfileInfo> profileInfos) {
        profileNames = new ArrayList<>(names);
        activeProfileName = active;
        profiles = new ArrayList<>(profileInfos);
    }
    
    public static void setActiveProfileName(String name) {
        activeProfileName = name;
    }
    
    public static List<String> getProfileNames() {
        return new ArrayList<>(profileNames);
    }
    
    public static String getActiveProfileName() {
        return activeProfileName;
    }
    
    public static List<ConfigProfileListPacket.ProfileInfo> getProfiles() {
        return new ArrayList<>(profiles);
    }
}
