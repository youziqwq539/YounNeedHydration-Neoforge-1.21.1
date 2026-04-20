package com.pomelo.ynh.foundation.network;

import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.gui.DatapackImportScreen;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record DatapackListResponsePacket(List<DatapackInfo> datapacks) implements CustomPacketPayload {
    public static final Type<DatapackListResponsePacket> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(YouNeedHydration.MODID, "datapack_list_response")
    );
    
    public static final StreamCodec<ByteBuf, DatapackListResponsePacket> STREAM_CODEC = StreamCodec.of(
        DatapackListResponsePacket::encode,
        DatapackListResponsePacket::decode
    );
    
    public record DatapackInfo(String name, String path, int entryCount, boolean isGlobal) {}
    
    private static void encode(ByteBuf buffer, DatapackListResponsePacket packet) {
        buffer.writeInt(packet.datapacks.size());
        for (DatapackInfo info : packet.datapacks) {
            ByteBufCodecs.STRING_UTF8.encode(buffer, info.name());
            ByteBufCodecs.STRING_UTF8.encode(buffer, info.path());
            buffer.writeInt(info.entryCount());
            buffer.writeBoolean(info.isGlobal());
        }
    }
    
    private static DatapackListResponsePacket decode(ByteBuf buffer) {
        int count = buffer.readInt();
        List<DatapackInfo> datapacks = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String name = ByteBufCodecs.STRING_UTF8.decode(buffer);
            String path = ByteBufCodecs.STRING_UTF8.decode(buffer);
            int entryCount = buffer.readInt();
            boolean isGlobal = buffer.readBoolean();
            datapacks.add(new DatapackInfo(name, path, entryCount, isGlobal));
        }
        return new DatapackListResponsePacket(datapacks);
    }
    
    public static void handle(DatapackListResponsePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            DatapackClientCache.setDatapacks(packet.datapacks);
            Minecraft.getInstance().execute(() -> {
                if (Minecraft.getInstance().screen instanceof DatapackImportScreen screen) {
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
