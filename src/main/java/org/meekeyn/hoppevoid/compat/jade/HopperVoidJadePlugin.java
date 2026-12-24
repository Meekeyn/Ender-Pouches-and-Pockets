package org.meekeyn.hoppevoid.compat.jade;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.meekeyn.hoppevoid.Item.EnderPouchItem;
import org.meekeyn.hoppevoid.block.EnderHopperBlock;
import org.meekeyn.hoppevoid.block.LinkedBarrelBlock;
import org.meekeyn.hoppevoid.block.entity.EnderHopperBlockEntity;
import org.meekeyn.hoppevoid.block.entity.LinkedBarrelBlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

@WailaPlugin("ender_logistics_network")
public class HopperVoidJadePlugin implements IWailaPlugin {
   private static final HopperVoidJadePlugin.ChannelIdProvider CHANNEL_ID_PROVIDER = new HopperVoidJadePlugin.ChannelIdProvider();

   public void registerClient(IWailaClientRegistration registration) {
      registration.registerBlockComponent(CHANNEL_ID_PROVIDER, EnderHopperBlock.class);
      registration.registerBlockComponent(CHANNEL_ID_PROVIDER, LinkedBarrelBlock.class);
   }

   private static class ChannelIdProvider implements IBlockComponentProvider {
      private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("ender_logistics_network", "channel_id");

      public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
         String channelId = getChannelId(accessor.getBlockEntity());
         String shortId = EnderPouchItem.getShortChannelId(channelId);
         if (!shortId.isEmpty()) {
            tooltip.add(Component.translatable("jade.ender_logistics_network.channel_id", new Object[]{shortId}));
         }
      }

      public ResourceLocation getUid() {
         return UID;
      }

      private static String getChannelId(BlockEntity blockEntity) {
         if (blockEntity instanceof EnderHopperBlockEntity enderHopper) {
            return enderHopper.getChannelId();
         } else {
            return blockEntity instanceof LinkedBarrelBlockEntity linkedBarrel ? linkedBarrel.getChannelId() : "";
         }
      }
   }
}
