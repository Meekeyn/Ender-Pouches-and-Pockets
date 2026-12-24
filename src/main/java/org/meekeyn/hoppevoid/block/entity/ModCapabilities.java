package org.meekeyn.hoppevoid.block.entity;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.VanillaHopperItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

public final class ModCapabilities {
   private ModCapabilities() {
   }

   public static void register(RegisterCapabilitiesEvent event) {
      event.registerBlockEntity(
         Capabilities.ItemHandler.BLOCK,
         ModBlockEntities.WOODEN_HOPPER_BE.get(),
         (hopper, side) -> new VanillaHopperItemHandler(hopper)
      );
      event.registerBlockEntity(
         Capabilities.ItemHandler.BLOCK,
         ModBlockEntities.ENDER_HOPPER_BE.get(),
         (hopper, side) -> new VanillaHopperItemHandler(hopper)
      );
      event.registerBlockEntity(
         Capabilities.ItemHandler.BLOCK,
         ModBlockEntities.LINKED_BARREL_BE.get(),
         (barrel, side) -> new InvWrapper(barrel)
      );
   }
}
