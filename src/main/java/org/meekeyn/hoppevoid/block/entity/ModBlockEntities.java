package org.meekeyn.hoppevoid.block.entity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.meekeyn.hoppevoid.block.ModBlocks;

public class ModBlockEntities {
   public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(
      BuiltInRegistries.BLOCK_ENTITY_TYPE, "ender_logistics_network"
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BinderStationBlockEntity>> BINDER_STATION_BE = BLOCK_ENTITIES.register(
      "binder_station", () -> Builder.of(BinderStationBlockEntity::new, new Block[]{(Block)ModBlocks.BINDER_STATION.get()}).build(null)
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnderHopperBlockEntity>> ENDER_HOPPER_BE = BLOCK_ENTITIES.register(
      "ender_hopper", () -> Builder.of(EnderHopperBlockEntity::new, new Block[]{(Block)ModBlocks.ENDER_HOPPER.get()}).build(null)
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodenHopperBlockEntity>> WOODEN_HOPPER_BE = BLOCK_ENTITIES.register(
      "wooden_hopper", () -> Builder.of(WoodenHopperBlockEntity::new, new Block[]{(Block)ModBlocks.WOODEN_HOPPER.get()}).build(null)
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LinkedBarrelBlockEntity>> LINKED_BARREL_BE = BLOCK_ENTITIES.register(
      "linked_barrel", () -> Builder.of(LinkedBarrelBlockEntity::new, new Block[]{(Block)ModBlocks.LINKED_BARREL.get()}).build(null)
   );
}
