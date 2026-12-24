package org.meekeyn.hoppevoid.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.meekeyn.hoppevoid.menu.WoodenHopperMenu;

public class WoodenHopperScreen extends AbstractContainerScreen<WoodenHopperMenu> {
   private static final ResourceLocation HOPPER_LOCATION = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/gui/container/hopper.png");

   public WoodenHopperScreen(WoodenHopperMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      this.imageHeight = 133;
      this.inventoryLabelY = this.imageHeight - 94;
   }

   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
      super.render(guiGraphics, mouseX, mouseY, partialTick);
      this.renderTooltip(guiGraphics, mouseX, mouseY);
   }

   protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
      int i = (this.width - this.imageWidth) / 2;
      int j = (this.height - this.imageHeight) / 2;
      guiGraphics.blit(HOPPER_LOCATION, i, j, 0, 0, this.imageWidth, this.imageHeight);
      int color = -3750202;
      guiGraphics.fill(i + 43, j + 19, i + 79, j + 37, color);
      guiGraphics.fill(i + 97, j + 19, i + 133, j + 37, color);
   }
}
