package org.meekeyn.hoppevoid.storage;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.GlobalPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.meekeyn.hoppevoid.block.entity.EnderHopperBlockEntity;

@EventBusSubscriber(modid = "ender_logistics_network")
public final class ModStorage {
   private static final Map<String, Set<GlobalPos>> HOPPER_LOCATIONS = new HashMap<>();
   private static final Map<String, Integer> FORCED_CHUNKS = new HashMap<>();

   @SubscribeEvent
   public static void onServerStopped(ServerStoppedEvent event) {
      HOPPER_LOCATIONS.clear();
      FORCED_CHUNKS.clear();
   }

   /** Reference-counted chunk forcing so several hoppers in one chunk do not release each other's chunk. */
   public static void setChunkForced(ServerLevel level, int chunkX, int chunkZ, boolean force) {
      String key = level.dimension() + "@" + chunkX + "," + chunkZ;
      int count = FORCED_CHUNKS.getOrDefault(key, 0);
      if (force) {
         if (count == 0) {
            level.setChunkForced(chunkX, chunkZ, true);
         }
         FORCED_CHUNKS.put(key, count + 1);
      } else if (count <= 1) {
         FORCED_CHUNKS.remove(key);
         if (count == 1) {
            level.setChunkForced(chunkX, chunkZ, false);
         }
      } else {
         FORCED_CHUNKS.put(key, count - 1);
      }
   }

   private ModStorage() {
   }

   private static ServerLevel getStorageLevel(ServerLevel level) {
      MinecraftServer server = level.getServer();
      ServerLevel overworld = server.overworld();
      return overworld != null ? overworld : level;
   }

   @Nullable
   public static ChannelContainer getChannelStorage(ServerLevel level, String channelId) {
      ChannelData data = ChannelData.get(getStorageLevel(level));
      return data.getContainer(channelId);
   }

   public static ChannelContainer getOrCreateChannelStorage(ServerLevel level, String channelId) {
      ChannelData data = ChannelData.get(getStorageLevel(level));
      return data.getOrCreateContainer(channelId);
   }

   @Nullable
   public static ChannelContainer getStorageIfExists(ServerLevel level, String channelId) {
      ChannelData data = ChannelData.get(getStorageLevel(level));
      return data.getContainer(channelId);
   }

   public static void removeStorage(ServerLevel level, String channelId) {
      ChannelData data = ChannelData.get(getStorageLevel(level));
      data.removeContainer(channelId);
      HOPPER_LOCATIONS.remove(channelId);
   }

   public static boolean exists(ServerLevel level, String channelId) {
      ChannelData data = ChannelData.get(getStorageLevel(level));
      return data.exists(channelId);
   }

   public static void registerHopper(String channelId, GlobalPos pos) {
      HOPPER_LOCATIONS.computeIfAbsent(channelId, k -> new HashSet<>()).add(pos);
   }

   public static void unregisterHopper(String channelId, GlobalPos pos) {
      Set<GlobalPos> positions = HOPPER_LOCATIONS.get(channelId);
      if (positions != null) {
         positions.remove(pos);
         if (positions.isEmpty()) {
            HOPPER_LOCATIONS.remove(channelId);
         }
      }
   }

   public static void onChannelChanged(ServerLevel level, String channelId, ChannelContainer container, boolean updateChunkLoading) {
      ServerLevel storageLevel = getStorageLevel(level);
      ChannelData data = ChannelData.get(storageLevel);
      data.setDirty();
      if (updateChunkLoading) {
         Set<GlobalPos> positions = HOPPER_LOCATIONS.get(channelId);
         if (positions != null) {
            boolean shouldForce = !container.isEmpty();
            MinecraftServer server = storageLevel.getServer();

            for (GlobalPos globalPos : positions) {
               ServerLevel hopperLevel = server.getLevel(globalPos.dimension());
               if (hopperLevel != null && hopperLevel.getBlockEntity(globalPos.pos()) instanceof EnderHopperBlockEntity hopper) {
                  hopper.updateChunkLoading(shouldForce);
               }
            }
         }
      }
   }
}
