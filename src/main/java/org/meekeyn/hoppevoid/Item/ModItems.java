package org.meekeyn.hoppevoid.Item;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.meekeyn.hoppevoid.Config;
import org.meekeyn.hoppevoid.block.ModBlocks;

public class ModItems {
   public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, "ender_logistics_network");
   public static final DeferredHolder<Item, Item> ENDER_POUCH = ITEMS.register("ender_pouch", () -> new EnderPouchItem(new Properties().stacksTo(1)));
   public static final DeferredHolder<Item, Item> ENDER_HOPPER = ITEMS.register(
      "ender_hopper", () -> new ConfigurableBlockItem((Block)ModBlocks.ENDER_HOPPER.get(), new Properties(), () -> Config.enderHopperEnabled)
   );
   public static final DeferredHolder<Item, Item> WOODEN_HOPPER = ITEMS.register(
      "wooden_hopper", () -> new ConfigurableBlockItem((Block)ModBlocks.WOODEN_HOPPER.get(), new Properties(), () -> Config.woodenHopperEnabled)
   );
   public static final DeferredHolder<Item, Item> LINKED_BARREL = ITEMS.register(
      "linked_barrel", () -> new ConfigurableBlockItem((Block)ModBlocks.LINKED_BARREL.get(), new Properties(), () -> Config.linkedBarrelEnabled)
   );
   public static final DeferredHolder<Item, Item> BINDER_STATION_ITEM = ITEMS.register(
      "binder_station", () -> new BinderStationBlockItem((Block)ModBlocks.BINDER_STATION.get(), new Properties())
   );
   public static final DeferredHolder<Item, Item> ADVANCED_BUNDLE = ITEMS.register(
      "advanced_bundle", () -> new AdvancedBundleItem(new Properties().stacksTo(1))
   );

   public static final DeferredHolder<Item, Item> CRACKED_END_STONE_BRICKS = ITEMS.register("cracked_end_stone_bricks", () -> new BlockItem((Block)ModBlocks.CRACKED_END_STONE_BRICKS.get(), new Properties()));
   public static final DeferredHolder<Item, Item> CRACKED_END_STONE_BRICK_SLAB = ITEMS.register("cracked_end_stone_brick_slab", () -> new BlockItem((Block)ModBlocks.CRACKED_END_STONE_BRICK_SLAB.get(), new Properties()));
   public static final DeferredHolder<Item, Item> CRACKED_END_STONE_BRICK_WALL = ITEMS.register("cracked_end_stone_brick_wall", () -> new BlockItem((Block)ModBlocks.CRACKED_END_STONE_BRICK_WALL.get(), new Properties()));
   public static final DeferredHolder<Item, Item> CRACKED_END_STONE_BRICK_STAIRS = ITEMS.register("cracked_end_stone_brick_stairs", () -> new BlockItem((Block)ModBlocks.CRACKED_END_STONE_BRICK_STAIRS.get(), new Properties()));
   public static final DeferredHolder<Item, Item> MOSSY_END_STONE = ITEMS.register("mossy_end_stone", () -> new BlockItem((Block)ModBlocks.MOSSY_END_STONE.get(), new Properties()));
   public static final DeferredHolder<Item, Item> MOSSY_END_STONE_SLAB = ITEMS.register("mossy_end_stone_slab", () -> new BlockItem((Block)ModBlocks.MOSSY_END_STONE_SLAB.get(), new Properties()));
   public static final DeferredHolder<Item, Item> MOSSY_END_STONE_WALL = ITEMS.register("mossy_end_stone_wall", () -> new BlockItem((Block)ModBlocks.MOSSY_END_STONE_WALL.get(), new Properties()));
   public static final DeferredHolder<Item, Item> MOSSY_END_STONE_STAIRS = ITEMS.register("mossy_end_stone_stairs", () -> new BlockItem((Block)ModBlocks.MOSSY_END_STONE_STAIRS.get(), new Properties()));
   public static final DeferredHolder<Item, Item> MOSSY_END_STONE_BRICKS = ITEMS.register("mossy_end_stone_bricks", () -> new BlockItem((Block)ModBlocks.MOSSY_END_STONE_BRICKS.get(), new Properties()));
   public static final DeferredHolder<Item, Item> MOSSY_END_STONE_BRICK_SLAB = ITEMS.register("mossy_end_stone_brick_slab", () -> new BlockItem((Block)ModBlocks.MOSSY_END_STONE_BRICK_SLAB.get(), new Properties()));
   public static final DeferredHolder<Item, Item> MOSSY_END_STONE_BRICK_WALL = ITEMS.register("mossy_end_stone_brick_wall", () -> new BlockItem((Block)ModBlocks.MOSSY_END_STONE_BRICK_WALL.get(), new Properties()));
   public static final DeferredHolder<Item, Item> MOSSY_END_STONE_BRICK_STAIRS = ITEMS.register("mossy_end_stone_brick_stairs", () -> new BlockItem((Block)ModBlocks.MOSSY_END_STONE_BRICK_STAIRS.get(), new Properties()));

   public static void register(IEventBus eventBusBus) {
      ITEMS.register(eventBusBus);
   }
}
