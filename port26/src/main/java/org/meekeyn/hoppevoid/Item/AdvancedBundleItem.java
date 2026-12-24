package org.meekeyn.hoppevoid.Item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.BundleTooltip;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import org.meekeyn.hoppevoid.Config;
import org.meekeyn.hoppevoid.util.StackData;

public class AdvancedBundleItem extends Item {
   private static final String SELECTED_TAG = "SelectedIndex";
   private static final int[] BRIGHT_DYE_COLORS = new int[]{
      0xF9F9F9, 0xFF9F1C, 0xFF4FD8, 0x55C7FF, 0xFFE45C, 0x9DFF4D, 0xFF8DB3, 0x9A9A9A,
      0xD6D6D6, 0x2EE7E0, 0xC47CFF, 0x4E8CFF, 0xB98555, 0x4DCC5A, 0xFF4D4D, 0x3F3F46
   };

   public AdvancedBundleItem(Properties properties) {
      super(properties.stacksTo(1));
   }

   public static List<ItemStack> getBundleContents(ItemStack stack) {
      return loadItems(stack);
   }

   public static void setSelectedIndex(ItemStack stack, int index) {
      StackData.update(stack, tag -> tag.putInt("SelectedIndex", index));
   }

   public boolean canFitInsideContainerItems() {
      return false;
   }

   public boolean isBarVisible(ItemStack stack) {
      return isEnabled() && getContentWeight(stack) > 0;
   }

   public boolean isFoil(ItemStack stack) {
      return true;
   }

   public Component getName(ItemStack stack) {
      DyeColor color = getNearestDyeColor(stack);
      if (color != null) {
         return Component.translatable(
            "item.ender_logistics_network.advanced_bundle.colored",
            Component.translatable("color.ender_logistics_network." + color.getName())
         );
      }

      return super.getName(stack);
   }

   public int getBarWidth(ItemStack stack) {
      int weight = getContentWeight(stack);
      return Math.min(1 + Mth.floor((float)weight * 12.0F / (float)getCapacity()), 13);
   }

   public int getBarColor(ItemStack stack) {
      return 6970061;
   }

