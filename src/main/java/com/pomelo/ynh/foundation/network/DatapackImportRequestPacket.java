package com.pomelo.ynh.foundation.network;

import com.pomelo.ynh.YouNeedHydration;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record DatapackImportRequestPacket(String datapackPath, String profileName) implements CustomPacketPayload {
    public static final Type<DatapackImportRequestPacket> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(YouNeedHydration.MODID, "datapack_import_request")
    );
    
    public static final StreamCodec<ByteBuf, DatapackImportRequestPacket> STREAM_CODEC = StreamCodec.of(
        DatapackImportRequestPacket::encode,
        DatapackImportRequestPacket::decode
    );
    
    private static void encode(ByteBuf buffer, DatapackImportRequestPacket packet) {
        ByteBufCodecs.STRING_UTF8.encode(buffer, packet.datapackPath);
        ByteBufCodecs.STRING_UTF8.encode(buffer, packet.profileName);
    }
    
    private static DatapackImportRequestPacket decode(ByteBuf buffer) {
        String datapackPath = ByteBufCodecs.STRING_UTF8.decode(buffer);
        String profileName = ByteBufCodecs.STRING_UTF8.decode(buffer);
        return new DatapackImportRequestPacket(datapackPath, profileName);
    }
    
    public static void handle(DatapackImportRequestPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                DatapackScanner.importDatapack(serverPlayer, packet.datapackPath, packet.profileName);
            }
        });
    }
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
