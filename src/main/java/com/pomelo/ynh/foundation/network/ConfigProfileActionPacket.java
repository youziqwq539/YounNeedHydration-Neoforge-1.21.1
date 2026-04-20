package com.pomelo.ynh.foundation.network;

import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.hydration.HydrationConfigManager;
import com.pomelo.ynh.foundation.hydration.HydrationConfigProfile;
import com.pomelo.ynh.foundation.hydration.HydrationDataManager;
import com.pomelo.ynh.foundation.hydration.HydrationEntry;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public record ConfigProfileActionPacket(
    Action action,
    String profileName,
    String profileData
) implements CustomPacketPayload {
    
    public enum Action {
        CREATE,
        DELETE,
        LOAD,
        EXPORT_DATAPACK,
        OPEN_FOLDER,
        SAVE_CURRENT,
        RENAME
    }
    
    public static final Type<ConfigProfileActionPacket> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(YouNeedHydration.MODID, "config_profile_action")
    );
    
    public static final StreamCodec<ByteBuf, ConfigProfileActionPacket> STREAM_CODEC = StreamCodec.of(
        ConfigProfileActionPacket::encode,
        ConfigProfileActionPacket::decode
    );
    
    private static void encode(ByteBuf buffer, ConfigProfileActionPacket packet) {
        buffer.writeInt(packet.action.ordinal());
        ByteBufCodecs.STRING_UTF8.encode(buffer, packet.profileName != null ? packet.profileName : "");
        ByteBufCodecs.STRING_UTF8.encode(buffer, packet.profileData != null ? packet.profileData : "");
    }
    
    private static ConfigProfileActionPacket decode(ByteBuf buffer) {
        Action action = Action.values()[buffer.readInt()];
        String profileName = ByteBufCodecs.STRING_UTF8.decode(buffer);
        String profileData = ByteBufCodecs.STRING_UTF8.decode(buffer);
        
        if (profileName.isEmpty()) profileName = null;
        if (profileData.isEmpty()) profileData = null;
        
        return new ConfigProfileActionPacket(action, profileName, profileData);
    }
    
    public static void handle(ConfigProfileActionPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer serverPlayer)) {
                return;
            }
            
            HydrationConfigManager configManager = YouNeedHydration.getHydrationConfigManager();
            if (configManager == null) {
                YouNeedHydration.LOGGER.warn("HydrationConfigManager is null");
                return;
            }
            
            switch (packet.action) {
                case CREATE -> {
                    YouNeedHydration.LOGGER.info("CREATE action received: profileName={}", packet.profileName);
                    configManager.createProfile(packet.profileName);
                    sendProfileListResponse(serverPlayer);
                }
                case DELETE -> {
                    configManager.deleteProfile(packet.profileName);
                    sendProfileListResponse(serverPlayer);
                }
                case LOAD -> {
                    configManager.loadProfile(packet.profileName);
                    HydrationConfigProfile profile = configManager.getActiveProfile();
                    if (profile != null) {
                        HydrationDataManager dataManager = YouNeedHydration.getHydrationDataManager();
                        if (dataManager != null) {
                            dataManager.applyProfile(profile);
                        }
                        sendEntriesResponse(serverPlayer, profile.getEntries(), packet.profileName);
                    }
                }
                case EXPORT_DATAPACK -> {
                    exportAsDatapack(serverPlayer, packet.profileName, configManager);
                }
                case OPEN_FOLDER -> {
                    openConfigFolder(serverPlayer, configManager);
                }
                case SAVE_CURRENT -> {
                    HydrationDataManager dataManager = YouNeedHydration.getHydrationDataManager();
                    if (dataManager != null) {
                        List<HydrationEntry> entries = new ArrayList<>(dataManager.getRuntimeEntries());
                        YouNeedHydration.LOGGER.info("SAVE_CURRENT: profileName={}, entries count={}", packet.profileName, entries.size());
                        if (packet.profileName != null) {
                            configManager.updateProfile(packet.profileName, entries);
                            YouNeedHydration.LOGGER.info("Saved profile: {} with {} entries", packet.profileName, entries.size());
                        } else {
                            configManager.saveCurrentProfile(entries);
                        }
                    }
                }
                case RENAME -> {
                    if (packet.profileName != null && packet.profileData != null) {
                        configManager.renameProfile(packet.profileName, packet.profileData);
                        sendProfileListResponse(serverPlayer);
                    }
                }
            }
        });
    }
    
    private static void openConfigFolder(ServerPlayer player, HydrationConfigManager configManager) {
        Path datapackPath = player.server.getWorldPath(net.minecraft.world.level.storage.LevelResource.DATAPACK_DIR);
        try {
            Files.createDirectories(datapackPath);
            OpenFolderResponsePacket response = new OpenFolderResponsePacket(datapackPath.toAbsolutePath().toString());
            PacketDistributor.sendToPlayer(player, response);
        } catch (IOException e) {
            YouNeedHydration.LOGGER.error("Failed to create datapacks folder", e);
        }
    }
    
    private static void exportAsDatapack(ServerPlayer player, String profileName, HydrationConfigManager configManager) {
        HydrationConfigProfile profile = configManager.getProfile(profileName);
        if (profile == null) {
            YouNeedHydration.LOGGER.warn("Profile not found: {}", profileName);
            return;
        }
        
        Path datapackPath = player.server.getWorldPath(net.minecraft.world.level.storage.LevelResource.DATAPACK_DIR)
            .resolve("hydration_" + sanitizeFileName(profileName));
        
        try {
            Files.createDirectories(datapackPath);
            
            Path dataPath = datapackPath.resolve("data").resolve("you_need_hydration").resolve("hydration_items");
            Files.createDirectories(dataPath);
            
            for (HydrationEntry entry : profile.getEntries()) {
                String fileName = sanitizeFileName(entry.itemId().getPath()) + ".json";
                Path entryFile = dataPath.resolve(fileName);
                
                StringBuilder json = new StringBuilder();
                json.append("{\n");
                json.append("  \"item\": \"").append(entry.itemId()).append("\",\n");
                json.append("  \"thirst_restoration\": ").append(entry.thirstRestoration()).append(",\n");
                json.append("  \"quenched_restoration\": ").append(entry.quenchedRestoration()).append(",\n");
                json.append("  \"is_dirty\": ").append(entry.isDirty()).append(",\n");
                json.append("  \"enabled\": ").append(entry.enabled()).append(",\n");
                json.append("  \"thirst_effect_duration\": ").append(entry.thirstEffectDuration()).append("\n");
                json.append("}");
                
                try (BufferedWriter writer = Files.newBufferedWriter(entryFile)) {
                    writer.write(json.toString());
                }
            }
            
            Path packMcmeta = datapackPath.resolve("pack.mcmeta");
            try (BufferedWriter writer = Files.newBufferedWriter(packMcmeta)) {
                writer.write("{\n");
                writer.write("  \"pack\": {\n");
                writer.write("    \"description\": \"Hydration config: " + profileName + "\",\n");
                writer.write("    \"pack_format\": 34\n");
                writer.write("  }\n");
                writer.write("}");
            }
            
            YouNeedHydration.LOGGER.info("Exported datapack to: {}", datapackPath);
            
        } catch (IOException e) {
            YouNeedHydration.LOGGER.error("Failed to export datapack", e);
        }
    }
    
    private static String sanitizeFileName(String name) {
        return name.replaceAll("[^a-zA-Z0-9_-]", "_");
    }
    
    public static void sendProfileListResponse(ServerPlayer player) {
        HydrationConfigManager configManager = YouNeedHydration.getHydrationConfigManager();
        if (configManager == null) return;
        
        List<String> profileNames = configManager.getProfileNames();
        String activeProfileName = configManager.getActiveProfileName();
        List<ConfigProfileListPacket.ProfileInfo> profiles = new ArrayList<>();
        
        for (HydrationConfigProfile profile : configManager.getProfiles()) {
            profiles.add(new ConfigProfileListPacket.ProfileInfo(
                profile.getName(),
                profile.getDescription(),
                profile.getEntries().size(),
                profile.getModifiedAt()
            ));
        }
        
        ConfigProfileListPacket response = new ConfigProfileListPacket(profileNames, activeProfileName, profiles);
        PacketDistributor.sendToPlayer(player, response);
    }
    
    private static void sendEntriesResponse(ServerPlayer player, List<HydrationEntry> entries, String profileName) {
        HydrationConfigSyncPacket response = new HydrationConfigSyncPacket(entries, profileName);
        PacketDistributor.sendToPlayer(player, response);
    }
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
