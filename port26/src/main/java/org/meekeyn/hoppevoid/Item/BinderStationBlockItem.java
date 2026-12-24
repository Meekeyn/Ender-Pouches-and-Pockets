package org.meekeyn.hoppevoid.Item;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.meekeyn.hoppevoid.menu.BinderStationMenu;
import org.meekeyn.hoppevoid.util.StackData;

public class BinderStationBlockItem extends BlockItem {
   public BinderStationBlockItem(Block block, Properties properties) {
      super(block, properties);
   }

   @Override
   public InteractionResult use(Level level, Player player, InteractionHand hand) {
      // a stack shares one inventory, so only a single station can be opened
      if (!player.isCrouching() && player.getItemInHand(hand).getCount() == 1) {
         ItemStack stack = player.getItemInHand(hand);
         if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            SimpleContainer container = new BinderStationBlockItem.ItemStackContainer(stack, 4);
            serverPlayer.openMenu(
               new SimpleMenuProvider(
                  (id, playerInv, p) -> new BinderStationMenu(id, playerInv, container), Component.translatable("item.ender_logistics_network.binder_station")
               ),
               buf -> buf.writeBoolean(false)
            );
         }

         return InteractionResult.SUCCESS;
      } else {
         return super.use(level, player, hand);
      }
   }

   private static class ItemStackContainer extends SimpleContainer {
      private final ItemStack stack;

      public ItemStackContainer(ItemStack stack, int size) {
         super(size);
         this.stack = stack;
         CompoundTag tag = StackData.get(stack);
         tag.read("Items", ItemStackWithSlot.CODEC.listOf()).ifPresent(list -> {
            for (ItemStackWithSlot entry : list) {
               if (entry.isValidInContainer(size)) {
                  this.setItem(entry.slot(), entry.stack());
               }
            }
         });
      }

      // closes the menu once the station leaves the hand, so its contents cannot be copied
      @Override
      public boolean stillValid(Player player) {
         return !this.stack.isEmpty() && this.stack.getCount() == 1
            && (player.getMainHandItem() == this.stack || player.getOffhandItem() == this.stack);
      }

      @Override
      public void setChanged() {
         super.setChanged();
         List<ItemStackWithSlot> list = new ArrayList<>();
         for (int i = 0; i < this.getContainerSize(); i++) {
            if (!this.getItem(i).isEmpty()) {
               list.add(new ItemStackWithSlot(i, this.getItem(i)));
            }
         }

         CompoundTag tag = StackData.get(this.stack);
         if (list.isEmpty()) {
            tag.remove("Items");
         } else {
            tag.store("Items", ItemStackWithSlot.CODEC.listOf(), list);
         }

         StackData.set(this.stack, tag);
      }
   }
}
