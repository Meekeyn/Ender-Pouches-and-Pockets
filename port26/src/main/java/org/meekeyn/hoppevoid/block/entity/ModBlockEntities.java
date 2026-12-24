package org.meekeyn.hoppevoid.block.entity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.meekeyn.hoppevoid.block.ModBlocks;

public class ModBlockEntities {
   public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(
      BuiltInRegistries.BLOCK_ENTITY_TYPE, "ender_logistics_network"
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BinderStationBlockEntity>> BINDER_STATION_BE = BLOCK_ENTITIES.register(
      "binder_station", () -> new BlockEntityType<>(BinderStationBlockEntity::new, ModBlocks.BINDER_STATION.get())
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnderHopperBlockEntity>> ENDER_HOPPER_BE = BLOCK_ENTITIES.register(
      "ender_hopper", () -> new BlockEntityType<>(EnderHopperBlockEntity::new, ModBlocks.ENDER_HOPPER.get())
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodenHopperBlockEntity>> WOODEN_HOPPER_BE = BLOCK_ENTITIES.register(
      "wooden_hopper", () -> new BlockEntityType<>(WoodenHopperBlockEntity::new, ModBlocks.WOODEN_HOPPER.get())
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LinkedBarrelBlockEntity>> LINKED_BARREL_BE = BLOCK_ENTITIES.register(
      "linked_barrel", () -> new BlockEntityType<>(LinkedBarrelBlockEntity::new, ModBlocks.LINKED_BARREL.get())
   );
}
