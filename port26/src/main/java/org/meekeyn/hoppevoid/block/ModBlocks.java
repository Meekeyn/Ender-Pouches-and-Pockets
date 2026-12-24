package org.meekeyn.hoppevoid.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
   public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks("ender_logistics_network");
   public static final DeferredBlock<Block> BINDER_STATION = BLOCKS.registerBlock("binder_station", p -> new BinderStationBlock(p), () -> Properties.of().strength(2.0F).requiresCorrectToolForDrops().noOcclusion());
   public static final DeferredBlock<Block> ENDER_HOPPER = BLOCKS.registerBlock("ender_hopper", p -> new EnderHopperBlock(p), () -> Properties.of().strength(3.0F).requiresCorrectToolForDrops().noOcclusion());
   public static final DeferredBlock<Block> WOODEN_HOPPER = BLOCKS.registerBlock("wooden_hopper", p -> new WoodenHopperBlock(p), () -> Properties.of().strength(2.0F).noOcclusion());
   public static final DeferredBlock<Block> LINKED_BARREL = BLOCKS.registerBlock("linked_barrel", p -> new LinkedBarrelBlock(p), () -> Properties.of().strength(2.5F).requiresCorrectToolForDrops());

   public static final DeferredBlock<Block> CRACKED_END_STONE_BRICKS = BLOCKS.registerBlock("cracked_end_stone_bricks", p -> new Block(p), () -> Properties.ofFullCopy(Blocks.END_STONE_BRICKS));
   public static final DeferredBlock<Block> CRACKED_END_STONE_BRICK_SLAB = BLOCKS.registerBlock("cracked_end_stone_brick_slab", p -> new SlabBlock(p), () -> Properties.ofFullCopy(Blocks.END_STONE_BRICK_SLAB));
   public static final DeferredBlock<Block> CRACKED_END_STONE_BRICK_WALL = BLOCKS.registerBlock("cracked_end_stone_brick_wall", p -> new WallBlock(p), () -> Properties.ofFullCopy(Blocks.END_STONE_BRICK_WALL));
   public static final DeferredBlock<Block> CRACKED_END_STONE_BRICK_STAIRS = BLOCKS.registerBlock("cracked_end_stone_brick_stairs", p -> new StairBlock(CRACKED_END_STONE_BRICKS.get().defaultBlockState(), p), () -> Properties.ofFullCopy(Blocks.END_STONE_BRICK_STAIRS));
   public static final DeferredBlock<Block> MOSSY_END_STONE = BLOCKS.registerBlock("mossy_end_stone", p -> new Block(p), () -> Properties.ofFullCopy(Blocks.END_STONE));
   public static final DeferredBlock<Block> MOSSY_END_STONE_SLAB = BLOCKS.registerBlock("mossy_end_stone_slab", p -> new SlabBlock(p), () -> Properties.ofFullCopy(Blocks.END_STONE_BRICK_SLAB));
   public static final DeferredBlock<Block> MOSSY_END_STONE_WALL = BLOCKS.registerBlock("mossy_end_stone_wall", p -> new WallBlock(p), () -> Properties.ofFullCopy(Blocks.END_STONE_BRICK_WALL));
   public static final DeferredBlock<Block> MOSSY_END_STONE_STAIRS = BLOCKS.registerBlock("mossy_end_stone_stairs", p -> new StairBlock(MOSSY_END_STONE.get().defaultBlockState(), p), () -> Properties.ofFullCopy(Blocks.END_STONE_BRICK_STAIRS));
   public static final DeferredBlock<Block> MOSSY_END_STONE_BRICKS = BLOCKS.registerBlock("mossy_end_stone_bricks", p -> new Block(p), () -> Properties.ofFullCopy(Blocks.END_STONE_BRICKS));
   public static final DeferredBlock<Block> MOSSY_END_STONE_BRICK_SLAB = BLOCKS.registerBlock("mossy_end_stone_brick_slab", p -> new SlabBlock(p), () -> Properties.ofFullCopy(Blocks.END_STONE_BRICK_SLAB));
   public static final DeferredBlock<Block> MOSSY_END_STONE_BRICK_WALL = BLOCKS.registerBlock("mossy_end_stone_brick_wall", p -> new WallBlock(p), () -> Properties.ofFullCopy(Blocks.END_STONE_BRICK_WALL));
   public static final DeferredBlock<Block> MOSSY_END_STONE_BRICK_STAIRS = BLOCKS.registerBlock("mossy_end_stone_brick_stairs", p -> new StairBlock(MOSSY_END_STONE_BRICKS.get().defaultBlockState(), p), () -> Properties.ofFullCopy(Blocks.END_STONE_BRICK_STAIRS));

   public static void register(IEventBus eventBus) {
      BLOCKS.register(eventBus);
   }
}
