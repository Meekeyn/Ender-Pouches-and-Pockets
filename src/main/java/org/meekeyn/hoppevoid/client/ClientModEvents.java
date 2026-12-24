package org.meekeyn.hoppevoid.client;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.meekeyn.hoppevoid.Item.EnderPouchItem;
import org.meekeyn.hoppevoid.Item.AdvancedBundleItem;
import org.meekeyn.hoppevoid.Item.ModItems;
import org.meekeyn.hoppevoid.client.screen.BinderStationScreen;
import org.meekeyn.hoppevoid.client.screen.EnderHopperScreen;
import org.meekeyn.hoppevoid.client.screen.WoodenHopperScreen;
import org.meekeyn.hoppevoid.menu.ModMenuTypes;

@EventBusSubscriber(
   modid = "ender_logistics_network",
   bus = Bus.MOD,
   value = {Dist.CLIENT}
)
public final class ClientModEvents {
   private ClientModEvents() {
   }

   @SubscribeEvent
   public static void onClientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(
         () -> {
            ItemProperties.register(
               (Item)ModItems.ENDER_POUCH.get(),
               ResourceLocation.fromNamespaceAndPath("ender_logistics_network", "mode"),
               (stack, level, entity, seed) -> {
                  if (EnderPouchItem.isLinkedToHopper(stack)) {
                     return 2.0F;
                  }

                  return EnderPouchItem.hasChannel(stack) ? 1.0F : 0.0F;
               }
            );
            ItemProperties.register(
               (Item)ModItems.ADVANCED_BUNDLE.get(),
               ResourceLocation.fromNamespaceAndPath("ender_logistics_network", "color"),
               (stack, level, entity, seed) -> stack.has(DataComponents.DYED_COLOR) ? AdvancedBundleItem.getDisplayColorId(stack) : 0.0F
            );
         }
      );
   }

   @SubscribeEvent
   public static void registerScreens(RegisterMenuScreensEvent event) {
      event.register((MenuType)ModMenuTypes.BINDER_STATION_MENU.get(), BinderStationScreen::new);
      event.register((MenuType)ModMenuTypes.WOODEN_HOPPER_MENU.get(), WoodenHopperScreen::new);
      event.register((MenuType)ModMenuTypes.ENDER_HOPPER_MENU.get(), EnderHopperScreen::new);
   }

}
