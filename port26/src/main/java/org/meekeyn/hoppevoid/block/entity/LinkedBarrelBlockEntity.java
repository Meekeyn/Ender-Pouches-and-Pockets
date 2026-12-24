package org.meekeyn.hoppevoid.block.entity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.ContainerHelper;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.meekeyn.hoppevoid.Item.EnderPouchItem;
import org.meekeyn.hoppevoid.Item.ModItems;
import org.meekeyn.hoppevoid.block.LinkedBarrelBlock;
import org.meekeyn.hoppevoid.storage.ChannelContainer;
import org.meekeyn.hoppevoid.storage.ModStorage;

public class LinkedBarrelBlockEntity extends BlockEntity implements MenuProvider, Container {
   @Nullable
   private String channelId;
   /** Storage of a barrel that has no channel yet (for example one taken from structure loot). */
   private final SimpleContainer fallback = new SimpleContainer(9) {
      @Override
      public void setChanged() {
         super.setChanged();
         LinkedBarrelBlockEntity.this.setChanged();
      }
   };

   public LinkedBarrelBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)ModBlockEntities.LINKED_BARREL_BE.get(), pos, state);
   }

   public void setChannelId(String channelId) {
      this.channelId = channelId;
      this.setChanged();
      if (this.level != null) {
         this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
      }
   }

   @Nullable
   public String getChannelId() {
      return this.channelId;
   }

   private Container getActiveContainer() {
      if (this.level instanceof ServerLevel serverLevel && this.channelId != null && !this.channelId.isEmpty()) {
         ChannelContainer container = ModStorage.getOrCreateChannelStorage(serverLevel, this.channelId);
         return (Container)(container != null ? container : this.fallback);
      }

      return this.fallback;
   }

   public Component getDisplayName() {
      return Component.translatable("container.ender_logistics_network.linked_barrel");
   }

   public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
      return new ChestMenu(MenuType.GENERIC_9x1, id, playerInventory, this.getActiveContainer(), 1);
   }

   @Override
   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      if (!this.fallback.isEmpty()) {
         NonNullList<ItemStack> items = NonNullList.withSize(this.fallback.getContainerSize(), ItemStack.EMPTY);
         for (int i = 0; i < items.size(); i++) {
            items.set(i, this.fallback.getItem(i));
         }
         ContainerHelper.saveAllItems(output, items);
      }
      if (this.channelId != null && !this.channelId.isEmpty()) {
         output.putString("ChannelId", this.channelId);
      }
   }

   @Override
   protected void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      NonNullList<ItemStack> items = NonNullList.withSize(this.fallback.getContainerSize(), ItemStack.EMPTY);
      ContainerHelper.loadAllItems(input, items);
      for (int i = 0; i < items.size(); i++) {
         this.fallback.setItem(i, items.get(i));
      }
      this.channelId = input.getString("ChannelId").orElse(null);
   }

   public void dropEmbeddedPouchAndBarrel(Level level, BlockPos pos) {
      if (!level.isClientSide()) {
         level.addFreshEntity(new ItemEntity(level, (double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5, new ItemStack(Items.BARREL)));
         Containers.dropContents(level, pos, this.fallback);
         if (this.channelId == null || this.channelId.isEmpty()) {
            return;
         }

         ItemStack pouch = new ItemStack((ItemLike)ModItems.ENDER_POUCH.get());
         if (this.channelId != null && !this.channelId.isEmpty()) {
            EnderPouchItem.setChannelId(pouch, this.channelId);
            EnderPouchItem.setLinkedToHopper(pouch, true);
         }

         level.addFreshEntity(new ItemEntity(level, (double)pos.getX() + 0.5, (double)pos.getY() + 0.75, (double)pos.getZ() + 0.5, pouch));
      }
   }

   public int getContainerSize() {
      return this.getActiveContainer().getContainerSize();
   }

   public boolean isEmpty() {
      return this.getActiveContainer().isEmpty();
   }

   public ItemStack getItem(int slot) {
      return this.getActiveContainer().getItem(slot);
   }

   public ItemStack removeItem(int slot, int amount) {
      return this.getActiveContainer().removeItem(slot, amount);
   }

   public ItemStack removeItemNoUpdate(int slot) {
      return this.getActiveContainer().removeItemNoUpdate(slot);
   }

   public void setItem(int slot, ItemStack stack) {
      this.getActiveContainer().setItem(slot, stack);
   }

   public boolean stillValid(Player player) {
      return Container.stillValidBlockEntity(this, player);
   }

   public void clearContent() {
      this.getActiveContainer().clearContent();
   }

   public void startOpen(Player player) {
      if (!player.isSpectator()) {
         this.setOpen(true);
      }
   }

   public void stopOpen(Player player) {
      if (!player.isSpectator()) {
         this.setOpen(false);
      }
   }

   private void setOpen(boolean open) {
      if (this.level != null
         && this.getBlockState().hasProperty(LinkedBarrelBlock.OPEN)
         && (Boolean)this.getBlockState().getValue(LinkedBarrelBlock.OPEN) != open) {
         this.level.setBlock(this.worldPosition, (BlockState)this.getBlockState().setValue(LinkedBarrelBlock.OPEN, open), 3);
      }
   }

   @Override
   public void preRemoveSideEffects(BlockPos pos, BlockState state) {
      if (this.level != null) {
         this.dropEmbeddedPouchAndBarrel(this.level, pos);
      }
      // no super call: it drops every Container, which here would spill the shared channel inventory
   }
}
