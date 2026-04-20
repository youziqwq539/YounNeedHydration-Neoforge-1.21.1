package com.pomelo.ynh.foundation.network;

import com.pomelo.ynh.YouNeedHydration;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = YouNeedHydration.MODID)
public class NetworkHandler {
    
    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(YouNeedHydration.MODID);
        
        registrar.playToClient(
            ThirstSyncPacket.TYPE,
            ThirstSyncPacket.STREAM_CODEC,
            ThirstSyncPacket::handle
        );
        
        registrar.playToClient(
            HydrationConfigSyncPacket.TYPE,
            HydrationConfigSyncPacket.STREAM_CODEC,
            HydrationConfigSyncPacket::handle
        );
        
        registrar.playToClient(
            HydrationDataSyncPacket.TYPE,
            HydrationDataSyncPacket.STREAM_CODEC,
            HydrationDataSyncPacket::handle
        );
        
        registrar.playToServer(
            OpenHydrationConfigPacket.TYPE,
            OpenHydrationConfigPacket.STREAM_CODEC,
            OpenHydrationConfigPacket::handle
        );
        
        registrar.playToServer(
            UpdateHydrationEntryPacket.TYPE,
            UpdateHydrationEntryPacket.STREAM_CODEC,
            UpdateHydrationEntryPacket::handle
        );
        
        registrar.playToClient(
            ConfigProfileListPacket.TYPE,
            ConfigProfileListPacket.STREAM_CODEC,
            ConfigProfileListPacket::handle
        );
        
        registrar.playToServer(
            ConfigProfileActionPacket.TYPE,
            ConfigProfileActionPacket.STREAM_CODEC,
            ConfigProfileActionPacket::handle
        );
        
        registrar.playToClient(
            OpenFolderResponsePacket.TYPE,
            OpenFolderResponsePacket.STREAM_CODEC,
            OpenFolderResponsePacket::handle
        );
        
        registrar.playToServer(
            DatapackListRequestPacket.TYPE,
            DatapackListRequestPacket.STREAM_CODEC,
            DatapackListRequestPacket::handle
        );
        
        registrar.playToClient(
            DatapackListResponsePacket.TYPE,
            DatapackListResponsePacket.STREAM_CODEC,
            DatapackListResponsePacket::handle
        );
        
        registrar.playToServer(
            DatapackImportRequestPacket.TYPE,
            DatapackImportRequestPacket.STREAM_CODEC,
            DatapackImportRequestPacket::handle
        );
        
        registrar.playToClient(
            DatapackImportResponsePacket.TYPE,
            DatapackImportResponsePacket.STREAM_CODEC,
            DatapackImportResponsePacket::handle
        );
    }
}
