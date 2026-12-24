package org.meekeyn.hoppevoid.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.meekeyn.hoppevoid.menu.WoodenHopperMenu;

public class WoodenHopperBlockEntity extends HopperBlockEntity {
   public WoodenHopperBlockEntity(BlockPos pos, BlockState state) {
      super(pos, state);
      this.setItems(NonNullList.withSize(1, ItemStack.EMPTY));
   }

   public BlockEntityType<?> getType() {
      return (BlockEntityType<?>)ModBlockEntities.WOODEN_HOPPER_BE.get();
   }

   public int getContainerSize() {
      return 1;
   }

   public int getMaxStackSize() {
      return 1;
   }

   public int getMaxStackSize(ItemStack stack) {
      return 1;
   }

   public boolean canPlaceItem(int slot, ItemStack stack) {
      return slot == 0 && this.getItem(slot).isEmpty();
   }

   public void setItem(int slot, ItemStack stack) {
      if (slot == 0 && stack.getCount() > 1) {
         ItemStack accepted = stack.copy();
         accepted.setCount(1);
         ItemStack remainder = stack.copy();
         remainder.shrink(1);
         super.setItem(slot, accepted);
         this.dropRemainder(remainder);
      } else {
         super.setItem(slot, stack);
      }
   }

   private void dropRemainder(ItemStack remainder) {
      if (!remainder.isEmpty() && this.level != null && !this.level.isClientSide()) {
         ItemEntity item = new ItemEntity(
            this.level, (double)this.worldPosition.getX() + 0.5, (double)this.worldPosition.getY() + 1.0, (double)this.worldPosition.getZ() + 0.5, remainder
         );
         item.setDeltaMovement(0.0, 0.05, 0.0);
         this.level.addFreshEntity(item);
      }
   }

   public void setCooldown(int cooldown) {
      super.setCooldown(cooldown > 0 ? 64 : 0);
   }

   protected AbstractContainerMenu createMenu(int id, Inventory player) {
      return new WoodenHopperMenu(id, player, this);
   }

   public Component getDisplayName() {
      return Component.translatable("container.ender_logistics_network.wooden_hopper");
   }
}
