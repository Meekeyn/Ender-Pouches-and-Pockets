package org.meekeyn.hoppevoid.worldgen;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModStructures {
   public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, "ender_logistics_network");
   public static final DeferredHolder<StructureType<?>, StructureType<GroundedStructure>> GROUNDED = STRUCTURE_TYPES.register("grounded", () -> () -> GroundedStructure.CODEC);

   public static void register(IEventBus eventBus) {
      STRUCTURE_TYPES.register(eventBus);
   }
}
