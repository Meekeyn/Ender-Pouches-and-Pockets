package org.meekeyn.hoppevoid.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.meekeyn.hoppevoid.Config;
import org.meekeyn.hoppevoid.Item.EnderPouchItem;
import org.meekeyn.hoppevoid.compat.CuriosHelper;
import org.meekeyn.hoppevoid.menu.EnderChestPouchMenu;
import org.meekeyn.hoppevoid.storage.ChannelContainer;
import org.meekeyn.hoppevoid.storage.ModStorage;

public record OpenPouchPacket() implements CustomPacketPayload {
   public static final OpenPouchPacket INSTANCE = new OpenPouchPacket();
   public static final Type<OpenPouchPacket> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("ender_logistics_network", "open_pouch"));
   public static final StreamCodec<RegistryFriendlyByteBuf, OpenPouchPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public static void handle(OpenPouchPacket packet, IPayloadContext context) {
      context.enqueueWork(
         () -> {
            if (context.player() instanceof ServerPlayer player) {
               ItemStack var6 = ItemStack.EMPTY;
               if (CuriosHelper.isCuriosLoaded()) {
                  var6 = CuriosHelper.getEquippedPouch(player);
               }

               if (var6.isEmpty()) {
                  ItemStack mainHand = player.getMainHandItem();
                  if (mainHand.getItem() instanceof EnderPouchItem) {
                     var6 = mainHand;
                  }
               }

               if (var6.isEmpty()) {
                  ItemStack offHand = player.getOffhandItem();
                  if (offHand.getItem() instanceof EnderPouchItem) {
                     var6 = offHand;
                  }
               }

               if (!var6.isEmpty() && var6.getItem() instanceof EnderPouchItem) {
                  String channelId = EnderPouchItem.getChannelId(var6);
                  if (channelId != null && !channelId.isEmpty()) {
                     if (!ModStorage.exists(player.serverLevel(), channelId)) {
                        EnderPouchItem.clearChannel(var6);
                        EnderPouchItem.setModeToEnder(var6);
                        player.sendSystemMessage(Component.translatable("message.ender_logistics_network.channel_lost_resetting_pouch"));
                        openEnderChestIfEnabled(player);
                     } else {
                        ChannelContainer container = ModStorage.getChannelStorage(player.serverLevel(), channelId);
                        if (container == null) {
                           EnderPouchItem.clearChannel(var6);
                           EnderPouchItem.setModeToEnder(var6);
                           player.sendSystemMessage(Component.translatable("message.ender_logistics_network.channel_lost_resetting_pouch"));
                           openEnderChestIfEnabled(player);
                        } else {
                           String shortId = EnderPouchItem.getShortChannelId(channelId);
                           ModNetwork.sendToPlayer(player, new ContainerChannelIdPacket(shortId, true, 20));
                           player.openMenu(
                              new SimpleMenuProvider(
                                 (id, playerInv, p) -> new ChestMenu(MenuType.GENERIC_9x1, id, playerInv, container, 1),
                                 Component.translatable("item.ender_logistics_network.ender_pouch")
                              )
                           );
                        }
                     }
                  } else {
                     openEnderChestIfEnabled(player);
                  }
               }
            }
         }
      );
   }

   private static void openEnderChestIfEnabled(ServerPlayer player) {
      if (Config.enderPouchChestEnabled) {
         ModNetwork.sendToPlayer(player, new ContainerChannelIdPacket("", true, 34, true, EnderChestPouchMenu.loadSavedLock(player)));
         player.openMenu(
            new SimpleMenuProvider(
               (id, playerInv, p) -> new EnderChestPouchMenu(id, playerInv, player.getEnderChestInventory(), EnderChestPouchMenu.loadSavedLock(player)),
               Component.translatable("container.enderchest")
            )
         );
      } else {
         player.sendSystemMessage(Component.translatable("message.ender_logistics_network.ender_pouch_chest_disabled"));
      }
   }
}
