package org.meekeyn.hoppevoid.client;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;
import org.jspecify.annotations.Nullable;
import org.meekeyn.hoppevoid.Item.AdvancedBundleItem;
import org.meekeyn.hoppevoid.Item.EnderPouchItem;

/** Item model properties replacing the old ItemProperties.register(...) overrides. */
@EventBusSubscriber(modid = "ender_logistics_network", value = {Dist.CLIENT})
public final class ModItemProperties {
   private ModItemProperties() {
   }

   @SubscribeEvent
   public static void register(RegisterRangeSelectItemModelPropertyEvent event) {
      event.register(Identifier.fromNamespaceAndPath("ender_logistics_network", "pouch_mode"), PouchMode.MAP_CODEC);
      event.register(Identifier.fromNamespaceAndPath("ender_logistics_network", "bundle_color"), BundleColor.MAP_CODEC);
   }

   /** 0 = plain ender pouch, 1 = bound to a channel, 2 = linked to an ender hopper. */
   public record PouchMode() implements RangeSelectItemModelProperty {
      public static final MapCodec<PouchMode> MAP_CODEC = MapCodec.unit(new PouchMode());

      @Override
      public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
         if (EnderPouchItem.isLinkedToHopper(stack)) {
            return 2.0F;
         }

         return EnderPouchItem.hasChannel(stack) ? 1.0F : 0.0F;
      }

      @Override
      public MapCodec<PouchMode> type() {
         return MAP_CODEC;
      }
   }

   /** 0 = undyed, 1..16 = nearest dye colour + 1. */
   public record BundleColor() implements RangeSelectItemModelProperty {
      public static final MapCodec<BundleColor> MAP_CODEC = MapCodec.unit(new BundleColor());

      @Override
      public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
         return stack.has(DataComponents.DYED_COLOR) ? AdvancedBundleItem.getDisplayColorId(stack) : 0.0F;
      }

      @Override
      public MapCodec<BundleColor> type() {
         return MAP_CODEC;
      }
   }
}
