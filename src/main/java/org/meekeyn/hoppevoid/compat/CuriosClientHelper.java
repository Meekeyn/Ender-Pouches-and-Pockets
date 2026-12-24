package org.meekeyn.hoppevoid.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class CuriosClientHelper {
   public static ItemStack getEquippedPouch(Player player) {
      return Compat.getEquippedPouch(player).orElse(ItemStack.EMPTY);
   }

   private CuriosClientHelper() {
   }
}
