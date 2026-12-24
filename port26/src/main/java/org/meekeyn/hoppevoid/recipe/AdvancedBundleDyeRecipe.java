package org.meekeyn.hoppevoid.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.meekeyn.hoppevoid.Item.ModItems;

public class AdvancedBundleDyeRecipe extends CustomRecipe {
   public static final MapCodec<AdvancedBundleDyeRecipe> MAP_CODEC = MapCodec.unit(AdvancedBundleDyeRecipe::new);
   public static final StreamCodec<RegistryFriendlyByteBuf, AdvancedBundleDyeRecipe> STREAM_CODEC = StreamCodec.unit(new AdvancedBundleDyeRecipe());
   public static final RecipeSerializer<AdvancedBundleDyeRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

   public AdvancedBundleDyeRecipe() {
   }

   public boolean matches(CraftingInput input, Level level) {
      return findBundleAndDye(input) != null;
   }

   @Override
   public ItemStack assemble(CraftingInput input) {
      BundleDye bundleDye = findBundleAndDye(input);
      if (bundleDye == null) {
         return ItemStack.EMPTY;
      }

      ItemStack result = bundleDye.bundle().copy();
      result.setCount(1);
      result.set(
         DataComponents.DYED_COLOR,
         new DyedItemColor(bundleDye.dye().getTextureDiffuseColor() & 0xFFFFFF)
      );
      return result;
   }

   @Override
   public RecipeSerializer<AdvancedBundleDyeRecipe> getSerializer() {
      return SERIALIZER;
   }

   private static BundleDye findBundleAndDye(CraftingInput input) {
      ItemStack bundle = ItemStack.EMPTY;
      DyeColor dye = null;

      for (int index = 0; index < input.size(); index++) {
         ItemStack stack = input.getItem(index);
         if (!stack.isEmpty()) {
            Item item = stack.getItem();
            if (item == ModItems.ADVANCED_BUNDLE.get()) {
               if (!bundle.isEmpty()) {
                  return null;
               }

               bundle = stack;
            } else if (DyeColor.getColor(stack) != null) {
               if (dye != null) {
                  return null;
               }

               dye = DyeColor.getColor(stack);
            } else {
               return null;
            }
         }
      }

      return !bundle.isEmpty() && dye != null ? new BundleDye(bundle, dye) : null;
   }

   private record BundleDye(ItemStack bundle, DyeColor dye) {
   }
}
