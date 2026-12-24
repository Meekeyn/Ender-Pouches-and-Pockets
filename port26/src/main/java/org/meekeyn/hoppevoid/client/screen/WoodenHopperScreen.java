package org.meekeyn.hoppevoid.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.meekeyn.hoppevoid.menu.WoodenHopperMenu;

public class WoodenHopperScreen extends AbstractContainerScreen<WoodenHopperMenu> {
   private static final Identifier HOPPER_LOCATION = Identifier.fromNamespaceAndPath("minecraft", "textures/gui/container/hopper.png");

   public WoodenHopperScreen(WoodenHopperMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title, 176, 133);
      this.inventoryLabelY = this.imageHeight - 94;
   }

   @Override
   public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
      super.extractBackground(graphics, mouseX, mouseY, partialTick);
      int i = (this.width - this.imageWidth) / 2;
      int j = (this.height - this.imageHeight) / 2;
      graphics.blit(RenderPipelines.GUI_TEXTURED, HOPPER_LOCATION, i, j, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
      int color = -3750202;
      graphics.fill(i + 43, j + 19, i + 79, j + 37, color);
      graphics.fill(i + 97, j + 19, i + 133, j + 37, color);
   }
}
