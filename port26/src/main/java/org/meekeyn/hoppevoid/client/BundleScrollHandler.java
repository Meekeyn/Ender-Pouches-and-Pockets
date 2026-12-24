package org.meekeyn.hoppevoid.client;

import org.meekeyn.hoppevoid.compat.ScreenCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent.MouseScrolled.Pre;
import org.meekeyn.hoppevoid.Item.AdvancedBundleItem;
import org.meekeyn.hoppevoid.network.BundleScrollPacket;
import org.meekeyn.hoppevoid.network.ModNetwork;

@EventBusSubscriber(
   modid = "ender_logistics_network",
   value = {Dist.CLIENT}
)
public class BundleScrollHandler {
   @SubscribeEvent
   public static void onMouseScroll(Pre event) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (player != null && !player.isSpectator()) {
         if (ScreenCompat.currentScreen(mc) instanceof AbstractContainerScreen<?> screen) {
            Slot hoveredSlot = screen.getHoveredSlot();
            if (hoveredSlot != null && hoveredSlot.hasItem()) {
               ItemStack bundleStack = hoveredSlot.getItem();
               if (bundleStack.getItem() instanceof AdvancedBundleItem) {
                  if (!AdvancedBundleItem.getBundleContents(bundleStack).isEmpty()) {
                     double scrollDelta = event.getScrollDeltaY();
                     if (scrollDelta != 0.0) {
                        int direction = scrollDelta > 0.0 ? 1 : -1;
                        AdvancedBundleItem.rotateBundleContents(bundleStack, direction);
                        // the creative inventory has its own slot numbers, and syncs changes itself
                        if (screen instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen) {
                            Minecraft.getInstance().player.inventoryMenu.broadcastChanges();
                        } else {
                            ModNetwork.sendToServer(new BundleScrollPacket(hoveredSlot.index, direction));
                        }
                        player.playSound((SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), 0.3F, 1.5F);
                        event.setCanceled(true);
                     }
                  }
               }
            }
         }
      }
   }
}
