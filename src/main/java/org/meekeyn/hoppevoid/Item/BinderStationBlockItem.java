package org.meekeyn.hoppevoid.Item;

import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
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

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      // a stack shares one inventory, so only a single station can be opened
      if (!player.isCrouching() && player.getItemInHand(hand).getCount() == 1) {
         ItemStack stack = player.getItemInHand(hand);
         if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            SimpleContainer container = new BinderStationBlockItem.ItemStackContainer(stack, 4, level.registryAccess());
            serverPlayer.openMenu(
               new SimpleMenuProvider(
                  (id, playerInv, p) -> new BinderStationMenu(id, playerInv, container), Component.translatable("item.ender_logistics_network.binder_station")
               ),
               buf -> buf.writeBoolean(false)
            );
         }

         return InteractionResultHolder.success(stack);
      } else {
         return super.use(level, player, hand);
      }
   }

   private static class ItemStackContainer extends SimpleContainer {
      private final ItemStack stack;
      private final Provider registries;

      public ItemStackContainer(ItemStack stack, int size, Provider registries) {
         super(size);
         this.stack = stack;
         this.registries = registries;
         CompoundTag tag = StackData.get(stack);
         if (tag.contains("Items")) {
            NonNullList<ItemStack> tempItems = NonNullList.withSize(size, ItemStack.EMPTY);
            ContainerHelper.loadAllItems(tag, tempItems, registries);

            for (int i = 0; i < size; i++) {
               this.setItem(i, (ItemStack)tempItems.get(i));
            }
         }
      }

      // closes the menu once the station leaves the hand, so its contents cannot be copied
      @Override
      public boolean stillValid(Player player) {
         return !this.stack.isEmpty() && this.stack.getCount() == 1
            && (player.getMainHandItem() == this.stack || player.getOffhandItem() == this.stack);
      }

      public void setChanged() {
         super.setChanged();
         CompoundTag tag = StackData.get(this.stack);
         NonNullList<ItemStack> tempItems = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);

         for (int i = 0; i < this.getContainerSize(); i++) {
            tempItems.set(i, this.getItem(i));
         }

         ContainerHelper.saveAllItems(tag, tempItems, this.registries);
         StackData.set(this.stack, tag);
      }
   }
}
