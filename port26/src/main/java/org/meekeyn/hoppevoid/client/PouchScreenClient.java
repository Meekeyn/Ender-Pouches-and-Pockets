package org.meekeyn.hoppevoid.client;

import org.meekeyn.hoppevoid.compat.ScreenCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent.Init.Post;
import org.meekeyn.hoppevoid.client.screen.PouchDepositLockButton;
import org.meekeyn.hoppevoid.network.ModNetwork;
import org.meekeyn.hoppevoid.network.SetEnderChestPouchLockPacket;

@EventBusSubscriber(
   modid = "ender_logistics_network",
   value = {Dist.CLIENT}
)
public class PouchScreenClient {
   private static final int CHANNEL_ID_COLOR = 8421504;

   @SubscribeEvent
   public static void onInitScreen(Post event) {
      if (event.getScreen() instanceof AbstractContainerScreen<?> containerScreen) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null) {
            if (ContainerChannelIdClient.hasPendingShortId()) {
               ContainerChannelIdClient.attachTo(containerScreen);
            }

            if (ContainerChannelIdClient.shouldShowBackButton(containerScreen)) {
               int btnX = containerScreen.getLeftPos() + containerScreen.getImageWidth() - 19;
               int btnY = containerScreen.getTopPos() + 4;
               Button backButton = Button.builder(Component.literal("<"), b -> {
                  if (mc.player != null) {
                     ScreenCompat.setScreen(mc, new InventoryScreen(mc.player));
                  }
               }).bounds(btnX, btnY, 12, 12).build();
               event.addListener(backButton);
            }

            if (ContainerChannelIdClient.shouldShowPouchDepositLockButton(containerScreen)) {
               int btnX = containerScreen.getLeftPos() + containerScreen.getImageWidth() - 33;
               int btnY = containerScreen.getTopPos() + 4;
               PouchDepositLockButton lockButton = new PouchDepositLockButton(
                  btnX,
                  btnY,
                  12,
                  12,
                  ContainerChannelIdClient.isPouchDepositLocked(containerScreen),
                  b -> {
                     if (b instanceof PouchDepositLockButton pouchButton) {
                        ContainerChannelIdClient.setPouchDepositLocked(containerScreen, pouchButton.isLocked());
                        ModNetwork.sendToServer(new SetEnderChestPouchLockPacket(containerScreen.getMenu().containerId, pouchButton.isLocked()));
                     }
                  }
               );
               event.addListener(lockButton);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onRenderScreen(net.neoforged.neoforge.client.event.ScreenEvent.Render.Post event) {
      if (event.getScreen() instanceof AbstractContainerScreen<?> containerScreen) {
         String shortId = ContainerChannelIdClient.getActiveShortId(containerScreen);
         if (!shortId.isEmpty()) {
            Minecraft mc = Minecraft.getInstance();
            String text = "ID: " + shortId;
            int x = containerScreen.getLeftPos()
               + containerScreen.getImageWidth()
               - ContainerChannelIdClient.getActiveRightPadding(containerScreen)
               - mc.font.width(text);
            int y = containerScreen.getTopPos() + 5;
            GuiGraphicsExtractor guiGraphics = event.getGuiGraphics();
            guiGraphics.text(mc.font, text, x, y, 0xFF808080, false);
         }
      }
   }
}
