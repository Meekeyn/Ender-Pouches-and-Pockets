package org.meekeyn.hoppevoid.menu;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenuTypes {
   public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(BuiltInRegistries.MENU, "ender_logistics_network");
   public static final DeferredHolder<MenuType<?>, MenuType<BinderStationMenu>> BINDER_STATION_MENU = MENUS.register(
      "binder_station", () -> IMenuTypeExtension.create(BinderStationMenu::new)
   );
   public static final DeferredHolder<MenuType<?>, MenuType<EnderHopperMenu>> ENDER_HOPPER_MENU = MENUS.register(
      "ender_hopper", () -> IMenuTypeExtension.create(EnderHopperMenu::new)
   );
   public static final DeferredHolder<MenuType<?>, MenuType<WoodenHopperMenu>> WOODEN_HOPPER_MENU = MENUS.register(
      "wooden_hopper", () -> IMenuTypeExtension.create(WoodenHopperMenu::new)
   );

   public static void register(IEventBus eventBus) {
      MENUS.register(eventBus);
   }
}
