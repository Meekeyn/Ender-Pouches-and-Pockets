package org.meekeyn.hoppevoid.compat;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/** 26.1 / 26.2: read the key state straight from GLFW. */
public final class InputCompat {
   private InputCompat() {
   }

   public static boolean isShiftDown() {
      long window = Minecraft.getInstance().getWindow().handle();
      return GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
         || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
   }
}
