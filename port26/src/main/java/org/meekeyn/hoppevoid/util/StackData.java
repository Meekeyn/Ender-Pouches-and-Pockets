package org.meekeyn.hoppevoid.util;

import java.util.function.Consumer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class StackData {
   private StackData() {
   }

   public static CompoundTag get(ItemStack stack) {
      return ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag();
   }

   public static boolean contains(ItemStack stack, String key) {
      return ((CustomData)stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).contains(key);
   }

   public static void set(ItemStack stack, CompoundTag tag) {
      if (tag.isEmpty()) {
         stack.remove(DataComponents.CUSTOM_DATA);
      } else {
         stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
      }
   }

   public static void update(ItemStack stack, Consumer<CompoundTag> updater) {
      CompoundTag tag = get(stack);
      updater.accept(tag);
      set(stack, tag);
   }

   public static void remove(ItemStack stack, String key) {
      update(stack, tag -> tag.remove(key));
   }
}
