package org.meekeyn.hoppevoid.compat;

import net.neoforged.fml.config.ModConfig;

public final class ConfigCompat {
   private ConfigCompat() {
   }

   public static ModConfig.Type commonType() {
      return ModConfig.Type.COMMON;
   }
}
