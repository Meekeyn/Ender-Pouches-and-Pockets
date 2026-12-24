package org.meekeyn.hoppevoid.block.entity;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.transfer.item.VanillaInventoryCodeHooks;
import org.meekeyn.hoppevoid.Config;
import org.meekeyn.hoppevoid.Item.EnderPouchItem;
import org.meekeyn.hoppevoid.menu.EnderHopperMenu;
import org.meekeyn.hoppevoid.storage.ModStorage;

public class EnderHopperBlockEntity extends HopperBlockEntity {
   @Nullable
   private String channelId = null;
   private int customCooldown = -1;
   private boolean chunkForced;
   private final AABB itemSuckAabb;

   public EnderHopperBlockEntity(BlockPos pos, BlockState state) {
      super(pos, state);
      this.itemSuckAabb = new AABB(
         (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), (double)(pos.getX() + 1), (double)pos.getY() + 1.5, (double)(pos.getZ() + 1)
      );
   }

   public BlockEntityType<?> getType() {
      return (BlockEntityType<?>)ModBlockEntities.ENDER_HOPPER_BE.get();
   }

   protected AbstractContainerMenu createMenu(int id, Inventory playerInventory) {
      return new EnderHopperMenu(id, playerInventory, this, this.getShortChannelId(), this.getContainerSize());
   }

   public Component getDisplayName() {
      return Component.translatable("container.ender_logistics_network.ender_hopper");
   }

   public void setChannelId(String channelId) {
      String oldId = this.channelId;
      this.channelId = channelId;
      if (oldId != null && !oldId.equals(channelId) && this.level != null && !this.level.isClientSide()) {
         ModStorage.unregisterHopper(oldId, GlobalPos.of(this.level.dimension(), this.getBlockPos()));
         this.updateChunkLoading(false);
      }

      if (channelId != null && this.level != null && !this.level.isClientSide() && this.level instanceof ServerLevel serverLevel) {
         Container channelStorage = ModStorage.getOrCreateChannelStorage(serverLevel, channelId);

         for (int i = 0; i < super.getContainerSize(); i++) {
            ItemStack stack = super.getItem(i);
            if (!stack.isEmpty()) {
               ItemStack remaining = addItem(null, channelStorage, stack, null);
               super.setItem(i, remaining);
            }
         }

         ModStorage.registerHopper(channelId, GlobalPos.of(this.level.dimension(), this.getBlockPos()));
         if (!channelStorage.isEmpty()) {
            this.updateChunkLoading(true);
         }
      }

      this.setChanged();
      if (this.level != null) {
         this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
      }
   }

   @Nullable
   public String getChannelId() {
      return this.channelId;
   }

   public String getShortChannelId() {
      return this.channelId != null && !this.channelId.isEmpty() ? EnderPouchItem.getShortChannelId(this.channelId) : "";
   }

   public void setRemoved() {
      if (this.channelId != null && this.level != null) {
         ModStorage.unregisterHopper(this.channelId, GlobalPos.of(this.level.dimension(), this.getBlockPos()));
      }

      this.updateChunkLoading(false);
      super.setRemoved();
   }

   public void onLoad() {
      super.onLoad();
      if (this.channelId != null && this.level != null && !this.level.isClientSide() && this.level instanceof ServerLevel serverLevel) {
         Container storage = ModStorage.getOrCreateChannelStorage(serverLevel, this.channelId);
         ModStorage.registerHopper(this.channelId, GlobalPos.of(this.level.dimension(), this.getBlockPos()));
         this.updateChunkLoading(!storage.isEmpty());
      }
   }

   public void updateChunkLoading(boolean force) {
      if (this.chunkForced != force) {
         if (this.level instanceof ServerLevel serverLevel) {
            ChunkPos chunkPos = ChunkPos.containing(this.getBlockPos());
            ModStorage.setChunkForced(serverLevel, chunkPos.x(), chunkPos.z(), force);
            this.chunkForced = force;
         }
      }
   }

