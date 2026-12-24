package org.meekeyn.hoppevoid.block.entity;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;

public final class ModCapabilities {
   private ModCapabilities() {
   }

   public static void register(RegisterCapabilitiesEvent event) {
      event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.WOODEN_HOPPER_BE.get(), (hopper, side) -> VanillaContainerWrapper.of(hopper));
      event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.ENDER_HOPPER_BE.get(), (hopper, side) -> VanillaContainerWrapper.of(hopper));
      event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.LINKED_BARREL_BE.get(), (barrel, side) -> VanillaContainerWrapper.of(barrel));
   }
}
