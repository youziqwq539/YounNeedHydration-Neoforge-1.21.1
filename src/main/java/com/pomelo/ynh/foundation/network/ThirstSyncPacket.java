package com.pomelo.ynh.foundation.network;

import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.capability.ModCapabilities;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ThirstSyncPacket implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ThirstSyncPacket> TYPE = 
        new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(YouNeedHydration.MODID, "thirst_sync"));
    
    public static final StreamCodec<FriendlyByteBuf, ThirstSyncPacket> STREAM_CODEC = 
        StreamCodec.of(
            (buffer, packet) -> packet.encode(buffer),  // encoder
            ThirstSyncPacket::new                        // decoder
        );
    
    private final int thirst;
    private final int quenched;
    private final float exhaustion;
    
    public ThirstSyncPacket(int thirst, int quenched, float exhaustion) {
        this.thirst = thirst;
        this.quenched = quenched;
        this.exhaustion = exhaustion;
    }
    
    public ThirstSyncPacket(FriendlyByteBuf buffer) {
        this.thirst = buffer.readInt();
        this.quenched = buffer.readInt();
        this.exhaustion = buffer.readFloat();
    }
    
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeInt(thirst);
        buffer.writeInt(quenched);
        buffer.writeFloat(exhaustion);
    }
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
    
    public static void handle(ThirstSyncPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            // 在客户端处理接收到的数据
            var player = net.minecraft.client.Minecraft.getInstance().player;
            if (player != null) {
                var thirst = ModCapabilities.getThirst(player);
                if (thirst != null) {
                    thirst.setThirst(packet.thirst);
                    thirst.setQuenched(packet.quenched);
                    thirst.setExhaustion(packet.exhaustion);
                }
            }
        });
    }
    
    public static void sendToClient(ServerPlayer player) {
        var thirst = ModCapabilities.getThirst(player);
        if (thirst != null) {
            ThirstSyncPacket packet = new ThirstSyncPacket(
                thirst.getThirst(),
                thirst.getQuenched(),
                thirst.getExhaustion()
            );
            PacketDistributor.sendToPlayer(player, packet);
        }
    }
}