   private Container getActiveInventory() {
      return this.channelId != null && this.level != null && !this.level.isClientSide() && this.level instanceof ServerLevel serverLevel
         ? ModStorage.getChannelStorage(serverLevel, this.channelId)
         : null;
   }

   public int getContainerSize() {
      Container active = this.getActiveInventory();
      return active != null ? active.getContainerSize() : super.getContainerSize();
   }

   public boolean isEmpty() {
      Container active = this.getActiveInventory();
      return active != null ? active.isEmpty() : super.isEmpty();
   }

   public ItemStack getItem(int slot) {
      Container active = this.getActiveInventory();
      return active != null ? active.getItem(slot) : super.getItem(slot);
   }

   public ItemStack removeItem(int slot, int amount) {
      Container active = this.getActiveInventory();
      return active != null ? active.removeItem(slot, amount) : super.removeItem(slot, amount);
   }

   public ItemStack removeItemNoUpdate(int slot) {
      Container active = this.getActiveInventory();
      return active != null ? active.removeItemNoUpdate(slot) : super.removeItemNoUpdate(slot);
   }

   public void setItem(int slot, ItemStack stack) {
      Container active = this.getActiveInventory();
      if (active != null) {
         active.setItem(slot, stack);
      } else {
         super.setItem(slot, stack);
      }
   }

   public void clearContent() {
      Container active = this.getActiveInventory();
      if (active != null) {
         active.clearContent();
      }

      super.clearContent();
   }

   @Override
   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      if (this.channelId != null) {
         output.putString("ChannelId", this.channelId);
      }

