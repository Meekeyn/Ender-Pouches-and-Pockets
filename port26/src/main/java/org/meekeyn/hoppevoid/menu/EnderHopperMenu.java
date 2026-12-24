package org.meekeyn.hoppevoid.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class EnderHopperMenu extends AbstractContainerMenu {
   private final Container container;
   public final String shortChannelId;
   private final int containerSlotCount;

   public EnderHopperMenu(int id, Inventory playerInv, Container container, String shortChannelId, int containerSlotCount) {
      super((MenuType)ModMenuTypes.ENDER_HOPPER_MENU.get(), id);
      this.container = container;
      this.shortChannelId = shortChannelId;
      this.containerSlotCount = containerSlotCount;
      checkContainerSize(container, containerSlotCount);
      container.startOpen(playerInv.player);
      int startX = 8 + (9 - containerSlotCount) * 9;

      for (int i = 0; i < containerSlotCount; i++) {
         this.addSlot(new Slot(container, i, startX + i * 18, 18));
      }

      this.addPlayerInventory(playerInv);
      this.addPlayerHotbar(playerInv);
   }

   public EnderHopperMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
      this(id, playerInv, new SimpleContainer(buf.readVarInt()), buf.readUtf(6), buf.readVarInt());
   }

   public boolean stillValid(Player player) {
      return this.container.stillValid(player);
   }

   public ItemStack quickMoveStack(Player player, int index) {
      ItemStack itemstack = ItemStack.EMPTY;
      Slot slot = (Slot)this.slots.get(index);
      if (slot != null && slot.hasItem()) {
         ItemStack itemstack1 = slot.getItem();
         itemstack = itemstack1.copy();
         if (index < this.containerSlotCount) {
            if (!this.moveItemStackTo(itemstack1, this.containerSlotCount, this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(itemstack1, 0, this.containerSlotCount, false)) {
            return ItemStack.EMPTY;
         }

         if (itemstack1.isEmpty()) {
            slot.set(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }

         if (itemstack1.getCount() == itemstack.getCount()) {
            return ItemStack.EMPTY;
         }

         slot.onTake(player, itemstack1);
      }

      return itemstack;
   }

   public void removed(Player player) {
      super.removed(player);
      this.container.stopOpen(player);
   }

   private void addPlayerInventory(Inventory playerInventory) {
      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 49 + i * 18));
         }
      }
   }

   private void addPlayerHotbar(Inventory playerInventory) {
      for (int i = 0; i < 9; i++) {
         this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 107));
      }
   }
}
