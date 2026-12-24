package org.meekeyn.hoppevoid.Item;

import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.meekeyn.hoppevoid.Config;
import org.meekeyn.hoppevoid.block.LinkedBarrelBlock;
import org.meekeyn.hoppevoid.block.ModBlocks;
import org.meekeyn.hoppevoid.block.entity.EnderHopperBlockEntity;
import org.meekeyn.hoppevoid.block.entity.LinkedBarrelBlockEntity;
import org.meekeyn.hoppevoid.menu.EnderChestPouchMenu;
import org.meekeyn.hoppevoid.network.ContainerChannelIdPacket;
import org.meekeyn.hoppevoid.network.ModNetwork;
import org.meekeyn.hoppevoid.storage.ChannelContainer;
import org.meekeyn.hoppevoid.storage.ModStorage;
import org.meekeyn.hoppevoid.util.StackData;

public class EnderPouchItem extends Item {
   public static final String NBT_LINKED_TO_HOPPER = "linked_to_hopper";
   public static final String NBT_CHANNEL_ID = "channel_id";

   public EnderPouchItem(Properties properties) {
      super(properties);
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
         String channelId = getChannelId(stack);
         if (channelId != null && !channelId.isEmpty()) {
            if (!ModStorage.exists(serverPlayer.serverLevel(), channelId)) {
               clearChannel(stack);
               setModeToEnder(stack);
               player.sendSystemMessage(Component.translatable("message.ender_logistics_network.channel_lost_resetting_pouch"));
               openEnderChestIfEnabled(serverPlayer);
               return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
            }

            ChannelContainer container = ModStorage.getChannelStorage(serverPlayer.serverLevel(), channelId);
            if (container == null) {
               clearChannel(stack);
               setModeToEnder(stack);
               player.sendSystemMessage(Component.translatable("message.ender_logistics_network.channel_lost_resetting_pouch"));
               openEnderChestIfEnabled(serverPlayer);
               return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
            }

            String shortId = getShortChannelId(channelId);
            ModNetwork.sendToPlayer(serverPlayer, new ContainerChannelIdPacket(shortId, true, 20));
            serverPlayer.openMenu(
               new SimpleMenuProvider(
                  (id, playerInv, p) -> new ChestMenu(MenuType.GENERIC_9x1, id, playerInv, container, 1),
                  Component.translatable("item.ender_logistics_network.ender_pouch")
               )
            );
         } else if (Config.enderPouchChestEnabled) {
            openEnderChest(serverPlayer);
         } else {
            player.sendSystemMessage(Component.translatable("message.ender_logistics_network.ender_pouch_chest_disabled"));
         }
      }

