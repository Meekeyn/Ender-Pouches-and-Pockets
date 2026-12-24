package org.meekeyn.hoppevoid.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetwork {
   private static final String PROTOCOL_VERSION = "1";

   private ModNetwork() {
   }

   public static void register(RegisterPayloadHandlersEvent event) {
      PayloadRegistrar registrar = event.registrar("1");
      registrar.playToServer(OpenPouchPacket.TYPE, OpenPouchPacket.STREAM_CODEC, OpenPouchPacket::handle);
      registrar.playToServer(BundleScrollPacket.TYPE, BundleScrollPacket.STREAM_CODEC, BundleScrollPacket::handle);
      registrar.playToServer(SetEnderChestPouchLockPacket.TYPE, SetEnderChestPouchLockPacket.STREAM_CODEC, SetEnderChestPouchLockPacket::handle);
      registrar.playToClient(ContainerChannelIdPacket.TYPE, ContainerChannelIdPacket.STREAM_CODEC, ContainerChannelIdPacket::handle);
   }

   public static void sendOpenPouchToServer() {
      net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(OpenPouchPacket.INSTANCE);
   }

   public static void sendToServer(BundleScrollPacket message) {
      net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(message);
   }

   public static void sendToServer(SetEnderChestPouchLockPacket message) {
      net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(message);
   }

   public static void sendToPlayer(ServerPlayer player, ContainerChannelIdPacket message) {
      PacketDistributor.sendToPlayer(player, message);
   }
}
