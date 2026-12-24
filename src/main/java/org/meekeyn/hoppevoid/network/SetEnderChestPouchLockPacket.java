package org.meekeyn.hoppevoid.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.meekeyn.hoppevoid.menu.EnderChestPouchMenu;

public record SetEnderChestPouchLockPacket(int containerId, boolean locked) implements CustomPacketPayload {
   public static final Type<SetEnderChestPouchLockPacket> TYPE = new Type(
      ResourceLocation.fromNamespaceAndPath("ender_logistics_network", "set_ender_chest_pouch_lock")
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, SetEnderChestPouchLockPacket> STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, SetEnderChestPouchLockPacket>() {
      public SetEnderChestPouchLockPacket decode(RegistryFriendlyByteBuf buf) {
         return new SetEnderChestPouchLockPacket(buf.readVarInt(), buf.readBoolean());
      }

      public void encode(RegistryFriendlyByteBuf buf, SetEnderChestPouchLockPacket packet) {
         buf.writeVarInt(packet.containerId);
         buf.writeBoolean(packet.locked);
      }
   };

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(SetEnderChestPouchLockPacket packet, IPayloadContext context) {
      context.enqueueWork(
         () -> {
            if (context.player() instanceof ServerPlayer player
               && player.containerMenu instanceof EnderChestPouchMenu menu
               && menu.containerId == packet.containerId) {
               menu.setPouchDepositLocked(packet.locked);
            }
         }
      );
   }
}
