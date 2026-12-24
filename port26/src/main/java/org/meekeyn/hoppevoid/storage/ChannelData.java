package org.meekeyn.hoppevoid.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public class ChannelData extends SavedData {
   private record Entry(String id, List<ItemStackWithSlot> items) {
      static final Codec<Entry> CODEC = RecordCodecBuilder.create(
         i -> i.group(
               Codec.STRING.fieldOf("Id").forGetter(Entry::id),
               ItemStackWithSlot.CODEC.listOf().optionalFieldOf("Items", List.of()).forGetter(Entry::items)
            )
            .apply(i, Entry::new)
      );
   }

   private static final Codec<ChannelData> CODEC = RecordCodecBuilder.create(
      i -> i.group(Entry.CODEC.listOf().optionalFieldOf("Channels", List.of()).forGetter(ChannelData::toEntries)).apply(i, ChannelData::fromEntries)
   );

   public static final SavedDataType<ChannelData> TYPE = new SavedDataType<>(
      Identifier.fromNamespaceAndPath("ender_logistics_network", "channels"), () -> new ChannelData(), CODEC
   );

   private final Map<String, ChannelContainer> channelStorage = new HashMap<>();

   public static ChannelData get(ServerLevel level) {
      return level.getDataStorage().computeIfAbsent(TYPE);
   }

   private static ChannelData fromEntries(List<Entry> entries) {
      ChannelData data = new ChannelData();
      for (Entry entry : entries) {
         ChannelContainer container = new ChannelContainer(9, entry.id());
         container.fromEntries(entry.items());
         data.channelStorage.put(entry.id(), container);
      }

      return data;
   }

   private List<Entry> toEntries() {
      List<Entry> list = new ArrayList<>();
      for (Map.Entry<String, ChannelContainer> entry : this.channelStorage.entrySet()) {
         list.add(new Entry(entry.getKey(), entry.getValue().toEntries()));
      }

      return list;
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
