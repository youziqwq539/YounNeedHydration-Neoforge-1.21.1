package com.pomelo.ynh.foundation.network;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.hydration.HydrationConfigManager;
import com.pomelo.ynh.foundation.hydration.HydrationConfigProfile;
import com.pomelo.ynh.foundation.hydration.HydrationEntry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class DatapackScanner {
    private static final Gson GSON = new Gson();
    
    public static void scanAndSendList(ServerPlayer player) {
        List<DatapackListResponsePacket.DatapackInfo> datapacks = new ArrayList<>();
        
        Path worldDatapackDir = player.server.getWorldPath(net.minecraft.world.level.storage.LevelResource.DATAPACK_DIR);
        scanDatapackDirectory(worldDatapackDir, datapacks, false);
        
        Path globalDatapackDir = player.server.getServerDirectory().resolve("global_packs").resolve("required_data");
        scanDatapackDirectory(globalDatapackDir, datapacks, true);
        
        Path openloaderDir = player.server.getServerDirectory().resolve("config").resolve("openloader").resolve("packs");
        scanDatapackDirectory(openloaderDir, datapacks, true);
        
        Path paxiDir = player.server.getServerDirectory().resolve("config").resolve("paxi").resolve("datapacks");
        scanDatapackDirectory(paxiDir, datapacks, true);
        
        sendResponse(player, datapacks);
    }
    
    private static void scanDatapackDirectory(Path datapackDir, List<DatapackListResponsePacket.DatapackInfo> datapacks, boolean isGlobal) {
        if (!Files.exists(datapackDir)) {
            return;
        }
        
        try {
            Files.list(datapackDir).forEach(path -> {
                if (Files.isDirectory(path)) {
                    DatapackListResponsePacket.DatapackInfo info = scanDatapack(path, isGlobal);
                    if (info != null) {
                        datapacks.add(info);
                    }
                } else if (path.toString().endsWith(".zip")) {
                    DatapackListResponsePacket.DatapackInfo info = scanZipDatapack(path, isGlobal);
                    if (info != null) {
                        datapacks.add(info);
                    }
                }
            });
        } catch (IOException e) {
            YouNeedHydration.LOGGER.error("Failed to scan datapacks in: {}", datapackDir, e);
        }
    }
    
    private static DatapackListResponsePacket.DatapackInfo scanDatapack(Path datapackPath, boolean isGlobal) {
        Path hydrationItemsPath = datapackPath.resolve("data").resolve("you_need_hydration").resolve("hydration_items");
        if (!Files.exists(hydrationItemsPath) || !Files.isDirectory(hydrationItemsPath)) {
            return null;
        }
        
        String datapackName = datapackPath.getFileName().toString();
        int entryCount = 0;
        
        try {
            entryCount = (int) Files.list(hydrationItemsPath)
                .filter(p -> p.toString().endsWith(".json"))
                .count();
        } catch (IOException e) {
            YouNeedHydration.LOGGER.error("Failed to count entries in datapack: {}", datapackName, e);
        }
        
        if (entryCount == 0) {
            return null;
        }
        
        return new DatapackListResponsePacket.DatapackInfo(
            datapackName,
            datapackPath.toAbsolutePath().toString(),
            entryCount,
            isGlobal
        );
    }
    
    private static DatapackListResponsePacket.DatapackInfo scanZipDatapack(Path zipPath, boolean isGlobal) {
        String datapackName = zipPath.getFileName().toString();
        int entryCount = 0;
        
        try (ZipFile zipFile = new ZipFile(zipPath.toFile())) {
            var entries = zipFile.entries();
            while (entries.hasMoreElements()) {
                ZipEntry entry = entries.nextElement();
                if (entry.getName().startsWith("data/you_need_hydration/hydration_items/") 
                    && entry.getName().endsWith(".json") 
                    && !entry.isDirectory()) {
                    entryCount++;
                }
            }
        } catch (IOException e) {
            YouNeedHydration.LOGGER.error("Failed to scan zip datapack: {}", datapackName, e);
            return null;
        }
        
        if (entryCount == 0) {
            return null;
        }
        
        return new DatapackListResponsePacket.DatapackInfo(
            datapackName,
            zipPath.toAbsolutePath().toString(),
            entryCount,
            isGlobal
        );
    }
    
    private static void sendResponse(ServerPlayer player, List<DatapackListResponsePacket.DatapackInfo> datapacks) {
        DatapackListResponsePacket response = new DatapackListResponsePacket(datapacks);
        PacketDistributor.sendToPlayer(player, response);
    }
    
    public static void importDatapack(ServerPlayer player, String datapackPath, String profileName) {
        HydrationConfigManager configManager = YouNeedHydration.getHydrationConfigManager();
        if (configManager == null) {
            YouNeedHydration.LOGGER.warn("HydrationConfigManager is null");
            PacketDistributor.sendToPlayer(player, new DatapackImportResponsePacket(false, "配置管理器未初始化"));
            return;
        }
        
        Path path = Path.of(datapackPath);
        List<HydrationEntry> entries = new ArrayList<>();
        
        if (datapackPath.endsWith(".zip")) {
            entries = importFromZip(path);
        } else {
            entries = importFromDirectory(path);
        }
        
        if (entries.isEmpty()) {
            YouNeedHydration.LOGGER.warn("No valid hydration entries found in datapack");
            PacketDistributor.sendToPlayer(player, new DatapackImportResponsePacket(false, "数据包中没有有效的配置条目"));
            return;
        }
        
        String finalName = profileName;
        if (finalName == null || finalName.isEmpty()) {
            finalName = path.getFileName().toString();
            if (finalName.endsWith(".zip")) {
                finalName = finalName.substring(0, finalName.length() - 4);
            }
        }
        
        String baseName = finalName;
        int counter = 1;
        while (configManager.getProfileNames().contains(finalName)) {
            finalName = baseName + "_" + counter;
            counter++;
        }
        
        configManager.createProfile(finalName, "Imported from datapack");
        configManager.updateProfile(finalName, entries);
        
        YouNeedHydration.LOGGER.info("Imported datapack {} as profile {} with {} entries", 
            path.getFileName(), finalName, entries.size());
        
        ConfigProfileActionPacket.sendProfileListResponse(player);
        PacketDistributor.sendToPlayer(player, new DatapackImportResponsePacket(true, finalName));
    }
    
    private static List<HydrationEntry> importFromDirectory(Path datapackPath) {
        List<HydrationEntry> entries = new ArrayList<>();
        Path hydrationItemsPath = datapackPath.resolve("data").resolve("you_need_hydration").resolve("hydration_items");
        
        if (!Files.exists(hydrationItemsPath)) {
            return entries;
        }
        
        try {
            Files.list(hydrationItemsPath)
                .filter(p -> p.toString().endsWith(".json"))
                .forEach(p -> {
                    HydrationEntry entry = parseEntry(p);
                    if (entry != null) {
                        entries.add(entry);
                    }
                });
        } catch (IOException e) {
            YouNeedHydration.LOGGER.error("Failed to list hydration item files", e);
        }
        
        return entries;
    }
    
    private static List<HydrationEntry> importFromZip(Path zipPath) {
        List<HydrationEntry> entries = new ArrayList<>();
        
        try (ZipFile zipFile = new ZipFile(zipPath.toFile())) {
            var zipEntries = zipFile.entries();
            while (zipEntries.hasMoreElements()) {
                ZipEntry entry = zipEntries.nextElement();
                if (entry.getName().startsWith("data/you_need_hydration/hydration_items/") 
                    && entry.getName().endsWith(".json") 
                    && !entry.isDirectory()) {
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(zipFile.getInputStream(entry)))) {
                        HydrationEntry hydrationEntry = parseEntryFromReader(reader);
                        if (hydrationEntry != null) {
                            entries.add(hydrationEntry);
                        }
                    }
                }
            }
        } catch (IOException e) {
            YouNeedHydration.LOGGER.error("Failed to read zip datapack: {}", zipPath, e);
        }
        
        return entries;
    }
    
    private static HydrationEntry parseEntry(Path file) {
        try (BufferedReader reader = Files.newBufferedReader(file)) {
            return parseEntryFromReader(reader);
        } catch (Exception e) {
            YouNeedHydration.LOGGER.error("Failed to parse hydration entry: {}", file, e);
            return null;
        }
    }
    
    private static HydrationEntry parseEntryFromReader(BufferedReader reader) {
        try {
            JsonObject json = GSON.fromJson(reader, JsonObject.class);
            
            String itemStr = json.has("item") ? json.get("item").getAsString() : "";
            if (itemStr.isEmpty()) {
                return null;
            }
            
            ResourceLocation itemId = ResourceLocation.tryParse(itemStr);
            if (itemId == null) {
                return null;
            }
            
            int thirstRestoration = json.has("thirst_restoration") ? json.get("thirst_restoration").getAsInt() : 0;
            int quenchedRestoration = json.has("quenched_restoration") ? json.get("quenched_restoration").getAsInt() : 0;
            boolean isDirty = json.has("is_dirty") && json.get("is_dirty").getAsBoolean();
            boolean enabled = !json.has("enabled") || json.get("enabled").getAsBoolean();
            int thirstEffectDuration = json.has("thirst_effect_duration") ? json.get("thirst_effect_duration").getAsInt() : 0;
            
            return new HydrationEntry(itemId, thirstRestoration, quenchedRestoration, isDirty, enabled, thirstEffectDuration);
        } catch (Exception e) {
            YouNeedHydration.LOGGER.error("Failed to parse hydration entry from reader", e);
            return null;
        }
    }
}
