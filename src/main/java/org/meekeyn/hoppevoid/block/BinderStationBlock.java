package org.meekeyn.hoppevoid.block;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import org.meekeyn.hoppevoid.block.entity.BinderStationBlockEntity;
import org.meekeyn.hoppevoid.block.entity.ModBlockEntities;

public class BinderStationBlock extends Block implements EntityBlock {
   public BinderStationBlock(Properties properties) {
      super(properties);
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new BinderStationBlockEntity(pos, state);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS;
      } else {
         if (level.getBlockEntity(pos) instanceof BinderStationBlockEntity binder) {
            ((ServerPlayer)player).openMenu(binder, buf -> {
               buf.writeBoolean(true);
               buf.writeBlockPos(pos);
            });
         }

         return InteractionResult.CONSUME;
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())) {
         if (level.getBlockEntity(pos) instanceof BinderStationBlockEntity station) {
            station.dropContents(level, pos);
         }

         super.onRemove(state, level, pos, newState, isMoving);
      }
   }

   @Nullable
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
      return level.isClientSide || blockEntityType != ModBlockEntities.BINDER_STATION_BE.get()
         ? null
         : (tickerLevel, tickerPos, tickerState, blockEntity) -> BinderStationBlockEntity.tick(
            tickerLevel, tickerPos, tickerState, (BinderStationBlockEntity)blockEntity
         );
   }
}
