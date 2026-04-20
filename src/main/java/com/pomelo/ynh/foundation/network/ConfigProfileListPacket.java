package com.pomelo.ynh.foundation.network;

import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.gui.ConfigSelectionScreen;
import com.pomelo.ynh.foundation.hydration.HydrationConfigManager;
import com.pomelo.ynh.foundation.hydration.HydrationConfigProfile;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record ConfigProfileListPacket(
    List<String> profileNames,
    String activeProfileName,
    List<ProfileInfo> profiles
) implements CustomPacketPayload {
    
    public static final Type<ConfigProfileListPacket> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(YouNeedHydration.MODID, "config_profile_list")
    );
    
    public static final StreamCodec<ByteBuf, ConfigProfileListPacket> STREAM_CODEC = StreamCodec.of(
        ConfigProfileListPacket::encode,
        ConfigProfileListPacket::decode
    );
    
    public record ProfileInfo(String name, String description, int entryCount, long modifiedAt) {}
    
    private static void encode(ByteBuf buffer, ConfigProfileListPacket packet) {
        buffer.writeInt(packet.profileNames.size());
        for (String name : packet.profileNames) {
            ByteBufCodecs.STRING_UTF8.encode(buffer, name);
        }
        
        ByteBufCodecs.STRING_UTF8.encode(buffer, packet.activeProfileName != null ? packet.activeProfileName : "");
        
        buffer.writeInt(packet.profiles.size());
        for (ProfileInfo info : packet.profiles) {
            ByteBufCodecs.STRING_UTF8.encode(buffer, info.name());
            ByteBufCodecs.STRING_UTF8.encode(buffer, info.description() != null ? info.description() : "");
            buffer.writeInt(info.entryCount());
            buffer.writeLong(info.modifiedAt());
        }
    }
    
    private static ConfigProfileListPacket decode(ByteBuf buffer) {
        int nameCount = buffer.readInt();
        List<String> profileNames = new ArrayList<>();
        for (int i = 0; i < nameCount; i++) {
            profileNames.add(ByteBufCodecs.STRING_UTF8.decode(buffer));
        }
        
        String activeProfileName = ByteBufCodecs.STRING_UTF8.decode(buffer);
        if (activeProfileName.isEmpty()) {
            activeProfileName = null;
        }
        
        int infoCount = buffer.readInt();
        List<ProfileInfo> profiles = new ArrayList<>();
        for (int i = 0; i < infoCount; i++) {
            String name = ByteBufCodecs.STRING_UTF8.decode(buffer);
            String description = ByteBufCodecs.STRING_UTF8.decode(buffer);
            int entryCount = buffer.readInt();
            long modifiedAt = buffer.readLong();
            profiles.add(new ProfileInfo(name, description, entryCount, modifiedAt));
        }
        
        return new ConfigProfileListPacket(profileNames, activeProfileName, profiles);
    }
    
    public static void handle(ConfigProfileListPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            ConfigClientCache.setProfileList(packet.profileNames, packet.activeProfileName, packet.profiles);
            Minecraft.getInstance().execute(() -> {
                var currentScreen = Minecraft.getInstance().screen;
                if (currentScreen instanceof ConfigSelectionScreen screen) {
                    screen.refreshList();
                }
            });
        });
    }
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
