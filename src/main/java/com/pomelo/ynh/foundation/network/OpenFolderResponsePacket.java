package com.pomelo.ynh.foundation.network;

import com.pomelo.ynh.YouNeedHydration;
import io.netty.buffer.ByteBuf;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.io.File;

public record OpenFolderResponsePacket(String folderPath) implements CustomPacketPayload {
    
    public static final Type<OpenFolderResponsePacket> TYPE = new Type<>(
        ResourceLocation.fromNamespaceAndPath(YouNeedHydration.MODID, "open_folder_response")
    );
    
    public static final StreamCodec<ByteBuf, OpenFolderResponsePacket> STREAM_CODEC = StreamCodec.of(
        OpenFolderResponsePacket::encode,
        OpenFolderResponsePacket::decode
    );
    
    private static void encode(ByteBuf buffer, OpenFolderResponsePacket packet) {
        ByteBufCodecs.STRING_UTF8.encode(buffer, packet.folderPath != null ? packet.folderPath : "");
    }
    
    private static OpenFolderResponsePacket decode(ByteBuf buffer) {
        String path = ByteBufCodecs.STRING_UTF8.decode(buffer);
        if (path.isEmpty()) path = null;
        return new OpenFolderResponsePacket(path);
    }
    
    public static void handle(OpenFolderResponsePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (packet.folderPath == null) {
                YouNeedHydration.LOGGER.warn("Received null folder path");
                return;
            }
            
            Minecraft.getInstance().execute(() -> {
                File folder = new File(packet.folderPath);
                if (folder.exists() && folder.isDirectory()) {
                    Util.getPlatform().openFile(folder);
                } else {
                    YouNeedHydration.LOGGER.warn("Folder does not exist: {}", packet.folderPath);
                }
            });
        });
    }
    
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
