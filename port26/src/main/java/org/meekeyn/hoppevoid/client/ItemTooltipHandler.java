package org.meekeyn.hoppevoid.client;

import net.minecraft.ChatFormatting;
import org.meekeyn.hoppevoid.compat.InputCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.meekeyn.hoppevoid.Config;
import org.meekeyn.hoppevoid.Item.ModItems;

@EventBusSubscriber(
   modid = "ender_logistics_network",
   value = {Dist.CLIENT}
)
public class ItemTooltipHandler {
   @SubscribeEvent
   public static void onTooltip(ItemTooltipEvent event) {
      ItemStack stack = event.getItemStack();
      appendExpandableTooltip(event, stack);

      boolean disabled = stack.is((Item)ModItems.ENDER_HOPPER.get()) && !Config.enderHopperEnabled
         || stack.is((Item)ModItems.WOODEN_HOPPER.get()) && !Config.woodenHopperEnabled
         || stack.is((Item)ModItems.LINKED_BARREL.get()) && !Config.linkedBarrelEnabled;
      if (disabled) {
         event.getToolTip().add(Component.translatable("tooltip.ender_logistics_network.disabled").withStyle(ChatFormatting.RED));
      }
   }

   private static void appendExpandableTooltip(ItemTooltipEvent event, ItemStack stack) {
      String key = getTooltipKey(stack);
      if (key == null) {
         return;
      }

      if (!InputCompat.isShiftDown()) {
         event.getToolTip().add(Component.translatable("tooltip.ender_logistics_network.hold_shift").withStyle(ChatFormatting.DARK_GRAY));
         return;
      }

      event.getToolTip().add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
   }

   private static String getTooltipKey(ItemStack stack) {
      if (stack.is((Item)ModItems.ENDER_POUCH.get())) {
         return "tooltip.ender_logistics_network.ender_pouch.expanded";
      }
      if (stack.is((Item)ModItems.ENDER_HOPPER.get())) {
         return "tooltip.ender_logistics_network.ender_hopper.expanded";
      }
      if (stack.is((Item)ModItems.BINDER_STATION_ITEM.get())) {
         return "tooltip.ender_logistics_network.binder_station.expanded";
      }
      if (stack.is((Item)ModItems.ADVANCED_BUNDLE.get())) {
         return "tooltip.ender_logistics_network.advanced_bundle.expanded";
      }
      if (stack.is((Item)ModItems.WOODEN_HOPPER.get())) {
         return "tooltip.ender_logistics_network.wooden_hopper.expanded";
      }
      if (stack.is((Item)ModItems.LINKED_BARREL.get())) {
         return "tooltip.ender_logistics_network.linked_barrel.expanded";
      }
      return null;
   }
}
