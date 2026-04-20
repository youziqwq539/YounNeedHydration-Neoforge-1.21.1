package com.pomelo.ynh.foundation.network;

import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.hydration.HydrationEntry;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UpdateHydrationEntryPacket(
    ResourceLocation itemId,
    int thirstRestoration,
    int quenchedRestoration,
    boolean isDirty,
    boolean enabled,
    int effectDuration,
    boolean remove
) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<UpdateHydrationEntryPacket> TYPE = 
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(YouNeedHydration.MODID, "update_hydration_entry"));
    
    public static final StreamCodec<ByteBuf, UpdateHydrationEntryPacket> STREAM_CODEC = StreamCodec.of(
        UpdateHydrationEntryPacket::encode,
        UpdateHydrationEntryPacket::decode
    );
    
    private static void encode(ByteBuf buffer, UpdateHydrationEntryPacket packet) {
        ResourceLocation.STREAM_CODEC.encode(buffer, packet.itemId);
        buffer.writeInt(packet.thirstRestoration);
        buffer.writeInt(packet.quenchedRestoration);
        buffer.writeBoolean(packet.isDirty);
        buffer.writeBoolean(packet.enabled);
        buffer.writeInt(packet.effectDuration);
        buffer.writeBoolean(packet.remove);
    }
    
    private static UpdateHydrationEntryPacket decode(ByteBuf buffer) {
        ResourceLocation itemId = ResourceLocation.STREAM_CODEC.decode(buffer);
        int thirst = buffer.readInt();
        int quenched = buffer.readInt();
        boolean isDirty = buffer.readBoolean();
        boolean enabled = buffer.readBoolean();
        int effectDuration = buffer.readInt();
        boolean remove = buffer.readBoolean();
        return new UpdateHydrationEntryPacket(itemId, thirst, quenched, isDirty, enabled, effectDuration, remove);
    }
    
    public static void handle(UpdateHydrationEntryPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                var dataManager = YouNeedHydration.getHydrationDataManager();
                if (dataManager == null) {
                    return;
                }
                
                if (packet.remove) {
                    dataManager.removeRuntimeOverride(packet.itemId);
                    YouNeedHydration.LOGGER.info("Removed hydration entry for item: {}", packet.itemId);
                } else {
                    HydrationEntry entry = new HydrationEntry(
                        packet.itemId,
                        packet.thirstRestoration,
                        packet.quenchedRestoration,
                        packet.isDirty,
                        packet.enabled,
                        packet.effectDuration
                    );
                    dataManager.setRuntimeOverride(packet.itemId, entry);
                    YouNeedHydration.LOGGER.info("Updated hydration entry for item: {} -> thirst: {}, quenched: {}, duration: {}s", 
                        packet.itemId, packet.thirstRestoration, packet.quenchedRestoration, packet.effectDuration);
                }
            }
        });
    }
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
