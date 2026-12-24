package org.meekeyn.hoppevoid.recipe;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipeSerializers {
   public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(
      BuiltInRegistries.RECIPE_SERIALIZER,
      "ender_logistics_network"
   );
   public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<AdvancedBundleDyeRecipe>> ADVANCED_BUNDLE_DYE =
      RECIPE_SERIALIZERS.register(
         "advanced_bundle_dye",
         () -> new SimpleCraftingRecipeSerializer<>(AdvancedBundleDyeRecipe::new)
      );

   public static void register(IEventBus eventBus) {
      RECIPE_SERIALIZERS.register(eventBus);
   }
}
