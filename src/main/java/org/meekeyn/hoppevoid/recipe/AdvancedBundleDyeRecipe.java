package org.meekeyn.hoppevoid.recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeItem;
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
   public AdvancedBundleDyeRecipe(CraftingBookCategory category) {
      super(category);
   }

   public boolean matches(CraftingInput input, Level level) {
      return findBundleAndDye(input) != null;
   }

   public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
      BundleDye bundleDye = findBundleAndDye(input);
      if (bundleDye == null) {
         return ItemStack.EMPTY;
      }

      ItemStack result = bundleDye.bundle().copy();
      result.setCount(1);
      result.set(
         DataComponents.DYED_COLOR,
         new DyedItemColor(bundleDye.dye().getDyeColor().getTextureDiffuseColor() & 0xFFFFFF, true)
      );
      return result;
   }

   public boolean canCraftInDimensions(int width, int height) {
      return width * height >= 2;
   }

   public RecipeSerializer<?> getSerializer() {
      return ModRecipeSerializers.ADVANCED_BUNDLE_DYE.get();
   }

   private static BundleDye findBundleAndDye(CraftingInput input) {
      ItemStack bundle = ItemStack.EMPTY;
      DyeItem dye = null;

      for (int index = 0; index < input.size(); index++) {
         ItemStack stack = input.getItem(index);
         if (!stack.isEmpty()) {
            Item item = stack.getItem();
            if (item == ModItems.ADVANCED_BUNDLE.get()) {
               if (!bundle.isEmpty()) {
                  return null;
               }

               bundle = stack;
            } else if (item instanceof DyeItem dyeItem) {
               if (dye != null) {
                  return null;
               }

               dye = dyeItem;
            } else {
               return null;
            }
         }
      }

      return !bundle.isEmpty() && dye != null ? new BundleDye(bundle, dye) : null;
   }

   private record BundleDye(ItemStack bundle, DyeItem dye) {
   }
}
