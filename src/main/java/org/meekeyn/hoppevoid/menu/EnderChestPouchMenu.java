package org.meekeyn.hoppevoid.menu;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.meekeyn.hoppevoid.Item.EnderPouchItem;

public class EnderChestPouchMenu extends AbstractContainerMenu {
   private static final int SLOTS_PER_ROW = 9;
   private static final int ROW_COUNT = 3;
   private final Container container;
   private static final String LOCK_TAG = "ender_logistics_network_pouch_lock";
   private final Player owner;
   private boolean pouchDepositLocked;

   /** Last lock state chosen by the player (persisted on the player, default = locked). */
   public static boolean loadSavedLock(Player player) {
      net.minecraft.nbt.CompoundTag data = player.getPersistentData();
      return !data.contains(LOCK_TAG) || data.getBoolean(LOCK_TAG);
   }

   public static void saveLock(Player player, boolean locked) {
      player.getPersistentData().putBoolean(LOCK_TAG, locked);
   }

   public EnderChestPouchMenu(int containerId, Inventory playerInventory, Container container, boolean pouchDepositLocked) {
      super(MenuType.GENERIC_9x3, containerId);
      this.owner = playerInventory.player;
      checkContainerSize(container, 27);
      this.container = container;
      this.pouchDepositLocked = pouchDepositLocked;
      container.startOpen(playerInventory.player);

      for (int row = 0; row < 3; row++) {
         for (int column = 0; column < 9; column++) {
            this.addSlot(new EnderChestSlot(container, column + row * 9, 8 + column * 18, 18 + row * 18));
         }
      }

      for (int row = 0; row < 3; row++) {
         for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 103 + row * 18));
         }
      }

      for (int column = 0; column < 9; column++) {
         this.addSlot(new Slot(playerInventory, column, 8 + column * 18, 161));
      }
   }

   public void setPouchDepositLocked(boolean pouchDepositLocked) {
      this.pouchDepositLocked = pouchDepositLocked;
      if (!this.owner.level().isClientSide) {
         saveLock(this.owner, pouchDepositLocked);
      }
   }

   public boolean isPouchDepositLocked() {
      return this.pouchDepositLocked;
   }

   @Override
   public boolean stillValid(Player player) {
      return this.container.stillValid(player);
   }

   @Override
   public ItemStack quickMoveStack(Player player, int index) {
      ItemStack result = ItemStack.EMPTY;
      Slot slot = this.slots.get(index);
      if (slot != null && slot.hasItem()) {
         ItemStack slotStack = slot.getItem();
         result = slotStack.copy();
         if (index < ROW_COUNT * SLOTS_PER_ROW) {
            if (!this.moveItemStackTo(slotStack, ROW_COUNT * SLOTS_PER_ROW, this.slots.size(), true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(slotStack, 0, ROW_COUNT * SLOTS_PER_ROW, false)) {
            return ItemStack.EMPTY;
         }

         if (slotStack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
         } else {
            slot.setChanged();
         }
      }

      return result;
   }

   @Override
   public void removed(Player player) {
      super.removed(player);
      this.container.stopOpen(player);
   }

   private class EnderChestSlot extends Slot {
      EnderChestSlot(Container container, int slot, int x, int y) {
         super(container, slot, x, y);
      }

      @Override
      public boolean mayPlace(ItemStack stack) {
         if (!EnderChestPouchMenu.this.pouchDepositLocked || !(stack.getItem() instanceof EnderPouchItem)) {
            return true;
         }
         // only the plain Ender pouch (no bound channel) is blocked; bound pouches may be placed
         String channel = EnderPouchItem.getChannelId(stack);
         return channel != null && !channel.isEmpty();
      }
   }
}
