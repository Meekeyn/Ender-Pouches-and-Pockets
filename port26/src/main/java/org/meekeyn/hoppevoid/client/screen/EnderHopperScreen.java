package org.meekeyn.hoppevoid.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.meekeyn.hoppevoid.menu.EnderHopperMenu;

public class EnderHopperScreen extends AbstractContainerScreen<EnderHopperMenu> {
   private static final Identifier CONTAINER_LOCATION = Identifier.fromNamespaceAndPath("minecraft", "textures/gui/container/generic_54.png");

   public EnderHopperScreen(EnderHopperMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title, 176, 132);
      this.inventoryLabelY = this.imageHeight - 94;
   }

   @Override
   protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
      super.extractLabels(graphics, mouseX, mouseY);
      if (this.menu.shortChannelId != null && !this.menu.shortChannelId.isEmpty()) {
         String text = "ID: " + this.menu.shortChannelId;
         int x = this.imageWidth - 5 - this.font.width(text);
         int y = 5;
         graphics.text(this.font, text, x, y, 0xFF808080, false);
      }
   }

   @Override
   public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
      super.extractBackground(graphics, mouseX, mouseY, partialTick);
      int left = (this.width - this.imageWidth) / 2;
      int top = (this.height - this.imageHeight) / 2;
      graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_LOCATION, left, top, 0.0F, 0.0F, this.imageWidth, 35, 256, 256);
      graphics.blit(RenderPipelines.GUI_TEXTURED, CONTAINER_LOCATION, left, top + 18 + 17, 0.0F, 126.0F, this.imageWidth, 96, 256, 256);
   }
}
