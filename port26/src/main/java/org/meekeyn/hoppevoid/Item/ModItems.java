package org.meekeyn.hoppevoid.Item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.meekeyn.hoppevoid.Config;
import org.meekeyn.hoppevoid.block.ModBlocks;

public class ModItems {
   public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("ender_logistics_network");
   public static final DeferredItem<Item> ENDER_POUCH = ITEMS.registerItem("ender_pouch", p -> new EnderPouchItem(p.stacksTo(1)));
   public static final DeferredItem<Item> ENDER_HOPPER = ITEMS.registerItem(
      "ender_hopper", p -> new ConfigurableBlockItem(ModBlocks.ENDER_HOPPER.get(), p.useBlockDescriptionPrefix(), () -> Config.enderHopperEnabled)
   );
   public static final DeferredItem<Item> WOODEN_HOPPER = ITEMS.registerItem(
      "wooden_hopper", p -> new ConfigurableBlockItem(ModBlocks.WOODEN_HOPPER.get(), p.useBlockDescriptionPrefix(), () -> Config.woodenHopperEnabled)
   );
   public static final DeferredItem<Item> LINKED_BARREL = ITEMS.registerItem(
      "linked_barrel", p -> new ConfigurableBlockItem(ModBlocks.LINKED_BARREL.get(), p.useBlockDescriptionPrefix(), () -> Config.linkedBarrelEnabled)
   );
   public static final DeferredItem<Item> BINDER_STATION_ITEM = ITEMS.registerItem(
      "binder_station", p -> new BinderStationBlockItem(ModBlocks.BINDER_STATION.get(), p.useBlockDescriptionPrefix())
   );
   public static final DeferredItem<Item> ADVANCED_BUNDLE = ITEMS.registerItem("advanced_bundle", p -> new AdvancedBundleItem(p.stacksTo(1)));

   public static final DeferredItem<Item> CRACKED_END_STONE_BRICKS = ITEMS.registerItem("cracked_end_stone_bricks", p -> new BlockItem(ModBlocks.CRACKED_END_STONE_BRICKS.get(), p.useBlockDescriptionPrefix()));
   public static final DeferredItem<Item> CRACKED_END_STONE_BRICK_SLAB = ITEMS.registerItem("cracked_end_stone_brick_slab", p -> new BlockItem(ModBlocks.CRACKED_END_STONE_BRICK_SLAB.get(), p.useBlockDescriptionPrefix()));
   public static final DeferredItem<Item> CRACKED_END_STONE_BRICK_WALL = ITEMS.registerItem("cracked_end_stone_brick_wall", p -> new BlockItem(ModBlocks.CRACKED_END_STONE_BRICK_WALL.get(), p.useBlockDescriptionPrefix()));
   public static final DeferredItem<Item> CRACKED_END_STONE_BRICK_STAIRS = ITEMS.registerItem("cracked_end_stone_brick_stairs", p -> new BlockItem(ModBlocks.CRACKED_END_STONE_BRICK_STAIRS.get(), p.useBlockDescriptionPrefix()));
   public static final DeferredItem<Item> MOSSY_END_STONE = ITEMS.registerItem("mossy_end_stone", p -> new BlockItem(ModBlocks.MOSSY_END_STONE.get(), p.useBlockDescriptionPrefix()));
   public static final DeferredItem<Item> MOSSY_END_STONE_SLAB = ITEMS.registerItem("mossy_end_stone_slab", p -> new BlockItem(ModBlocks.MOSSY_END_STONE_SLAB.get(), p.useBlockDescriptionPrefix()));
   public static final DeferredItem<Item> MOSSY_END_STONE_WALL = ITEMS.registerItem("mossy_end_stone_wall", p -> new BlockItem(ModBlocks.MOSSY_END_STONE_WALL.get(), p.useBlockDescriptionPrefix()));
   public static final DeferredItem<Item> MOSSY_END_STONE_STAIRS = ITEMS.registerItem("mossy_end_stone_stairs", p -> new BlockItem(ModBlocks.MOSSY_END_STONE_STAIRS.get(), p.useBlockDescriptionPrefix()));
   public static final DeferredItem<Item> MOSSY_END_STONE_BRICKS = ITEMS.registerItem("mossy_end_stone_bricks", p -> new BlockItem(ModBlocks.MOSSY_END_STONE_BRICKS.get(), p.useBlockDescriptionPrefix()));
   public static final DeferredItem<Item> MOSSY_END_STONE_BRICK_SLAB = ITEMS.registerItem("mossy_end_stone_brick_slab", p -> new BlockItem(ModBlocks.MOSSY_END_STONE_BRICK_SLAB.get(), p.useBlockDescriptionPrefix()));
   public static final DeferredItem<Item> MOSSY_END_STONE_BRICK_WALL = ITEMS.registerItem("mossy_end_stone_brick_wall", p -> new BlockItem(ModBlocks.MOSSY_END_STONE_BRICK_WALL.get(), p.useBlockDescriptionPrefix()));
   public static final DeferredItem<Item> MOSSY_END_STONE_BRICK_STAIRS = ITEMS.registerItem("mossy_end_stone_brick_stairs", p -> new BlockItem(ModBlocks.MOSSY_END_STONE_BRICK_STAIRS.get(), p.useBlockDescriptionPrefix()));

   public static void register(IEventBus eventBusBus) {
      ITEMS.register(eventBusBus);
   }
}
