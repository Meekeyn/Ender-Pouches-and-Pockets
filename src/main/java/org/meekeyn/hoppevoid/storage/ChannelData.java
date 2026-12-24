package org.meekeyn.hoppevoid.storage;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;

public class ChannelData extends SavedData {
   private static final String DATA_NAME = "ender_logistics_network_channels";
   private final Map<String, ChannelContainer> channelStorage = new HashMap<>();

   public static ChannelData get(ServerLevel level) {
      return level.getDataStorage().computeIfAbsent(new Factory<ChannelData>(ChannelData::new, ChannelData::load, null), "ender_logistics_network_channels");
   }

   public static ChannelData load(CompoundTag tag, Provider registries) {
      ChannelData data = new ChannelData();
      ListTag list = tag.getList("Channels", 10);

      for (int i = 0; i < list.size(); i++) {
         CompoundTag channelTag = list.getCompound(i);
         String id = channelTag.getString("Id");
         ChannelContainer container = new ChannelContainer(9, id);
         container.fromTag(channelTag.getList("Items", 10), registries);
         data.channelStorage.put(id, container);
      }

      return data;
   }

   public CompoundTag save(CompoundTag tag, Provider registries) {
      ListTag list = new ListTag();

      for (Entry<String, ChannelContainer> entry : this.channelStorage.entrySet()) {
         CompoundTag channelTag = new CompoundTag();
         channelTag.putString("Id", entry.getKey());
         channelTag.put("Items", entry.getValue().createTag(registries));
         list.add(channelTag);
      }

      tag.put("Channels", list);
      return tag;
   }

   public ChannelContainer getContainer(String id) {
      return this.channelStorage.get(id);
   }

   public ChannelContainer getOrCreateContainer(String id) {
      return this.channelStorage.computeIfAbsent(id, k -> {
         this.setDirty();
         return new ChannelContainer(9, k);
      });
   }

   public void removeContainer(String id) {
      if (this.channelStorage.remove(id) != null) {
         this.setDirty();
      }
   }

   public boolean exists(String id) {
      return this.channelStorage.containsKey(id);
   }
}
