package org.meekeyn.hoppevoid.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent.Init.Post;
import org.meekeyn.hoppevoid.client.screen.PouchButton;
import org.meekeyn.hoppevoid.compat.CuriosClientHelper;
import org.meekeyn.hoppevoid.compat.CuriosHelper;
import org.meekeyn.hoppevoid.network.ModNetwork;

@EventBusSubscriber(
   modid = "ender_logistics_network",
   value = {Dist.CLIENT}
)
public class PouchButtonClient {
   @SubscribeEvent
   public static void onInitScreen(Post event) {
      if (event.getScreen() instanceof InventoryScreen invScreen) {
         if (CuriosHelper.isCuriosLoaded()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null) {
               ItemStack pouchStack = CuriosClientHelper.getEquippedPouch(mc.player);
               if (!pouchStack.isEmpty()) {
                  int btnX = invScreen.getLeftPos() + 149;
                  int btnY = invScreen.getTopPos() + 61;
                  event.addListener(new PouchButton(btnX, btnY, 18, 18, pouchStack, btn -> ModNetwork.sendOpenPouchToServer()));
               }
            }
         }
      }
   }
}
