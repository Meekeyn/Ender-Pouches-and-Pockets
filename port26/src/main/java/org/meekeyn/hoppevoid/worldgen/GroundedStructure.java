package org.meekeyn.hoppevoid.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

/**
 * Wraps another structure (normally a jigsaw) and only lets it generate where there is solid, fairly flat,
 * dry ground under its whole footprint. This keeps End outposts from spawning over the void and keeps surface
 * buildings out of water and off cliffs.
 */
public class GroundedStructure extends Structure {
   public static final MapCodec<GroundedStructure> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            settingsCodec(instance),
            Structure.DIRECT_CODEC.fieldOf("inner").forGetter(s -> s.inner),
            Codec.INT.optionalFieldOf("footprint", 24).forGetter(s -> s.footprint),
            Codec.INT.optionalFieldOf("min_ground_y", -64).forGetter(s -> s.minGroundY),
            Codec.INT.optionalFieldOf("max_height_variation", 6).forGetter(s -> s.maxHeightVariation)
         )
         .apply(instance, GroundedStructure::new)
   );

   private final Structure inner;
   private final int footprint;
   private final int minGroundY;
   private final int maxHeightVariation;

   public GroundedStructure(Structure.StructureSettings settings, Structure inner, int footprint, int minGroundY, int maxHeightVariation) {
      super(settings);
      this.inner = inner;
      this.footprint = footprint;
      this.minGroundY = minGroundY;
      this.maxHeightVariation = maxHeightVariation;
   }

   @Override
   protected Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
      ChunkPos chunkPos = context.chunkPos();
      int min = Integer.MAX_VALUE;
      int max = Integer.MIN_VALUE;
      for (int dx = 0; dx <= 2; dx++) {
         for (int dz = 0; dz <= 2; dz++) {
            int x = chunkPos.getMinBlockX() + dx * this.footprint / 2;
            int z = chunkPos.getMinBlockZ() + dz * this.footprint / 2;
            int surface = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            int floor = context.chunkGenerator().getBaseHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
            if (surface != floor || floor < this.minGroundY) {
               return Optional.empty();
            }

            min = Math.min(min, floor);
            max = Math.max(max, floor);
         }
      }

      if (max - min > this.maxHeightVariation) {
         return Optional.empty();
      }

      return this.inner.findValidGenerationPoint(context);
   }

   @Override
   public StructureType<?> type() {
      return ModStructures.GROUNDED.get();
   }
}
