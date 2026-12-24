package org.meekeyn.hoppevoid.block;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
   public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, "ender_logistics_network");
   public static final DeferredHolder<Block, Block> BINDER_STATION = BLOCKS.register(
      "binder_station", () -> new BinderStationBlock(Properties.of().strength(2.0F).requiresCorrectToolForDrops().noOcclusion())
   );
   public static final DeferredHolder<Block, Block> ENDER_HOPPER = BLOCKS.register(
      "ender_hopper", () -> new EnderHopperBlock(Properties.of().strength(3.0F).requiresCorrectToolForDrops().noOcclusion())
   );
   public static final DeferredHolder<Block, Block> WOODEN_HOPPER = BLOCKS.register(
      "wooden_hopper", () -> new WoodenHopperBlock(Properties.of().strength(2.0F).noOcclusion())
   );
   public static final DeferredHolder<Block, Block> LINKED_BARREL = BLOCKS.register(
      "linked_barrel", () -> new LinkedBarrelBlock(Properties.of().strength(2.5F).requiresCorrectToolForDrops())
   );

   public static final DeferredHolder<Block, Block> CRACKED_END_STONE_BRICKS = BLOCKS.register("cracked_end_stone_bricks", () -> new Block(Properties.ofFullCopy(Blocks.END_STONE_BRICKS)));
   public static final DeferredHolder<Block, Block> CRACKED_END_STONE_BRICK_SLAB = BLOCKS.register("cracked_end_stone_brick_slab", () -> new SlabBlock(Properties.ofFullCopy(Blocks.END_STONE_BRICK_SLAB)));
   public static final DeferredHolder<Block, Block> CRACKED_END_STONE_BRICK_WALL = BLOCKS.register("cracked_end_stone_brick_wall", () -> new WallBlock(Properties.ofFullCopy(Blocks.END_STONE_BRICK_WALL)));
   public static final DeferredHolder<Block, Block> CRACKED_END_STONE_BRICK_STAIRS = BLOCKS.register("cracked_end_stone_brick_stairs", () -> new StairBlock(CRACKED_END_STONE_BRICKS.get().defaultBlockState(), Properties.ofFullCopy(Blocks.END_STONE_BRICK_STAIRS)));
   public static final DeferredHolder<Block, Block> MOSSY_END_STONE = BLOCKS.register("mossy_end_stone", () -> new Block(Properties.ofFullCopy(Blocks.END_STONE)));
   public static final DeferredHolder<Block, Block> MOSSY_END_STONE_SLAB = BLOCKS.register("mossy_end_stone_slab", () -> new SlabBlock(Properties.ofFullCopy(Blocks.END_STONE_BRICK_SLAB)));
   public static final DeferredHolder<Block, Block> MOSSY_END_STONE_WALL = BLOCKS.register("mossy_end_stone_wall", () -> new WallBlock(Properties.ofFullCopy(Blocks.END_STONE_BRICK_WALL)));
   public static final DeferredHolder<Block, Block> MOSSY_END_STONE_STAIRS = BLOCKS.register("mossy_end_stone_stairs", () -> new StairBlock(MOSSY_END_STONE.get().defaultBlockState(), Properties.ofFullCopy(Blocks.END_STONE_BRICK_STAIRS)));
   public static final DeferredHolder<Block, Block> MOSSY_END_STONE_BRICKS = BLOCKS.register("mossy_end_stone_bricks", () -> new Block(Properties.ofFullCopy(Blocks.END_STONE_BRICKS)));
   public static final DeferredHolder<Block, Block> MOSSY_END_STONE_BRICK_SLAB = BLOCKS.register("mossy_end_stone_brick_slab", () -> new SlabBlock(Properties.ofFullCopy(Blocks.END_STONE_BRICK_SLAB)));
   public static final DeferredHolder<Block, Block> MOSSY_END_STONE_BRICK_WALL = BLOCKS.register("mossy_end_stone_brick_wall", () -> new WallBlock(Properties.ofFullCopy(Blocks.END_STONE_BRICK_WALL)));
   public static final DeferredHolder<Block, Block> MOSSY_END_STONE_BRICK_STAIRS = BLOCKS.register("mossy_end_stone_brick_stairs", () -> new StairBlock(MOSSY_END_STONE_BRICKS.get().defaultBlockState(), Properties.ofFullCopy(Blocks.END_STONE_BRICK_STAIRS)));

   public static void register(IEventBus eventBus) {
      BLOCKS.register(eventBus);
   }
}
