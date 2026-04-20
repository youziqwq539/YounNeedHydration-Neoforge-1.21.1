package com.pomelo.ynh.foundation.network;

import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.hydration.HydrationEntry;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record HydrationDataSyncPacket(List<HydrationEntry> entries) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<HydrationDataSyncPacket> TYPE = 
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(YouNeedHydration.MODID, "hydration_data_sync"));
    
    public static final StreamCodec<ByteBuf, HydrationDataSyncPacket> STREAM_CODEC = StreamCodec.of(
        HydrationDataSyncPacket::encode,
        HydrationDataSyncPacket::decode
    );
    
    private static void encode(ByteBuf buffer, HydrationDataSyncPacket packet) {
        buffer.writeInt(packet.entries.size());
        for (HydrationEntry entry : packet.entries) {
            ResourceLocation.STREAM_CODEC.encode(buffer, entry.itemId());
            buffer.writeInt(entry.thirstRestoration());
            buffer.writeInt(entry.quenchedRestoration());
            buffer.writeBoolean(entry.isDirty());
            buffer.writeBoolean(entry.enabled());
            buffer.writeInt(entry.thirstEffectDuration());
        }
    }
    
    private static HydrationDataSyncPacket decode(ByteBuf buffer) {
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
        return new HydrationDataSyncPacket(entries);
    }
    
    public static void handle(HydrationDataSyncPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            HydrationClientCache.setEntries(packet.entries());
        });
    }
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
