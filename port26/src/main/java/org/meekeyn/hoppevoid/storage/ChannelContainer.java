package org.meekeyn.hoppevoid.storage;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ItemStackWithSlot;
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

   @Override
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

   public List<ItemStackWithSlot> toEntries() {
      List<ItemStackWithSlot> list = new ArrayList<>();
      for (int i = 0; i < this.getContainerSize(); i++) {
         ItemStack stack = this.getItem(i);
         if (!stack.isEmpty()) {
            list.add(new ItemStackWithSlot(i, stack));
         }
      }

      return list;
   }

   public void fromEntries(List<ItemStackWithSlot> entries) {
      this.suppressEvents = true;

      try {
         this.clearContent();
         for (ItemStackWithSlot entry : entries) {
            if (entry.isValidInContainer(this.getContainerSize())) {
               this.setItem(entry.slot(), entry.stack());
            }
         }
      } finally {
         this.suppressEvents = false;
         this.wasEmpty = this.isEmpty();
      }
   }
}
