package org.meekeyn.hoppevoid.compat;

import com.mojang.blaze3d.platform.InputConstants;

/** 26.3: InputConstants no longer needs the window. */
public final class InputCompat {
   private InputCompat() {
   }

   public static boolean isShiftDown() {
      return InputConstants.isKeyDown(340) || InputConstants.isKeyDown(344);
   }
}
