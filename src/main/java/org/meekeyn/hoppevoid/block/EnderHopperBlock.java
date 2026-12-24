package org.meekeyn.hoppevoid.block;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import org.meekeyn.hoppevoid.block.entity.EnderHopperBlockEntity;
import org.meekeyn.hoppevoid.block.entity.ModBlockEntities;
import org.meekeyn.hoppevoid.storage.ModStorage;

public class EnderHopperBlock extends HopperBlock {
   public EnderHopperBlock(Properties properties) {
      super(properties);
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new EnderHopperBlockEntity(pos, state);
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
      return level.isClientSide || blockEntityType != ModBlockEntities.ENDER_HOPPER_BE.get()
         ? null
         : (tickerLevel, tickerPos, tickerState, blockEntity) -> EnderHopperBlockEntity.pushItemsTick(
            tickerLevel, tickerPos, tickerState, (EnderHopperBlockEntity)blockEntity
         );
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())) {
         if (level.getBlockEntity(pos) instanceof EnderHopperBlockEntity enderHopper) {
            String channelId = enderHopper.getChannelId();
            if (channelId != null && !level.isClientSide && level instanceof ServerLevel serverLevel) {
               Container storage = ModStorage.getStorageIfExists(serverLevel, channelId);
               if (storage != null) {
                  Containers.dropContents(level, pos, storage);
                  storage.clearContent();
               }

               ModStorage.removeStorage(serverLevel, channelId);
            }
         }

         super.onRemove(state, level, pos, newState, isMoving);
      }
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS;
      } else if (level.getBlockEntity(pos) instanceof EnderHopperBlockEntity enderHopper) {
         if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(enderHopper, buf -> {
               buf.writeVarInt(enderHopper.getContainerSize());
               buf.writeUtf(enderHopper.getShortChannelId(), 6);
               buf.writeVarInt(enderHopper.getContainerSize());
            });
            return InteractionResult.CONSUME;
         } else {
            return super.useWithoutItem(state, level, pos, player, hit);
         }
      } else {
         return super.useWithoutItem(state, level, pos, player, hit);
      }
   }
}
