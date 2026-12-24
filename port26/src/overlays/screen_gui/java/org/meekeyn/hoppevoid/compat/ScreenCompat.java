package org.meekeyn.hoppevoid.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** 26.2 / 26.3: the screen lives on Minecraft#gui. */
public final class ScreenCompat {
   private ScreenCompat() {
   }

   public static void setScreen(Minecraft mc, Screen screen) {
      mc.gui.setScreen(screen);
   }

   public static Screen currentScreen(Minecraft mc) {
      return mc.gui.screen();
   }
}
