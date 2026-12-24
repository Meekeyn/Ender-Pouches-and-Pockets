package org.meekeyn.hoppevoid.compat.jei;

import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IExtraIngredientRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.ItemLike;
import org.meekeyn.hoppevoid.Config;
import org.meekeyn.hoppevoid.Item.ModItems;

@OnlyIn(Dist.CLIENT)
@JeiPlugin
public class HopperVoidJeiPlugin implements IModPlugin {
   private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath("ender_logistics_network", "jei_plugin");

   public ResourceLocation getPluginUid() {
      return UID;
   }

   @SuppressWarnings({"deprecation", "removal"})
   public void registerItemSubtypes(ISubtypeRegistration registration) {
      registration.registerSubtypeInterpreter(
         ModItems.ADVANCED_BUNDLE.get(),
         new ISubtypeInterpreter<>() {
            public Object getSubtypeData(ItemStack stack, UidContext context) {
               DyedItemColor dyedColor = stack.get(DataComponents.DYED_COLOR);
               return dyedColor == null ? null : dyedColor.rgb() & 0xFFFFFF;
            }

            public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
               Object subtypeData = getSubtypeData(stack, context);
               return subtypeData == null ? "" : "dyed_color:" + subtypeData;
            }
         }
      );
   }

   public void registerExtraIngredients(IExtraIngredientRegistration registration) {
      List<ItemStack> extraStacks = new ArrayList<>(List.of(
         new ItemStack((ItemLike)ModItems.ENDER_POUCH.get()),
         new ItemStack((ItemLike)ModItems.BINDER_STATION_ITEM.get()),
         new ItemStack((ItemLike)ModItems.ENDER_HOPPER.get()),
         new ItemStack((ItemLike)ModItems.ADVANCED_BUNDLE.get()),
         new ItemStack((ItemLike)ModItems.WOODEN_HOPPER.get()),
         new ItemStack((ItemLike)ModItems.LINKED_BARREL.get())
      ));

      for (DyeColor color : DyeColor.values()) {
         extraStacks.add(createColoredAdvancedBundle(color));
      }

      registration.addExtraItemStacks(extraStacks);
   }

   public void registerRecipes(IRecipeRegistration registration) {
      registration.addIngredientInfo(
         new ItemStack((ItemLike)ModItems.ENDER_POUCH.get()),
         VanillaTypes.ITEM_STACK,
         new Component[]{Component.translatable("jei.ender_logistics_network.ender_pouch.info")}
      );
      registration.addIngredientInfo(
         new ItemStack((ItemLike)ModItems.BINDER_STATION_ITEM.get()),
         VanillaTypes.ITEM_STACK,
         new Component[]{Component.translatable("jei.ender_logistics_network.binder_station.info")}
      );
      if (Config.advancedBundleEnabled) {
         registration.addIngredientInfo(
            new ItemStack((ItemLike)ModItems.ADVANCED_BUNDLE.get()),
            VanillaTypes.ITEM_STACK,
            new Component[]{Component.translatable("jei.ender_logistics_network.advanced_bundle.info")}
         );
      }

      if (Config.woodenHopperEnabled) {
         registration.addIngredientInfo(
            new ItemStack((ItemLike)ModItems.WOODEN_HOPPER.get()),
            VanillaTypes.ITEM_STACK,
            new Component[]{Component.translatable("jei.ender_logistics_network.wooden_hopper.info")}
         );
      }

      registration.addIngredientInfo(
         new ItemStack((ItemLike)ModItems.LINKED_BARREL.get()),
         VanillaTypes.ITEM_STACK,
         new Component[]{Component.translatable("jei.ender_logistics_network.linked_barrel_enabled.info")}
      );

      if (Config.advancedBundleEnabled) {
         registration.addRecipes(RecipeTypes.CRAFTING, createAdvancedBundleRecolorRecipes());
      }
   }

   private static ItemStack createColoredAdvancedBundle(DyeColor color) {
      ItemStack bundle = new ItemStack((ItemLike)ModItems.ADVANCED_BUNDLE.get());
      bundle.set(DataComponents.DYED_COLOR, new DyedItemColor(color.getTextureDiffuseColor() & 0xFFFFFF, true));
      return bundle;
   }

   private static List<RecipeHolder<CraftingRecipe>> createAdvancedBundleRecolorRecipes() {
      List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>();
      for (DyeColor targetColor : DyeColor.values()) {
         NonNullList<Ingredient> ingredients = NonNullList.create();
         ingredients.add(Ingredient.of(createRecolorSourceStacks(targetColor).stream()));
         ingredients.add(Ingredient.of(DyeItem.byColor(targetColor)));

         ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
            "ender_logistics_network",
            "jei/advanced_bundle_recolor_" + targetColor.getName()
         );
         recipes.add(
            new RecipeHolder<>(
               id,
               new ShapelessRecipe(
                  "advanced_bundle_recolor",
                  CraftingBookCategory.MISC,
                  createColoredAdvancedBundle(targetColor),
                  ingredients
               )
            )
         );
      }

      return recipes;
   }

   private static List<ItemStack> createRecolorSourceStacks(DyeColor targetColor) {
      List<ItemStack> stacks = new ArrayList<>();
      stacks.add(new ItemStack((ItemLike)ModItems.ADVANCED_BUNDLE.get()));
      for (DyeColor sourceColor : DyeColor.values()) {
         if (sourceColor != targetColor) {
            stacks.add(createColoredAdvancedBundle(sourceColor));
         }
      }

      return stacks;
   }
}