      return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
   }

   public InteractionResult useOn(UseOnContext context) {
      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      Player player = context.getPlayer();
      ItemStack stack = context.getItemInHand();
      if (player == null) {
         return super.useOn(context);
      } else if (!player.isCrouching()) {
         return super.useOn(context);
      } else {
         BlockEntity be = level.getBlockEntity(pos);
         BlockState state = level.getBlockState(pos);
         if (state.is(Blocks.BARREL) && be instanceof BarrelBlockEntity barrelBlockEntity) {
            if (Config.linkedBarrelEnabled && Config.enderHopperFunctionEnabled) {
               String pouchChannelId = getChannelId(stack);
               boolean isPouchLinkedToHopper = isLinkedToHopper(stack);
               if (pouchChannelId != null && !pouchChannelId.isEmpty()) {
                  if (!isPouchLinkedToHopper) {
                     if (!level.isClientSide) {
                        player.sendSystemMessage(Component.translatable("message.ender_logistics_network.station_pouch_cannot_bind_barrel"));
                     }

                     return InteractionResult.sidedSuccess(level.isClientSide);
                  } else if (level.isClientSide) {
                     return InteractionResult.sidedSuccess(true);
                  } else {
                     boolean isEmpty = true;

                     for (int i = 0; i < barrelBlockEntity.getContainerSize(); i++) {
                        if (!barrelBlockEntity.getItem(i).isEmpty()) {
                           isEmpty = false;
                           break;
                        }
                     }

                     if (!isEmpty) {
                        player.sendSystemMessage(Component.translatable("message.ender_logistics_network.barrel_must_be_empty"));
                        return InteractionResult.sidedSuccess(false);
                     } else {
                        Direction barrelFacing = (Direction)state.getValue(BarrelBlock.FACING);
                        BlockState linkedState = (BlockState)((Block)ModBlocks.LINKED_BARREL.get())
                           .defaultBlockState()
                           .setValue(LinkedBarrelBlock.FACING, barrelFacing);
                        level.setBlock(pos, linkedState, 3);
                        if (level.getBlockEntity(pos) instanceof LinkedBarrelBlockEntity linkedBarrel) {
                           linkedBarrel.setChannelId(pouchChannelId);
                        }

                        player.setItemInHand(context.getHand(), ItemStack.EMPTY);
                        player.sendSystemMessage(Component.translatable("message.ender_logistics_network.barrel_linked_to_hopper_channel"));
                        return InteractionResult.sidedSuccess(false);
                     }
                  }
               } else {
                  if (!level.isClientSide) {
                     player.sendSystemMessage(Component.translatable("message.ender_logistics_network.only_hopper_linked_pouch_can_bind_barrel"));
                  }

                  return InteractionResult.sidedSuccess(level.isClientSide);
               }
            } else {
               if (!level.isClientSide) {
                  player.sendSystemMessage(Component.translatable("message.ender_logistics_network.hopper_linking_disabled"));
               }

               return InteractionResult.sidedSuccess(level.isClientSide);
            }
         } else if (be instanceof EnderHopperBlockEntity enderHopper) {
            if (!Config.enderHopperFunctionEnabled) {
               if (!level.isClientSide) {
                  player.sendSystemMessage(Component.translatable("message.ender_logistics_network.ender_hopper_function_disabled"));
               }

               return InteractionResult.sidedSuccess(level.isClientSide);
            } else if (level.isClientSide) {
               return InteractionResult.sidedSuccess(true);
            } else if (level instanceof ServerLevel serverLevel) {
               String pouchChannelId = getChannelId(stack);
               String hopperChannelId = enderHopper.getChannelId();
               boolean isPouchLinkedToHopper = isLinkedToHopper(stack);
               if (pouchChannelId != null && !pouchChannelId.isEmpty() && !isPouchLinkedToHopper) {
                  player.sendSystemMessage(Component.translatable("message.ender_logistics_network.cannot_link_station_pouch_to_hopper"));
                  return InteractionResult.CONSUME;
               } else if (hopperChannelId != null && !hopperChannelId.isEmpty()) {
                  // Only ONE pouch may be bound to a hopper via right-click.
                  // Extra copies of that pouch must be made at the Binder Station.
                  if (hopperChannelId.equals(pouchChannelId)) {
                     player.sendSystemMessage(Component.translatable("message.ender_logistics_network.pouch_already_linked_to_this_hopper"));
                  } else {
                     player.sendSystemMessage(Component.translatable("message.ender_logistics_network.hopper_already_has_pouch"));
                  }

                  return InteractionResult.CONSUME;
               } else {
                  String newId = UUID.randomUUID().toString();
                  setChannelId(stack, newId);
                  setLinkedToHopper(stack, true);
                  enderHopper.setChannelId(newId);
                  ModStorage.getOrCreateChannelStorage(serverLevel, newId);
                  player.sendSystemMessage(Component.translatable("message.ender_logistics_network.created_new_channel_and_linked_both"));
                  return InteractionResult.CONSUME;
               }
            } else {
               return InteractionResult.FAIL;
            }
         } else {
            return super.useOn(context);
         }
      }
   }

   public static boolean isLinkedToHopper(ItemStack stack) {
      return !(stack.getItem() instanceof EnderPouchItem) ? false : StackData.get(stack).getBoolean("linked_to_hopper");
   }

   public static void setLinkedToHopper(ItemStack stack, boolean linked) {
      if (stack.getItem() instanceof EnderPouchItem) {
         if (linked) {
            StackData.update(stack, tag -> tag.putBoolean("linked_to_hopper", true));
         } else {
            StackData.remove(stack, "linked_to_hopper");
         }
      }
   }

   private static void openEnderChest(ServerPlayer serverPlayer) {
      ModNetwork.sendToPlayer(serverPlayer, new ContainerChannelIdPacket("", true, 34, true, EnderChestPouchMenu.loadSavedLock(serverPlayer)));
      serverPlayer.openMenu(
         new SimpleMenuProvider(
            (id, playerInv, p) -> new EnderChestPouchMenu(id, playerInv, serverPlayer.getEnderChestInventory(), EnderChestPouchMenu.loadSavedLock(serverPlayer)),
            Component.translatable("container.enderchest")
         )
      );
   }

   private static void openEnderChestIfEnabled(ServerPlayer serverPlayer) {
      if (Config.enderPouchChestEnabled) {
         openEnderChest(serverPlayer);
      } else {
         serverPlayer.sendSystemMessage(Component.translatable("message.ender_logistics_network.ender_pouch_chest_disabled"));
      }
   }

   public static boolean hasChannel(ItemStack stack) {
      return !(stack.getItem() instanceof EnderPouchItem) ? false : StackData.contains(stack, "channel_id");
   }

   @Nullable
   public static String getChannelId(ItemStack stack) {
      return !hasChannel(stack) ? null : StackData.get(stack).getString("channel_id");
   }

   public static String getShortChannelId(ItemStack stack) {
      return getShortChannelId(getChannelId(stack));
   }

   public static String getShortChannelId(@Nullable String channelId) {
      if (channelId != null && !channelId.isEmpty()) {
         String normalized = channelId.replace("-", "");
         return normalized.length() > 6 ? normalized.substring(0, 6) : normalized;
      } else {
         return "";
      }
   }

   public static void setChannelId(ItemStack stack, @Nullable String channelId) {
      if (stack.getItem() instanceof EnderPouchItem) {
         if (channelId != null) {
            StackData.update(stack, tag -> tag.putString("channel_id", channelId));
         } else {
            StackData.remove(stack, "channel_id");
         }
      }
   }

   public static String ensureChannelId(ItemStack stack, Level level) {
      String id = getChannelId(stack);
      if (id != null && !id.isEmpty()) {
         return id;
      } else {
         String newId = UUID.randomUUID().toString();
         setChannelId(stack, newId);
         if (!level.isClientSide && !level.isClientSide && level instanceof ServerLevel serverLevel) {
            ModStorage.getOrCreateChannelStorage(serverLevel, newId);
         }

         return newId;
      }
   }

   public static void clearChannel(ItemStack stack) {
      setChannelId(stack, null);
      setLinkedToHopper(stack, false);
   }

   public static void setModeToEnder(ItemStack stack) {
      setChannelId(stack, null);
      setLinkedToHopper(stack, false);
   }

   public static String getOrCreateChannelId(ItemStack stack) {
      if (!(stack.getItem() instanceof EnderPouchItem)) {
         throw new IllegalArgumentException("Item is not EnderPouchItem");
      } else if (hasChannel(stack)) {
         return getChannelId(stack);
      } else {
         String newId = UUID.randomUUID().toString();
         setChannelId(stack, newId);
         return newId;
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
      String channelId = getChannelId(stack);
      if (channelId != null && !channelId.isEmpty()) {
         String shortId = getShortChannelId(channelId);
         tooltipComponents.add(Component.literal("ID: " + shortId).withStyle(ChatFormatting.GRAY));
      }

      super.appendHoverText(stack, context, tooltipComponents, isAdvanced);
   }
}
