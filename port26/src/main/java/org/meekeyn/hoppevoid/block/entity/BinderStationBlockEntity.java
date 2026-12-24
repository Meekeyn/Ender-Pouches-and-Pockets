package org.meekeyn.hoppevoid.block.entity;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.meekeyn.hoppevoid.Config;
import org.meekeyn.hoppevoid.Item.EnderPouchItem;
import org.meekeyn.hoppevoid.menu.BinderStationMenu;
import org.meekeyn.hoppevoid.storage.ModStorage;

public class BinderStationBlockEntity extends BlockEntity implements MenuProvider, Container {
   private final NonNullList<ItemStack> items = NonNullList.withSize(4, ItemStack.EMPTY);
   @Nullable
   private String channelId = null;
   private boolean isHopperLinked = false;

   public BinderStationBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)ModBlockEntities.BINDER_STATION_BE.get(), pos, state);
   }

   public Component getDisplayName() {
      return Component.translatable("block.ender_logistics_network.binder_station");
   }

   public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
      return new BinderStationMenu(id, playerInv, this);
   }

   public int getContainerSize() {
      return this.items.size();
   }

   public boolean isEmpty() {
      for (ItemStack stack : this.items) {
         if (!stack.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public ItemStack getItem(int slot) {
      return (ItemStack)this.items.get(slot);
   }

   public void setItem(int slot, ItemStack stack) {
      this.items.set(slot, stack);
      this.setChanged();
   }

   public ItemStack removeItem(int slot, int amount) {
      ItemStack result = ContainerHelper.removeItem(this.items, slot, amount);
      if (!result.isEmpty()) {
         this.setChanged();
      }

      return result;
   }

   public ItemStack removeItemNoUpdate(int slot) {
      ItemStack itemstack = (ItemStack)this.items.get(slot);
      if (itemstack.isEmpty()) {
         return ItemStack.EMPTY;
      } else {
         this.items.set(slot, ItemStack.EMPTY);
         return itemstack;
      }
   }

   @Override
   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      if (this.channelId != null) {
         output.putString("ChannelId", this.channelId);
      }

      output.putBoolean("IsHopperLinked", this.isHopperLinked);
      ContainerHelper.saveAllItems(output, this.items);
   }

   @Override
   protected void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      this.channelId = input.getString("ChannelId").orElse(null);
      this.isHopperLinked = input.getBooleanOr("IsHopperLinked", false);
      this.items.clear();
      ContainerHelper.loadAllItems(input, this.items);
   }

   public void clearContent() {
      this.items.clear();
   }

   public boolean canPlaceItem(int slot, ItemStack stack) {
      return stack.getItem() instanceof EnderPouchItem;
   }

   public void onBindButtonPressed(Player player) {
      Level level = this.level;
      if (level != null && !level.isClientSide()) {
         if (!Config.binderStationPouchCreationEnabled) {
            player.sendSystemMessage(Component.translatable("message.ender_logistics_network.binder_station_creation_disabled"));
         } else {
            ItemStack topStack = (ItemStack)this.items.get(1);
            if (topStack.getItem() instanceof EnderPouchItem) {
               String newChannelId = EnderPouchItem.getOrCreateChannelId(topStack);
               this.channelId = newChannelId;
               this.isHopperLinked = EnderPouchItem.isLinkedToHopper(topStack);
               if (level instanceof ServerLevel serverLevel) {
                  ModStorage.getOrCreateChannelStorage(serverLevel, newChannelId);
               }

               EnderPouchItem.setChannelId(topStack, newChannelId);
               this.setChanged();
               level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
            }
         }
      }
   }

   public void onClearButtonPressed(Player player) {
      Level level = this.level;
      if (level != null && !level.isClientSide()) {
         ItemStack slot0 = (ItemStack)this.items.get(0);
         boolean pouchWasCleared = slot0.getItem() instanceof EnderPouchItem && EnderPouchItem.hasChannel(slot0);
         if (pouchWasCleared) {
            ItemStack newStack = slot0.copy();
            EnderPouchItem.clearChannel(newStack);
            this.items.set(0, newStack);
         } else {
            this.channelId = null;
            this.isHopperLinked = false;
            this.items.set(3, ItemStack.EMPTY);
         }

         this.setChanged();
         level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
      }
   }

   @Nullable
   public ClientboundBlockEntityDataPacket getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      return this.saveWithoutMetadata(registries);
   }

   @Nullable
   public String getChannelId() {
      return this.channelId;
   }

   public boolean hasBoundChannel() {
      return this.channelId != null && !this.channelId.isEmpty();
   }

   public void dropContents(Level level, BlockPos pos) {
      if (!level.isClientSide()) {
         for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
               ItemEntity itemEntity = new ItemEntity(level, (double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5, stack.copy());
               itemEntity.setDeltaMovement((level.getRandom().nextDouble() - 0.5) * 0.2, level.getRandom().nextDouble() * 0.3, (level.getRandom().nextDouble() - 0.5) * 0.2);
               level.addFreshEntity(itemEntity);
            }
         }

         this.items.clear();
      }
   }

   public boolean stillValid(Player player) {
      return Container.stillValidBlockEntity(this, player);
   }

   public void startOpen(Player player) {
   }

   public void stopOpen(Player player) {
   }

   public static void tick(Level level, BlockPos pos, BlockState state, BinderStationBlockEntity blockEntity) {
      if (!level.isClientSide()) {
         String currentChannelId = blockEntity.channelId;
         ItemStack inputStack = (ItemStack)blockEntity.items.get(2);
         ItemStack outputStack = (ItemStack)blockEntity.items.get(3);
         if (Config.binderStationPouchCreationEnabled
            && currentChannelId != null
            && !currentChannelId.isEmpty()
            && !inputStack.isEmpty()
            && inputStack.getItem() instanceof EnderPouchItem) {
            if (outputStack.isEmpty()) {
               ItemStack result = inputStack.copy();
               result.setCount(1);
               EnderPouchItem.setChannelId(result, currentChannelId);
               if (blockEntity.isHopperLinked) {
                  EnderPouchItem.setLinkedToHopper(result, true);
               }

               blockEntity.items.set(3, result);
               blockEntity.setChanged();
            }
         } else if (!outputStack.isEmpty()) {
            blockEntity.items.set(3, ItemStack.EMPTY);
            blockEntity.setChanged();
         }
      }
   }

   @Override
   public void preRemoveSideEffects(BlockPos pos, BlockState state) {
      if (this.level != null) {
         this.dropContents(this.level, pos);
      }

      super.preRemoveSideEffects(pos, state);
   }
}
