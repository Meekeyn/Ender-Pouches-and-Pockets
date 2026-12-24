package org.meekeyn.hoppevoid.Tab;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.meekeyn.hoppevoid.Item.ModItems;

public final class CreateItem {
   public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "ender_logistics_network");
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = TABS.register(
      "main",
      () -> CreativeModeTab.builder()
            .icon(() -> new ItemStack((ItemLike)ModItems.ENDER_POUCH.get()))
            .title(Component.translatable("itemGroup.ender_logistics_network.main"))
            .displayItems((parameters, output) -> {
               output.accept((ItemLike)ModItems.ENDER_POUCH.get());
               output.accept((ItemLike)ModItems.BINDER_STATION_ITEM.get());
               output.accept((ItemLike)ModItems.ENDER_HOPPER.get());
               output.accept((ItemLike)ModItems.ADVANCED_BUNDLE.get());
               for (net.minecraft.world.item.DyeColor color : net.minecraft.world.item.DyeColor.values()) {
                  ItemStack bundle = new ItemStack((ItemLike)ModItems.ADVANCED_BUNDLE.get());
                  bundle.set(DataComponents.DYED_COLOR, new DyedItemColor(color.getTextureDiffuseColor() & 0xFFFFFF, true));
                  output.accept(bundle);
               }

               output.accept((ItemLike)ModItems.WOODEN_HOPPER.get());
               output.accept((ItemLike)ModItems.CRACKED_END_STONE_BRICKS.get());
               output.accept((ItemLike)ModItems.CRACKED_END_STONE_BRICK_SLAB.get());
               output.accept((ItemLike)ModItems.CRACKED_END_STONE_BRICK_WALL.get());
               output.accept((ItemLike)ModItems.CRACKED_END_STONE_BRICK_STAIRS.get());
               output.accept((ItemLike)ModItems.MOSSY_END_STONE.get());
               output.accept((ItemLike)ModItems.MOSSY_END_STONE_SLAB.get());
               output.accept((ItemLike)ModItems.MOSSY_END_STONE_WALL.get());
               output.accept((ItemLike)ModItems.MOSSY_END_STONE_STAIRS.get());
               output.accept((ItemLike)ModItems.MOSSY_END_STONE_BRICKS.get());
               output.accept((ItemLike)ModItems.MOSSY_END_STONE_BRICK_SLAB.get());
               output.accept((ItemLike)ModItems.MOSSY_END_STONE_BRICK_WALL.get());
               output.accept((ItemLike)ModItems.MOSSY_END_STONE_BRICK_STAIRS.get());
            })
            .build()
   );

   public static void register(IEventBus eventBus) {
      TABS.register(eventBus);
   }
}
