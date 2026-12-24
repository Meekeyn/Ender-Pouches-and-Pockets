package org.meekeyn.hoppevoid.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.meekeyn.hoppevoid.menu.EnderHopperMenu;

public class EnderHopperScreen extends AbstractContainerScreen<EnderHopperMenu> {
   private static final ResourceLocation CONTAINER_LOCATION = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/gui/container/generic_54.png");
   private static final int ROWS = 1;

   public EnderHopperScreen(EnderHopperMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      this.imageHeight = 132;
      this.inventoryLabelY = this.imageHeight - 94;
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
      super.render(guiGraphics, mouseX, mouseY, partialTick);
      this.renderTooltip(guiGraphics, mouseX, mouseY);
   }

   protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
      super.renderLabels(guiGraphics, mouseX, mouseY);
      if (((EnderHopperMenu)this.menu).shortChannelId != null && !((EnderHopperMenu)this.menu).shortChannelId.isEmpty()) {
         String text = "ID: " + ((EnderHopperMenu)this.menu).shortChannelId;
         int x = this.imageWidth - 5 - this.font.width(text);
         int y = 5;
         guiGraphics.drawString(this.font, text, x, y, 8421504, false);
      }
   }

   protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
      int left = (this.width - this.imageWidth) / 2;
      int top = (this.height - this.imageHeight) / 2;
      guiGraphics.blit(CONTAINER_LOCATION, left, top, 0, 0, this.imageWidth, 35);
      guiGraphics.blit(CONTAINER_LOCATION, left, top + 18 + 17, 0, 126, this.imageWidth, 96);
   }
}
