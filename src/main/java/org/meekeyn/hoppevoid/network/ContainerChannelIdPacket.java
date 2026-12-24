package org.meekeyn.hoppevoid.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.meekeyn.hoppevoid.client.ContainerChannelIdClient;

public record ContainerChannelIdPacket(
   String shortId, boolean showBackButton, int rightPadding, boolean showPouchDepositLockButton, boolean pouchDepositLocked
) implements CustomPacketPayload {
   public static final Type<ContainerChannelIdPacket> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("ender_logistics_network", "container_channel_id"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ContainerChannelIdPacket> STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, ContainerChannelIdPacket>() {
      public ContainerChannelIdPacket decode(RegistryFriendlyByteBuf buf) {
         return new ContainerChannelIdPacket(buf.readUtf(36), buf.readBoolean(), buf.readVarInt(), buf.readBoolean(), buf.readBoolean());
      }

      public void encode(RegistryFriendlyByteBuf buf, ContainerChannelIdPacket packet) {
         buf.writeUtf(packet.shortId, 6);
         buf.writeBoolean(packet.showBackButton);
         buf.writeVarInt(packet.rightPadding);
         buf.writeBoolean(packet.showPouchDepositLockButton);
         buf.writeBoolean(packet.pouchDepositLocked);
      }
   };

   public ContainerChannelIdPacket {
      shortId = normalizeShortId(shortId);
   }

   public ContainerChannelIdPacket(String shortId, boolean showBackButton) {
      this(shortId, showBackButton, showBackButton ? 20 : 5, false, false);
   }

   public ContainerChannelIdPacket(String shortId, boolean showBackButton, int rightPadding) {
      this(shortId, showBackButton, rightPadding, false, false);
   }

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   private static String normalizeShortId(String shortId) {
      if (shortId == null || shortId.isEmpty()) {
         return "";
      }

      String normalized = shortId.replace("-", "");
      return normalized.length() > 6 ? normalized.substring(0, 6) : normalized;
   }

   public static void handle(ContainerChannelIdPacket packet, IPayloadContext context) {
      context.enqueueWork(
         () -> ContainerChannelIdClient.setPendingShortId(
            packet.shortId, packet.showBackButton, packet.rightPadding, packet.showPouchDepositLockButton, packet.pouchDepositLocked
         )
      );
   }
}
