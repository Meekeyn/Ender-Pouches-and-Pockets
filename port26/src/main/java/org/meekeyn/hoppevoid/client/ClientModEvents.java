package org.meekeyn.hoppevoid.client;

import net.minecraft.world.inventory.MenuType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.meekeyn.hoppevoid.client.screen.BinderStationScreen;
import org.meekeyn.hoppevoid.client.screen.EnderHopperScreen;
import org.meekeyn.hoppevoid.client.screen.WoodenHopperScreen;
import org.meekeyn.hoppevoid.menu.ModMenuTypes;

@EventBusSubscriber(
   modid = "ender_logistics_network",
   value = {Dist.CLIENT}
)
public final class ClientModEvents {
   private ClientModEvents() {
   }

   @SubscribeEvent
   public static void registerScreens(RegisterMenuScreensEvent event) {
      event.register((MenuType)ModMenuTypes.BINDER_STATION_MENU.get(), BinderStationScreen::new);
      event.register((MenuType)ModMenuTypes.WOODEN_HOPPER_MENU.get(), WoodenHopperScreen::new);
      event.register((MenuType)ModMenuTypes.ENDER_HOPPER_MENU.get(), EnderHopperScreen::new);
   }

}
