package com.pomelo.ynh.foundation.network;

import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.gui.HydrationConfigScreen;
import com.pomelo.ynh.foundation.hydration.HydrationEntry;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record HydrationConfigSyncPacket(List<HydrationEntry> entries, String profileName) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<HydrationConfigSyncPacket> TYPE = 
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(YouNeedHydration.MODID, "hydration_config_sync"));
    
    public static final StreamCodec<ByteBuf, HydrationConfigSyncPacket> STREAM_CODEC = StreamCodec.of(
        HydrationConfigSyncPacket::encode,
        HydrationConfigSyncPacket::decode
    );
    
    public HydrationConfigSyncPacket(List<HydrationEntry> entries) {
        this(entries, null);
    }
    
    private static void encode(ByteBuf buffer, HydrationConfigSyncPacket packet) {
        buffer.writeInt(packet.entries.size());
        for (HydrationEntry entry : packet.entries) {
            ResourceLocation.STREAM_CODEC.encode(buffer, entry.itemId());
            buffer.writeInt(entry.thirstRestoration());
            buffer.writeInt(entry.quenchedRestoration());
            buffer.writeBoolean(entry.isDirty());
            buffer.writeBoolean(entry.enabled());
            buffer.writeInt(entry.thirstEffectDuration());
        }
        buffer.writeBoolean(packet.profileName != null);
        if (packet.profileName != null) {
            ByteBufCodecs.STRING_UTF8.encode(buffer, packet.profileName);
        }
    }
    
    private static HydrationConfigSyncPacket decode(ByteBuf buffer) {
        int size = buffer.readInt();
        List<HydrationEntry> entries = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            ResourceLocation itemId = ResourceLocation.STREAM_CODEC.decode(buffer);
            int thirst = buffer.readInt();
            int quenched = buffer.readInt();
            boolean isDirty = buffer.readBoolean();
            boolean enabled = buffer.readBoolean();
            int effectDuration = buffer.readInt();
            entries.add(new HydrationEntry(itemId, thirst, quenched, isDirty, enabled, effectDuration));
        }
        String profileName = null;
        if (buffer.readBoolean()) {
            profileName = ByteBufCodecs.STRING_UTF8.decode(buffer);
        }
        return new HydrationConfigSyncPacket(entries, profileName);
    }
    
    public static void handle(HydrationConfigSyncPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            HydrationClientCache.setEntries(packet.entries());
            if (packet.profileName() != null) {
                ConfigClientCache.setActiveProfileName(packet.profileName());
            }
            Minecraft.getInstance().execute(() -> {
                Minecraft.getInstance().setScreen(new HydrationConfigScreen(packet.profileName()));
            });
        });
    }
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
