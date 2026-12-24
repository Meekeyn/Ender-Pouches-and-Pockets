package org.meekeyn.hoppevoid.compat;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class CuriosHelper {
   private CuriosHelper() {
   }

   public static boolean isCuriosLoaded() {
      return Compat.isCuriosLoaded();
   }

   public static boolean playerHasPouchEquipped(Player player) {
      return !getEquippedPouch(player).isEmpty();
   }

   public static ItemStack getEquippedPouch(Player player) {
      return Compat.getEquippedPouch(player).orElse(ItemStack.EMPTY);
   }

   public static int countEquippedPouches(Player player) {
      return Compat.countEquippedPouches(player);
   }

   public static void restorePouchesAfterDeath(ServerPlayer player, List<ItemStack> savedPouches) {
   }
}
