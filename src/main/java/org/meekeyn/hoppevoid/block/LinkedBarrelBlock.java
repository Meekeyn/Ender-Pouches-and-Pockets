package org.meekeyn.hoppevoid.block;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import org.meekeyn.hoppevoid.Item.EnderPouchItem;
import org.meekeyn.hoppevoid.block.entity.LinkedBarrelBlockEntity;
import org.meekeyn.hoppevoid.network.ContainerChannelIdPacket;
import org.meekeyn.hoppevoid.network.ModNetwork;

public class LinkedBarrelBlock extends BaseEntityBlock implements EntityBlock {
   public static final MapCodec<LinkedBarrelBlock> CODEC = simpleCodec(LinkedBarrelBlock::new);
   public static final BooleanProperty OPEN = BooleanProperty.create("open");
   public static final DirectionProperty FACING = BlockStateProperties.FACING;

   public LinkedBarrelBlock(Properties properties) {
      super(properties);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(OPEN, false)).setValue(FACING, Direction.UP));
   }

   protected MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Nullable
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new LinkedBarrelBlockEntity(pos, state);
   }

   protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      if (level.isClientSide) {
         return InteractionResult.SUCCESS;
      } else {
         if (level.getBlockEntity(pos) instanceof LinkedBarrelBlockEntity linkedBarrel && player instanceof ServerPlayer serverPlayer) {
            String shortId = EnderPouchItem.getShortChannelId(linkedBarrel.getChannelId());
            if (!shortId.isEmpty()) {
               ModNetwork.sendToPlayer(serverPlayer, new ContainerChannelIdPacket(shortId, false, 5));
            }

            serverPlayer.openMenu(linkedBarrel);
            return InteractionResult.CONSUME;
         }

         return InteractionResult.PASS;
      }
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())) {
         if (level.getBlockEntity(pos) instanceof LinkedBarrelBlockEntity linkedBarrel) {
            linkedBarrel.dropEmbeddedPouchAndBarrel(level, pos);
         }

         super.onRemove(state, level, pos, newState, isMoving);
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{OPEN, FACING});
   }
}
