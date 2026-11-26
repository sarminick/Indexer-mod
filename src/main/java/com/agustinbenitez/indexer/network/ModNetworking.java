package com.agustinbenitez.indexer.network;

import com.agustinbenitez.indexer.IndexerMod;
import com.agustinbenitez.indexer.util.ClientHooks;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public class ModNetworking {
    
    public static void register() {
        // Register C2S Packets
        PayloadTypeRegistry.serverboundPlay().register(ToggleControllerPacket.ID, ToggleControllerPacket.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(TransferAllItemsPacket.ID, TransferAllItemsPacket.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RefreshNetworkPacket.ID, RefreshNetworkPacket.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(CustomTagFilterPacket.ID, CustomTagFilterPacket.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(AttributeFilterPacket.ID, AttributeFilterPacket.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(NameFilterPacket.ID, NameFilterPacket.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RequestManagerItemsPacket.ID, RequestManagerItemsPacket.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(ExtractItemFromManagerPacket.ID, ExtractItemFromManagerPacket.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(CancelExtractionFromManagerPacket.ID, CancelExtractionFromManagerPacket.CODEC);
        
        // Register S2C Packets
        PayloadTypeRegistry.clientboundPlay().register(ContainerListUpdatePacket.ID, ContainerListUpdatePacket.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ManagerItemsUpdatePacket.ID, ManagerItemsUpdatePacket.CODEC);

        // Register Server Receivers
        ServerPlayNetworking.registerGlobalReceiver(ToggleControllerPacket.ID, ToggleControllerPacket::handle);
        ServerPlayNetworking.registerGlobalReceiver(TransferAllItemsPacket.ID, TransferAllItemsPacket::handle);
        ServerPlayNetworking.registerGlobalReceiver(RefreshNetworkPacket.ID, RefreshNetworkPacket::handle);
        ServerPlayNetworking.registerGlobalReceiver(CustomTagFilterPacket.ID, CustomTagFilterPacket::handle);
        ServerPlayNetworking.registerGlobalReceiver(AttributeFilterPacket.ID, AttributeFilterPacket::handle);
        ServerPlayNetworking.registerGlobalReceiver(NameFilterPacket.ID, NameFilterPacket::handle);
        ServerPlayNetworking.registerGlobalReceiver(RequestManagerItemsPacket.ID, RequestManagerItemsPacket::handle);
        ServerPlayNetworking.registerGlobalReceiver(ExtractItemFromManagerPacket.ID, ExtractItemFromManagerPacket::handle);
        ServerPlayNetworking.registerGlobalReceiver(CancelExtractionFromManagerPacket.ID, CancelExtractionFromManagerPacket::handle);
    }
    
    public static void sendToPlayer(net.minecraft.network.protocol.common.custom.CustomPacketPayload payload, ServerPlayer player) {
        ServerPlayNetworking.send(player, payload);
    }

    public static void sendToServer(net.minecraft.network.protocol.common.custom.CustomPacketPayload payload) {
        ClientHooks.sendToServer.accept(payload);
    }
}
