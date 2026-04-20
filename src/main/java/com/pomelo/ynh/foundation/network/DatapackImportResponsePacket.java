package com.pomelo.ynh.foundation.network;

import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.gui.ConfigSelectionScreen;
import com.pomelo.ynh.foundation.gui.DatapackImportScreen;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record DatapackImportResponsePacket(boolean success, String message) implements CustomPacketPayload {
    public static final Type<DatapackImportResponsePacket> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(YouNeedHydration.MODID, "datapack_import_response")
    );
    
    public static final StreamCodec<ByteBuf, DatapackImportResponsePacket> STREAM_CODEC = StreamCodec.of(
        DatapackImportResponsePacket::encode,
        DatapackImportResponsePacket::decode
    );
    
    private static void encode(ByteBuf buffer, DatapackImportResponsePacket packet) {
        buffer.writeBoolean(packet.success);
        ByteBufCodecs.STRING_UTF8.encode(buffer, packet.message != null ? packet.message : "");
    }
    
    private static DatapackImportResponsePacket decode(ByteBuf buffer) {
        boolean success = buffer.readBoolean();
        String message = ByteBufCodecs.STRING_UTF8.decode(buffer);
        if (message.isEmpty()) message = null;
        return new DatapackImportResponsePacket(success, message);
    }
    
    public static void handle(DatapackImportResponsePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft.getInstance().execute(() -> {
                if (packet.success) {
                    Minecraft.getInstance().setScreen(new ConfigSelectionScreen());
                } else if (Minecraft.getInstance().screen instanceof DatapackImportScreen screen) {
                    screen.setMessage(packet.message != null ? packet.message : "§c导入失败", 0xFF5555);
                }
            });
        });
    }
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
