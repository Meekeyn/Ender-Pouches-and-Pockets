package org.meekeyn.hoppevoid.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** 26.1: the screen lives directly on Minecraft. */
public final class ScreenCompat {
   private ScreenCompat() {
   }

   public static void setScreen(Minecraft mc, Screen screen) {
      mc.setScreen(screen);
   }

   public static Screen currentScreen(Minecraft mc) {
      return mc.screen;
   }
}
