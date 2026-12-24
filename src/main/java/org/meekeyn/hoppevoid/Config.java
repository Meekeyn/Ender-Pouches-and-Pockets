package org.meekeyn.hoppevoid;

import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent.Loading;
import net.neoforged.fml.event.config.ModConfigEvent.Reloading;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.EnumValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public class Config {
   public static final int DEFAULT_ADVANCED_BUNDLE_CAPACITY = 64;
   public static final int MAX_ADVANCED_BUNDLE_CAPACITY = 256;
   private static final Builder BUILDER = new Builder();
   public static final BooleanValue CURIOS_POUCH_KEEP_ON_DEATH = BUILDER.comment(
         "If true, an Ender Pouch in the Curios pouch slot is restored to the player after death."
      )
      .translation("config.ender_logistics_network.curios_pouch_keep_on_death")
      .define("curiosPouchKeepOnDeath", true);
   public static final IntValue ADVANCED_BUNDLE_CAPACITY = BUILDER.comment("How many normal items the Advanced Bundle can hold.")
      .translation("config.ender_logistics_network.advanced_bundle_capacity")
      .defineInRange("advancedBundleCapacity", 64, 1, MAX_ADVANCED_BUNDLE_CAPACITY);
   public static final EnumValue<Config.AdvancedBundleMode> ADVANCED_BUNDLE_MODE = BUILDER.comment(
         "Controls which non-stackable and container items the Advanced Bundle accepts."
      )
      .translation("config.ender_logistics_network.advanced_bundle_mode")
      .defineEnum("advancedBundleMode", Config.AdvancedBundleMode.DEFAULT);
   public static final BooleanValue ADVANCED_BUNDLE_ENABLED = BUILDER.comment("If false, the Advanced Bundle is hidden from the mod tab and cannot be used.")
      .translation("config.ender_logistics_network.advanced_bundle_enabled")
      .define("advancedBundleEnabled", true);
   public static final BooleanValue LINKED_BARREL_ENABLED = BUILDER.comment("If false, the Linked Barrel is hidden from the mod tab and cannot be placed.")
      .translation("config.ender_logistics_network.linked_barrel_enabled")
      .define("linkedBarrelEnabled", true);
   public static final BooleanValue WOODEN_HOPPER_ENABLED = BUILDER.comment("If false, the Wooden Hopper is hidden from the mod tab and cannot be placed.")
      .translation("config.ender_logistics_network.wooden_hopper_enabled")
      .define("woodenHopperEnabled", true);
   public static final BooleanValue ENDER_HOPPER_ENABLED = BUILDER.comment("If false, the Ender Hopper is hidden from the mod tab and cannot be placed.")
      .translation("config.ender_logistics_network.ender_hopper_enabled")
      .define("enderHopperEnabled", true);
   public static final BooleanValue ENDER_HOPPER_FUNCTION_ENABLED = BUILDER.comment(
         "If false, existing Ender Hoppers stop moving items and pouches cannot link to them."
      )
      .translation("config.ender_logistics_network.ender_hopper_function_enabled")
      .define("enderHopperFunctionEnabled", true);
   public static final BooleanValue BINDER_STATION_POUCH_CREATION_ENABLED = BUILDER.comment(
         "If false, the Binder Station cannot create or copy linked pouch variants."
      )
      .translation("config.ender_logistics_network.binder_station_pouch_creation_enabled")
      .define("binderStationPouchCreationEnabled", true);
   public static final BooleanValue ENDER_POUCH_CHEST_ENABLED = BUILDER.comment("If false, an unlinked Ender Pouch cannot open the player's Ender Chest.")
      .translation("config.ender_logistics_network.ender_pouch_chest_enabled")
      .define("enderPouchChestEnabled", true);
   public static final ModConfigSpec SPEC = BUILDER.build();
   public static ModConfig COMMON_CONFIG;
   public static boolean curiosPouchKeepOnDeath;
   public static int advancedBundleCapacity = 64;
   public static Config.AdvancedBundleMode advancedBundleMode = Config.AdvancedBundleMode.DEFAULT;
   public static boolean advancedBundleEnabled = true;
   public static boolean linkedBarrelEnabled = true;
   public static boolean woodenHopperEnabled = true;
   public static boolean enderHopperEnabled = true;
   public static boolean enderHopperFunctionEnabled = true;
   public static boolean binderStationPouchCreationEnabled = true;
   public static boolean enderPouchChestEnabled = true;

   private static void bake() {
      curiosPouchKeepOnDeath = (Boolean)CURIOS_POUCH_KEEP_ON_DEATH.get();
      advancedBundleCapacity = (Integer)ADVANCED_BUNDLE_CAPACITY.get();
      advancedBundleMode = (Config.AdvancedBundleMode)ADVANCED_BUNDLE_MODE.get();
      advancedBundleEnabled = (Boolean)ADVANCED_BUNDLE_ENABLED.get();
      linkedBarrelEnabled = (Boolean)LINKED_BARREL_ENABLED.get();
      woodenHopperEnabled = (Boolean)WOODEN_HOPPER_ENABLED.get();
      enderHopperEnabled = (Boolean)ENDER_HOPPER_ENABLED.get();
      enderHopperFunctionEnabled = (Boolean)ENDER_HOPPER_FUNCTION_ENABLED.get();
      if (!enderHopperEnabled) {
         enderHopperFunctionEnabled = false;
         linkedBarrelEnabled = false;
         ENDER_HOPPER_FUNCTION_ENABLED.set(false);
         LINKED_BARREL_ENABLED.set(false);
      } else if (!enderHopperFunctionEnabled) {
         linkedBarrelEnabled = false;
         LINKED_BARREL_ENABLED.set(false);
      }

      binderStationPouchCreationEnabled = (Boolean)BINDER_STATION_POUCH_CREATION_ENABLED.get();
      enderPouchChestEnabled = (Boolean)ENDER_POUCH_CHEST_ENABLED.get();
   }

   public static void setCuriosPouchKeepOnDeath(boolean value) {
      CURIOS_POUCH_KEEP_ON_DEATH.set(value);
      curiosPouchKeepOnDeath = value;
      save();
   }

   public static void setAdvancedBundleCapacity(int value) {
      int clampedValue = Math.max(1, Math.min(MAX_ADVANCED_BUNDLE_CAPACITY, value));
      ADVANCED_BUNDLE_CAPACITY.set(clampedValue);
      advancedBundleCapacity = clampedValue;
      save();
   }

   public static void setAdvancedBundleMode(Config.AdvancedBundleMode value) {
      ADVANCED_BUNDLE_MODE.set(value);
      advancedBundleMode = value;
      save();
   }

   public static void setAdvancedBundleEnabled(boolean value) {
      ADVANCED_BUNDLE_ENABLED.set(value);
      advancedBundleEnabled = value;
      save();
   }

   public static void setLinkedBarrelEnabled(boolean value) {
      if (value && (!enderHopperEnabled || !enderHopperFunctionEnabled)) {
         value = false;
      }

      LINKED_BARREL_ENABLED.set(value);
      linkedBarrelEnabled = value;
      save();
   }

   public static void setWoodenHopperEnabled(boolean value) {
      WOODEN_HOPPER_ENABLED.set(value);
      woodenHopperEnabled = value;
      save();
   }

   public static void setEnderHopperEnabled(boolean value) {
      ENDER_HOPPER_ENABLED.set(value);
      enderHopperEnabled = value;
      if (!value) {
         ENDER_HOPPER_FUNCTION_ENABLED.set(false);
         enderHopperFunctionEnabled = false;
         LINKED_BARREL_ENABLED.set(false);
         linkedBarrelEnabled = false;
      }

      save();
   }

   public static void setEnderHopperFunctionEnabled(boolean value) {
      if (value && !enderHopperEnabled) {
         value = false;
      }

      ENDER_HOPPER_FUNCTION_ENABLED.set(value);
      enderHopperFunctionEnabled = value;
      if (!value) {
         LINKED_BARREL_ENABLED.set(false);
         linkedBarrelEnabled = false;
      }

      save();
   }

   public static void setBinderStationPouchCreationEnabled(boolean value) {
      BINDER_STATION_POUCH_CREATION_ENABLED.set(value);
      binderStationPouchCreationEnabled = value;
      save();
   }

   public static void setEnderPouchChestEnabled(boolean value) {
      ENDER_POUCH_CHEST_ENABLED.set(value);
      enderPouchChestEnabled = value;
      save();
   }

   private static void save() {
      if (COMMON_CONFIG != null) {
         SPEC.save();
      }
   }

   public static void onLoad(Loading event) {
      if (event.getConfig().getSpec() == SPEC) {
         COMMON_CONFIG = event.getConfig();
         bake();
      }
   }

   public static void onReload(Reloading event) {
      if (event.getConfig().getSpec() == SPEC) {
         COMMON_CONFIG = event.getConfig();
         bake();
      }
   }

   static {
      BUILDER.push("curios");
      BUILDER.pop();
      BUILDER.push("items");
      BUILDER.pop();
   }

   public static enum AdvancedBundleMode {
      DEFAULT("default"),
      VANILLA_UNSTACKABLES("vanilla_unstackables");

      private final String translationSuffix;

      private AdvancedBundleMode(String translationSuffix) {
         this.translationSuffix = translationSuffix;
      }

      public String getTranslationKey() {
         return "config.ender_logistics_network.advanced_bundle_mode." + this.translationSuffix;
      }

      public Config.AdvancedBundleMode next() {
         return this == DEFAULT ? VANILLA_UNSTACKABLES : DEFAULT;
      }
   }
}
