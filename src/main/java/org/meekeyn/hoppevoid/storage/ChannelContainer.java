package org.meekeyn.hoppevoid.storage;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class ChannelContainer extends SimpleContainer {
   private final String channelId;
   private boolean wasEmpty = true;
   private boolean suppressEvents = false;

   public ChannelContainer(int size, String channelId) {
      super(size);
      this.channelId = channelId;
   }

   public void setChanged() {
      super.setChanged();
      if (!this.suppressEvents) {
         boolean emptyNow = this.isEmpty();
         boolean emptyStateChanged = this.wasEmpty != emptyNow;
         this.wasEmpty = emptyNow;
         MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
         if (server != null) {
            ServerLevel overworld = server.overworld();
            if (overworld != null) {
               ModStorage.onChannelChanged(overworld, this.channelId, this, emptyStateChanged);
            }
         }
      }
   }

   public ListTag createTag(Provider registries) {
      ListTag list = new ListTag();

      for (int i = 0; i < this.getContainerSize(); i++) {
         ItemStack stack = this.getItem(i);
         if (!stack.isEmpty()) {
            CompoundTag itemTag = new CompoundTag();
            itemTag.putByte("Slot", (byte)i);
            stack.save(registries, itemTag);
            list.add(itemTag);
         }
      }

      return list;
   }

   public void fromTag(ListTag list, Provider registries) {
      this.suppressEvents = true;

      try {
         this.clearContent();

         for (int i = 0; i < list.size(); i++) {
            CompoundTag itemTag = list.getCompound(i);
            int slot = itemTag.getByte("Slot") & 255;
            if (slot < this.getContainerSize()) {
               this.setItem(slot, ItemStack.parseOptional(registries, itemTag));
            }
         }
      } finally {
         this.suppressEvents = false;
         this.wasEmpty = this.isEmpty();
      }
   }
}
