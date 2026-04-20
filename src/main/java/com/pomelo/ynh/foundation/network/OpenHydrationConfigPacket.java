package com.pomelo.ynh.foundation.network;

import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.hydration.HydrationConfigManager;
import com.pomelo.ynh.foundation.hydration.HydrationConfigProfile;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record OpenHydrationConfigPacket() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<OpenHydrationConfigPacket> TYPE = 
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(YouNeedHydration.MODID, "open_hydration_config"));
    
    public static final StreamCodec<ByteBuf, OpenHydrationConfigPacket> STREAM_CODEC = StreamCodec.of(
        OpenHydrationConfigPacket::encode,
        OpenHydrationConfigPacket::decode
    );
    
    private static void encode(ByteBuf buffer, OpenHydrationConfigPacket packet) {
    }
    
    private static OpenHydrationConfigPacket decode(ByteBuf buffer) {
        return new OpenHydrationConfigPacket();
    }
    
    public static void handle(OpenHydrationConfigPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                if (!serverPlayer.hasPermissions(2)) {
                    return;
                }
                
                HydrationConfigManager configManager = YouNeedHydration.getHydrationConfigManager();
                if (configManager != null) {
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
                    PacketDistributor.sendToPlayer(serverPlayer, response);
                }
            }
        });
    }
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
