package com.pomelo.ynh.foundation.network;

import com.pomelo.ynh.YouNeedHydration;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record DatapackListRequestPacket() implements CustomPacketPayload {
    public static final Type<DatapackListRequestPacket> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(YouNeedHydration.MODID, "datapack_list_request")
    );
    
    public static final StreamCodec<ByteBuf, DatapackListRequestPacket> STREAM_CODEC = StreamCodec.of(
        DatapackListRequestPacket::encode,
        DatapackListRequestPacket::decode
    );
    
    private static void encode(ByteBuf buffer, DatapackListRequestPacket packet) {
    }
    
    private static DatapackListRequestPacket decode(ByteBuf buffer) {
        return new DatapackListRequestPacket();
    }
    
    public static void handle(DatapackListRequestPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                DatapackScanner.scanAndSendList(serverPlayer);
            }
        });
    }
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
