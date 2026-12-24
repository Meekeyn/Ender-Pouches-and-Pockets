package org.meekeyn.hoppevoid.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.meekeyn.hoppevoid.Config;
import org.meekeyn.hoppevoid.Item.EnderPouchItem;
import org.meekeyn.hoppevoid.block.entity.BinderStationBlockEntity;

public class BinderStationMenu extends AbstractContainerMenu {
   private final Container container;
   private final ContainerLevelAccess access;
   private BlockPos pos = null;

   public BinderStationMenu(int id, Inventory playerInv, Container container) {
      super((MenuType)ModMenuTypes.BINDER_STATION_MENU.get(), id);
      this.container = container;
      this.access = ContainerLevelAccess.NULL;
      checkContainerSize(container, 4);
      container.startOpen(playerInv.player);
      this.addSlot(new Slot(container, 0, 134, 18) {
         public boolean mayPlace(ItemStack stack) {
            if (!(stack.getItem() instanceof EnderPouchItem)) {
               return false;
            } else {
               String channelId = EnderPouchItem.getChannelId(stack);
               return channelId != null && !channelId.isEmpty();
            }
         }
      });
      this.addSlot(new Slot(container, 1, 26, 21) {
         public boolean mayPlace(ItemStack stack) {
            return Config.binderStationPouchCreationEnabled && stack.getItem() instanceof EnderPouchItem;
         }
      });
      this.addSlot(new Slot(container, 2, 26, 55) {
         public boolean mayPlace(ItemStack stack) {
            if (Config.binderStationPouchCreationEnabled && stack.getItem() instanceof EnderPouchItem) {
               if (this.container instanceof BinderStationBlockEntity station && !station.hasBoundChannel()) {
                  return false;
               }

               return true;
            } else {
               return false;
            }
         }
      });
      this.addSlot(new Slot(container, 3, 80, 55) {
         public boolean mayPlace(ItemStack stack) {
            return false;
         }

         public void onTake(Player player, ItemStack stack) {
            this.container.removeItem(2, 1);
            super.onTake(player, stack);
         }
      });
      this.addPlayerInventory(playerInv);
      this.addPlayerHotbar(playerInv);
   }

   public BinderStationMenu(int id, Inventory playerInv, FriendlyByteBuf buf) {
      this(id, playerInv, new SimpleContainer(4));
      if (buf.readBoolean()) {
         this.pos = buf.readBlockPos();
      }
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public boolean clickMenuButton(Player player, int id) {
      Level level = player.level();
      if (level.isClientSide()) {
         return true;
      } else if (this.container instanceof BinderStationBlockEntity station) {
         if (id == 0) {
            station.onBindButtonPressed(player);
         } else if (id == 1) {
            station.onClearButtonPressed(player);
         }

         return true;
      } else {
         return false;
      }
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
         if (index < 4) {
            if (!this.moveItemStackTo(itemstack1, 4, 40, true)) {
               return ItemStack.EMPTY;
            }
         } else if (!this.moveItemStackTo(itemstack1, 0, 4, false)) {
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
            this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
         }
      }
   }

   private void addPlayerHotbar(Inventory playerInventory) {
      for (int i = 0; i < 9; i++) {
         this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
      }
   }
}
