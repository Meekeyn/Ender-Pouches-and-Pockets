package org.meekeyn.hoppevoid.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.meekeyn.hoppevoid.Item.AdvancedBundleItem;

public record BundleScrollPacket(int slotIndex, int direction) implements CustomPacketPayload {
   public static final Type<BundleScrollPacket> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("ender_logistics_network", "bundle_scroll"));
   public static final StreamCodec<RegistryFriendlyByteBuf, BundleScrollPacket> STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, BundleScrollPacket>() {
      public BundleScrollPacket decode(RegistryFriendlyByteBuf buf) {
         return new BundleScrollPacket(buf.readVarInt(), buf.readVarInt());
      }

      public void encode(RegistryFriendlyByteBuf buf, BundleScrollPacket packet) {
         buf.writeVarInt(packet.slotIndex);
         buf.writeVarInt(packet.direction);
      }
   };

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(BundleScrollPacket packet, IPayloadContext context) {
      context.enqueueWork(() -> {
         if (context.player() instanceof ServerPlayer player) {
            if (packet.slotIndex >= 0 && packet.slotIndex < player.containerMenu.slots.size()) {
               ItemStack stack = player.containerMenu.getSlot(packet.slotIndex).getItem();
               if (stack.getItem() instanceof AdvancedBundleItem && !AdvancedBundleItem.getBundleContents(stack).isEmpty()) {
                  AdvancedBundleItem.rotateBundleContents(stack, packet.direction);
               }
            }
         }
      });
   }
}