   public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
      if (!isEnabled()) {
         return Optional.empty();
      } else {
         List<ItemStack> items = groupIdentical(getBundleContents(stack));
         if (items.isEmpty()) {
            return Optional.empty();
         } else {
            return Optional.of(new BundleTooltip(new BundleContents(items.stream().map(ItemStackTemplate::fromNonEmptyStack).toList())));
         }
      }
   }

   @Override
   public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, context, display, tooltip, flag);
      int used = getContentWeight(stack);
      if (!isEnabled()) {
         tooltip.accept(Component.translatable("tooltip.ender_logistics_network.disabled").withStyle(ChatFormatting.RED));
      } else {
         tooltip.accept(Component.literal(used + "/" + getCapacity()).withStyle(ChatFormatting.GRAY));
      }

      DyeColor color = getNearestDyeColor(stack);
      if (color != null) {
         tooltip.accept(
            Component.translatable(
                  "tooltip.ender_logistics_network.advanced_bundle.color",
                  Component.translatable("color.ender_logistics_network." + color.getName())
               )
               .withStyle(ChatFormatting.GRAY)
         );
      }
   }

   public static int getDisplayColor(ItemStack stack) {
      DyeColor color = getNearestDyeColor(stack);
      if (color != null) {
         return BRIGHT_DYE_COLORS[color.getId()];
      }

      return DyedItemColor.getOrDefault(stack, 16777215) & 0xFFFFFF;
   }

   public static float getDisplayColorId(ItemStack stack) {
      DyeColor color = getNearestDyeColor(stack);
      return color == null ? 0.0F : (float)(color.getId() + 1);
   }

   private static DyeColor getNearestDyeColor(ItemStack stack) {
      DyedItemColor dyedColor = stack.get(DataComponents.DYED_COLOR);
      if (dyedColor == null) {
         return null;
      }

      int rgb = dyedColor.rgb();
      DyeColor nearest = DyeColor.WHITE;
      int nearestDistance = Integer.MAX_VALUE;

      for (DyeColor color : DyeColor.values()) {
         int dyeRgb = color.getTextureDiffuseColor();
         int distance = colorDistance(rgb, dyeRgb);
         if (distance < nearestDistance) {
            nearest = color;
            nearestDistance = distance;
         }
      }

      return nearest;
   }

   private static int colorDistance(int first, int second) {
      int red = red(first) - red(second);
      int green = green(first) - green(second);
      int blue = blue(first) - blue(second);
      return red * red + green * green + blue * blue;
   }

   private static int red(int rgb) {
      return rgb >> 16 & 255;
   }

   private static int green(int rgb) {
      return rgb >> 8 & 255;
   }

   private static int blue(int rgb) {
      return rgb & 255;
   }

   public boolean overrideStackedOnOther(ItemStack bundleStack, Slot slot, ClickAction action, Player player) {
      if (action != ClickAction.SECONDARY || !isEnabled()) {
         return false;
      }

      ItemStack slotStack = slot.getItem();
      if (slotStack.isEmpty()) {
         ItemStack removedStack = removeFirstStack(bundleStack);
         if (removedStack.isEmpty()) {
            return false;
         }

         int offered = removedStack.getCount();
         ItemStack rest = slot.safeInsert(removedStack);
         int left = rest.getCount();
         if (left > 0) {
            addStack(bundleStack, rest);
         }
         if (left == offered) {
            return false;
         }

         playRemoveOneSound(player);
         return true;
      }

      // Work out how much fits on a copy, then take it through the slot, so that
      // crafting, trading and other output slots charge their price.
      int fits = addFromSource(bundleStack.copy(), slotStack);
      if (fits <= 0) {
         return false;
      }

      ItemStack taken = slot.safeTake(slotStack.getCount(), fits, player);
      if (taken.isEmpty()) {
         return false;
      }

      addFromSource(bundleStack, taken);
      playInsertSound(player);
      return true;
   }

   public boolean overrideOtherStackedOnMe(ItemStack bundleStack, ItemStack carriedStack, Slot slot, ClickAction action, Player player, SlotAccess access) {
      if (action != ClickAction.SECONDARY || !slot.allowModification(player)) {
         return false;
      } else if (!isEnabled()) {
         return false;
      } else if (carriedStack.isEmpty()) {
         ItemStack removedStack = removeFirstStack(bundleStack);
         if (removedStack.isEmpty()) {
            return false;
         } else if (!access.set(removedStack)) {
            addStack(bundleStack, removedStack);
            return false;
         } else {
            playRemoveOneSound(player);
            return true;
         }
      } else {
         int movedCount = addFromSource(bundleStack, carriedStack);
         if (movedCount <= 0) {
            return false;
         } else {
            ItemStack newCarriedStack = carriedStack.copy();
            newCarriedStack.shrink(movedCount);
            access.set(newCarriedStack);
            playInsertSound(player);
            return true;
         }
      }
   }

   @Override
   public InteractionResult use(Level level, Player player, InteractionHand hand) {
      ItemStack bundleStack = player.getItemInHand(hand);
      if (!isEnabled()) {
         return InteractionResult.FAIL;
      } else if (level.isClientSide()) {
         return InteractionResult.SUCCESS;
      } else {
         ItemStack removedStack = removeFirstStack(bundleStack);
         if (removedStack.isEmpty()) {
            return InteractionResult.FAIL;
         } else {
            boolean addedToInventory = player.getInventory().add(removedStack);
            if (!addedToInventory) {
               net.minecraft.world.Containers.dropItemStack(player.level(), player.getX(), player.getY(), player.getZ(), removedStack);
            }

            playRemoveOneSound(player);
            return InteractionResult.SUCCESS;
         }
      }
   }

   public static int getSelectedIndex(ItemStack stack) {
      CompoundTag tag = StackData.get(stack);
      return !tag.contains("SelectedIndex") ? -1 : tag.getIntOr("SelectedIndex", -1);
   }

   private static int addFromSource(ItemStack bundleStack, ItemStack sourceStack) {
      if (!canStore(sourceStack)) {
         return 0;
      } else {
         List<ItemStack> storedItems = loadItems(bundleStack);
         int remainingWeight = getCapacity() - getContentWeight(storedItems);
         int itemWeight = getItemWeight(sourceStack);
         if (itemWeight <= 0) {
            return 0;
         } else {
            int movableCount = Math.min(sourceStack.getCount(), remainingWeight / itemWeight);
            if (movableCount <= 0) {
               return 0;
            } else {
               int leftCount = movableCount;

               for (ItemStack storedStack : storedItems) {
                  if (ItemStack.isSameItemSameComponents(storedStack, sourceStack)) {
                     int freeSpace = storedStack.getMaxStackSize() - storedStack.getCount();
                     if (freeSpace > 0) {
                        int moved = Math.min(leftCount, freeSpace);
                        storedStack.grow(moved);
                        leftCount -= moved;
                        if (leftCount <= 0) {
                           break;
                        }
                     }
                  }
               }

               while (leftCount > 0) {
                  int partCount = Math.min(leftCount, sourceStack.getMaxStackSize());
                  ItemStack newStack = sourceStack.copy();
                  newStack.setCount(partCount);
                  storedItems.add(0, newStack);
                  leftCount -= partCount;
               }

               saveItems(bundleStack, storedItems);
               return movableCount;
            }
         }
      }
   }

   private static void addStack(ItemStack bundleStack, ItemStack stackToAddBack) {
      if (!stackToAddBack.isEmpty()) {
         List<ItemStack> storedItems = loadItems(bundleStack);
         storedItems.add(0, stackToAddBack.copy());
         saveItems(bundleStack, storedItems);
      }
   }

   private static ItemStack removeFirstStack(ItemStack bundleStack) {
      List<ItemStack> storedItems = loadItems(bundleStack);
      if (storedItems.isEmpty()) {
         return ItemStack.EMPTY;
      } else {
         int selectedIndex = getSelectedIndex(bundleStack);
         if (selectedIndex < 0 || selectedIndex >= storedItems.size()) {
            selectedIndex = 0;
         }

         ItemStack removedStack = storedItems.remove(selectedIndex);
         if (storedItems.isEmpty()) {
            setSelectedIndex(bundleStack, -1);
         } else {
            setSelectedIndex(bundleStack, Math.min(selectedIndex, storedItems.size() - 1));
         }

         saveItems(bundleStack, storedItems);
         return removedStack;
      }
   }

   public static void moveSelectedItemToFront(ItemStack bundleStack, int index) {
      List<ItemStack> storedItems = loadItems(bundleStack);
      if (storedItems.isEmpty()) {
         setSelectedIndex(bundleStack, -1);
      } else if (index >= 0 && index < storedItems.size()) {
         if (index != 0) {
            ItemStack selectedStack = storedItems.remove(index);
            storedItems.add(0, selectedStack);
            saveItems(bundleStack, storedItems);
         }

         setSelectedIndex(bundleStack, 0);
      }
   }

   /** Identical items shown as one entry with a count. Display only: stored stacks keep their size limit. */
   private static List<ItemStack> groupIdentical(List<ItemStack> items) {
      List<ItemStack> grouped = new ArrayList<>();
      for (ItemStack stack : items) {
         int left = stack.getCount();
         for (ItemStack entry : grouped) {
            if (left > 0 && entry.getCount() < 99 && ItemStack.isSameItemSameComponents(entry, stack)) {
               int moved = Math.min(left, 99 - entry.getCount());
               entry.grow(moved);
               left -= moved;
            }
         }
         if (left > 0) {
            ItemStack entry = stack.copy();
            entry.setCount(left);
            grouped.add(entry);
         }
      }
      return grouped;
   }

   /** Scrolling moves on to the next kind of item, not to the next identical copy. */
   private static List<ItemStack> rotateGroups(List<ItemStack> items, int direction) {
      List<List<ItemStack>> groups = new ArrayList<>();
      for (ItemStack stack : items) {
         List<ItemStack> target = null;
         for (List<ItemStack> group : groups) {
            if (ItemStack.isSameItemSameComponents(group.get(0), stack)) {
               target = group;
               break;
            }
         }
         if (target == null) {
            target = new ArrayList<>();
            groups.add(target);
         }
         target.add(stack);
      }

      Collections.rotate(groups, direction > 0 ? -1 : 1);
      List<ItemStack> result = new ArrayList<>();
      groups.forEach(result::addAll);
      return result;
   }

   public static void rotateBundleContents(ItemStack bundleStack, int direction) {
      List<ItemStack> storedItems = loadItems(bundleStack);
      if (storedItems.isEmpty()) {
         setSelectedIndex(bundleStack, -1);
      } else {
         if (storedItems.size() > 1 && direction != 0) {
            storedItems = rotateGroups(storedItems, direction);
            saveItems(bundleStack, storedItems);
         }

         setSelectedIndex(bundleStack, 0);
      }
   }

   private static boolean canStore(ItemStack candidateStack) {
      if (candidateStack.isEmpty()) {
         return false;
      } else if (isBagLikeItem(candidateStack)) {
         return false;
      } else {
         return switch (Config.advancedBundleMode) {
            case VANILLA_UNSTACKABLES -> canStoreInVanillaUnstackablesMode(candidateStack);
            case DEFAULT -> candidateStack.getItem().canFitInsideContainerItems() && candidateStack.getCapability(Capabilities.Item.ITEM, ItemAccess.forStack(candidateStack)) == null;
         };
      }
   }

   private static boolean canStoreInVanillaUnstackablesMode(ItemStack candidateStack) {
      if (!candidateStack.getItem().canFitInsideContainerItems()) {
         return false;
      } else if (candidateStack.getMaxStackSize() > 1) {
         return true;
      } else {
         Identifier itemId = BuiltInRegistries.ITEM.getKey(candidateStack.getItem());
         return itemId != null && "minecraft".equals(itemId.getNamespace());
      }
   }

   private static boolean isBagLikeItem(ItemStack candidateStack) {
      Item item = candidateStack.getItem();
      if (!(item instanceof BundleItem) && !(item instanceof AdvancedBundleItem)) {
         Identifier itemId = BuiltInRegistries.ITEM.getKey(item);
         if (itemId == null) {
            return false;
         } else {
            String path = itemId.getPath();
            return containsNamePart(path, "bag")
               || containsNamePart(path, "bundle")
               || containsNamePart(path, "pouch")
               || containsNamePart(path, "backpack")
               || containsNamePart(path, "satchel");
         }
      } else {
         return true;
      }
   }

   private static boolean containsNamePart(String path, String part) {
      return path.equals(part) || path.startsWith(part + "_") || path.endsWith("_" + part) || path.contains("_" + part + "_");
   }

   private static int getContentWeight(ItemStack bundleStack) {
      return getContentWeight(loadItems(bundleStack));
   }

   private static int getContentWeight(List<ItemStack> storedItems) {
      int totalWeight = 0;

      for (ItemStack storedStack : storedItems) {
         totalWeight += getItemWeight(storedStack) * storedStack.getCount();
      }

      return totalWeight;
   }

   private static int getItemWeight(ItemStack stack) {
      if (stack.isEmpty()) {
         return 0;
      } else {
         int maxStackSize = stack.getMaxStackSize();
         return maxStackSize <= 1 ? 1 : 1;
      }
   }

   private static int getCapacity() {
      return Config.advancedBundleCapacity;
   }

   private static boolean isEnabled() {
      return Config.advancedBundleEnabled;
   }

   private static List<ItemStack> loadItems(ItemStack bundleStack) {
      return ((BundleContents)bundleStack.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY))
         .items()
         .stream()
         .map(ItemStackTemplate::create)
         .collect(Collectors.toCollection(ArrayList::new));
   }

   private static void saveItems(ItemStack bundleStack, List<ItemStack> storedItems) {
      if (storedItems.isEmpty()) {
         bundleStack.remove(DataComponents.BUNDLE_CONTENTS);
      } else {
         bundleStack.set(DataComponents.BUNDLE_CONTENTS, new BundleContents(storedItems.stream().map(ItemStackTemplate::fromNonEmptyStack).toList()));
      }
   }

   private static void playInsertSound(Player player) {
      player.level()
         .playSound(
            null,
            player.getX(),
            player.getY(),
            player.getZ(),
            SoundEvents.BUNDLE_INSERT,
            SoundSource.PLAYERS,
            0.8F,
            0.8F + player.level().getRandom().nextFloat() * 0.4F
         );
   }

   private static void playRemoveOneSound(Player player) {
      player.level()
         .playSound(
            null,
            player.getX(),
            player.getY(),
            player.getZ(),
            SoundEvents.BUNDLE_REMOVE_ONE,
            SoundSource.PLAYERS,
            0.8F,
            0.8F + player.level().getRandom().nextFloat() * 0.4F
         );
   }
}
