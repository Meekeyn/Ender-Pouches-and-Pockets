package org.meekeyn.hoppevoid.Item;

import java.util.function.BooleanSupplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

public class ConfigurableBlockItem extends BlockItem {
   private final BooleanSupplier enabledSupplier;

   public ConfigurableBlockItem(Block block, Properties properties, BooleanSupplier enabledSupplier) {
      super(block, properties);
      this.enabledSupplier = enabledSupplier;
   }

   public InteractionResult place(BlockPlaceContext context) {
      if (!this.enabledSupplier.getAsBoolean()) {
         if (!context.getLevel().isClientSide() && context.getPlayer() != null) {
            context.getPlayer().sendSystemMessage(Component.translatable("message.ender_logistics_network.item_disabled"));
         }

         return InteractionResult.FAIL;
      } else {
         return super.place(context);
      }
   }
}