      output.putInt("CustomCooldown", this.customCooldown);
   }

   @Override
   protected void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      input.getString("ChannelId").ifPresent(id -> this.channelId = id);
      input.getInt("CustomCooldown").ifPresent(value -> this.customCooldown = value);
   }

   public int getCustomCooldown() {
      return this.customCooldown;
   }

   public void setCustomCooldown(int i) {
      this.customCooldown = i;
   }

   public boolean isOnCustomCooldown() {
      return this.customCooldown > 0;
   }

   public static void pushItemsTick(Level level, BlockPos pos, BlockState state, EnderHopperBlockEntity blockEntity) {
      if (!Config.enderHopperFunctionEnabled) {
         blockEntity.updateChunkLoading(false);
      } else {
         blockEntity.customCooldown--;
         if (!level.isClientSide() && blockEntity.channelId != null && level.getGameTime() % 100L == 0L && level instanceof ServerLevel serverLevel) {
            Container storage = ModStorage.getChannelStorage(serverLevel, blockEntity.channelId);
            if (storage != null && storage.isEmpty()) {
               blockEntity.updateChunkLoading(false);
            }
         }

         if (!blockEntity.isOnCustomCooldown()) {
            blockEntity.setCustomCooldown(0);
            if (blockEntity.tryMoveItems()) {
               blockEntity.setCustomCooldown(2);
               setChanged(level, pos, state);
            }
         }
      }
   }

   private boolean tryMoveItems() {
      if (this.level != null && !this.level.isClientSide() && !this.isOnCustomCooldown() && (Boolean)this.getBlockState().getValue(HopperBlock.ENABLED)) {
         boolean flag = false;
         if (!this.isEmpty()) {
            flag = this.ejectItems();
         }

         if (!this.inventoryFull()) {
            flag |= this.suckInItems();
         }

         return flag;
      } else {
         return false;
      }
   }

   private boolean inventoryFull() {
      for (int i = 0; i < this.getContainerSize(); i++) {
         ItemStack stack = this.getItem(i);
         if (stack.isEmpty() || stack.getCount() < stack.getMaxStackSize()) {
            return false;
         }
      }

      return true;
   }

   private boolean ejectItems() {
      Direction facing = this.getBlockState().getValue(HopperBlock.FACING);
      var targetOrHandler = HopperBlockEntity.getContainerOrHandlerAt(this.level, this.getBlockPos().relative(facing), facing.getOpposite());
      if (targetOrHandler.isEmpty()) {
         return false;
      }

      if (targetOrHandler.container() == null) {
         return VanillaInventoryCodeHooks.insertHook(this, targetOrHandler.itemHandler());
      }

      Container target = targetOrHandler.container();
      {
         Direction direction = ((Direction)this.getBlockState().getValue(HopperBlock.FACING)).getOpposite();
         if (isFullContainer(target, direction)) {
            return false;
         } else {
            for (int i = 0; i < this.getContainerSize(); i++) {
               if (!this.getItem(i).isEmpty()) {
                  ItemStack original = this.getItem(i).copy();
                  ItemStack moving = this.removeItem(i, 4);
                  int movingCount = moving.getCount();
                  ItemStack remaining = addItem(this, target, moving, direction);
                  int moved = movingCount - remaining.getCount();
                  if (moved > 0) {
                     ItemStack kept = original.copy();
                     kept.shrink(moved);
                     this.setItem(i, kept);
                     target.setChanged();
                     return true;
                  }

                  this.setItem(i, original);
               }
            }

            return false;
         }
      }
   }

   private boolean suckInItems() {
      var sourceOrHandler = HopperBlockEntity.getContainerOrHandlerAt(this.level, this.getBlockPos().above(), Direction.DOWN);
      if (sourceOrHandler.container() == null && sourceOrHandler.itemHandler() != null) {
         return VanillaInventoryCodeHooks.extractHook(this, sourceOrHandler.itemHandler());
      }

      Container source = sourceOrHandler.container();
      if (source != null) {
         Direction direction = Direction.DOWN;
         if (isEmptyContainer(source, direction)) {
            return false;
         } else {
            if (source instanceof WorldlyContainer worldlyContainer) {
               for (int slot : worldlyContainer.getSlotsForFace(direction)) {
                  if (tryTakeInItemFromSlot(this, source, slot, direction)) {
                     return true;
                  }
               }
            } else {
               for (int slotx = 0; slotx < source.getContainerSize(); slotx++) {
                  if (tryTakeInItemFromSlot(this, source, slotx, direction)) {
                     return true;
                  }
               }
            }

            return false;
         }
      } else {
         for (ItemEntity item : getItemsAtAndAbove(this)) {
            if (addItem(this, item)) {
               return true;
            }
         }

         return false;
      }
   }

   @Nullable
   private static Container getTargetContainer(EnderHopperBlockEntity hopper) {
      return HopperBlockEntity.getContainerAt(hopper.getLevel(), hopper.getBlockPos().relative((Direction)hopper.getBlockState().getValue(HopperBlock.FACING)));
   }

   @Nullable
   private static Container getSourceContainer(EnderHopperBlockEntity hopper) {
      return HopperBlockEntity.getContainerAt(hopper.getLevel(), hopper.getBlockPos().above());
   }

   public static List<ItemEntity> getItemsAtAndAbove(EnderHopperBlockEntity hopper) {
      return hopper.getLevel().getEntitiesOfClass(ItemEntity.class, hopper.itemSuckAabb, EntitySelector.ENTITY_STILL_ALIVE);
   }

   private static boolean isFullContainer(Container container, Direction direction) {
      if (container instanceof WorldlyContainer worldlyContainer) {
         for (int slot : worldlyContainer.getSlotsForFace(direction)) {
            ItemStack itemstack = container.getItem(slot);
            if (itemstack.getCount() < itemstack.getMaxStackSize()) {
               return false;
            }
         }
      } else {
         for (int slotx = 0; slotx < container.getContainerSize(); slotx++) {
            ItemStack itemstack = container.getItem(slotx);
            if (itemstack.getCount() < itemstack.getMaxStackSize()) {
               return false;
            }
         }
      }

      return true;
   }

   private static boolean isEmptyContainer(Container container, Direction direction) {
      if (container instanceof WorldlyContainer worldlyContainer) {
         for (int slot : worldlyContainer.getSlotsForFace(direction)) {
            if (!container.getItem(slot).isEmpty()) {
               return false;
            }
         }
      } else {
         for (int slotx = 0; slotx < container.getContainerSize(); slotx++) {
            if (!container.getItem(slotx).isEmpty()) {
               return false;
            }
         }
      }

      return true;
   }

   private static boolean tryTakeInItemFromSlot(Hopper hopper, Container container, int slot, Direction direction) {
      ItemStack itemstack = container.getItem(slot);
      if (!itemstack.isEmpty() && canTakeItemFromContainer(container, itemstack, slot, direction)) {
         ItemStack itemstack1 = itemstack.copy();
         ItemStack itemstack2 = addItem(container, hopper, container.removeItem(slot, 1), (Direction)null);
         if (itemstack2.isEmpty()) {
            container.setChanged();
            return true;
         }

         container.setItem(slot, itemstack1);
      }

      return false;
   }

   private static boolean canTakeItemFromContainer(Container container, ItemStack stack, int slot, Direction direction) {
      return !(container instanceof WorldlyContainer) || ((WorldlyContainer)container).canTakeItemThroughFace(slot, stack, direction);
   }

   public static ItemStack addItem(@Nullable Container source, Container target, ItemStack stack, @Nullable Direction direction) {
      if (target instanceof WorldlyContainer && direction != null) {
         WorldlyContainer worldlycontainer = (WorldlyContainer)target;
         int[] aint = worldlycontainer.getSlotsForFace(direction);

         for (int i = 0; i < aint.length && !stack.isEmpty(); i++) {
            stack = tryMoveInItem(source, target, stack, aint[i], direction);
         }
      } else {
         int j = target.getContainerSize();

         for (int k = 0; k < j && !stack.isEmpty(); k++) {
            stack = tryMoveInItem(source, target, stack, k, direction);
         }
      }

      return stack;
   }

   public static boolean addItem(Container container, ItemEntity itemEntity) {
      boolean flag = false;
      ItemStack itemstack = itemEntity.getItem().copy();
      ItemStack itemstack1 = addItem((Container)null, container, itemstack, (Direction)null);
      if (itemstack1.isEmpty()) {
         flag = true;
         itemEntity.discard();
      } else {
         itemEntity.setItem(itemstack1);
      }

      return flag;
   }

   private static ItemStack tryMoveInItem(@Nullable Container source, Container target, ItemStack stack, int slot, @Nullable Direction direction) {
      ItemStack itemstack = target.getItem(slot);
      if (canPlaceItemInContainer(target, stack, slot, direction)) {
         boolean flag = false;
         if (itemstack.isEmpty()) {
            target.setItem(slot, stack);
            stack = ItemStack.EMPTY;
            flag = true;
         } else if (canMergeItems(itemstack, stack)) {
            int i = stack.getMaxStackSize() - itemstack.getCount();
            int j = Math.min(stack.getCount(), i);
            stack.shrink(j);
            itemstack.grow(j);
            flag = j > 0;
         }

         if (flag) {
            target.setChanged();
         }
      }

      return stack;
   }

   private static boolean canPlaceItemInContainer(Container container, ItemStack stack, int slot, @Nullable Direction direction) {
      return !container.canPlaceItem(slot, stack)
         ? false
         : !(container instanceof WorldlyContainer) || ((WorldlyContainer)container).canPlaceItemThroughFace(slot, stack, direction);
   }

   private static boolean canMergeItems(ItemStack stack1, ItemStack stack2) {
      return stack1.getItem() == stack2.getItem()
         && stack1.getDamageValue() == stack2.getDamageValue()
         && stack1.getCount() <= stack1.getMaxStackSize()
         && ItemStack.isSameItemSameComponents(stack1, stack2);
   }

   @Override
   public void preRemoveSideEffects(BlockPos pos, BlockState state) {
      if (this.channelId != null && this.level instanceof ServerLevel serverLevel) {
         Container storage = ModStorage.getStorageIfExists(serverLevel, this.channelId);
         if (storage != null) {
            net.minecraft.world.Containers.dropContents(this.level, pos, storage);
            storage.clearContent();
         }

         ModStorage.removeStorage(serverLevel, this.channelId);
      }

      super.preRemoveSideEffects(pos, state);
   }
}
