package org.meekeyn.hoppevoid.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class PouchButton extends Button {
   private final ItemStack pouchStack;

   public PouchButton(int x, int y, int width, int height, ItemStack pouchStack, OnPress onPress) {
      super(x, y, width, height, Component.empty(), onPress, DEFAULT_NARRATION);
      this.pouchStack = pouchStack.copy();
   }

   public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
      if (!this.pouchStack.isEmpty()) {
         int itemX = this.getX() + 1;
         int itemY = this.getY() + 1;
         guiGraphics.renderItem(this.pouchStack, itemX, itemY);
         guiGraphics.renderItemDecorations(Minecraft.getInstance().font, this.pouchStack, itemX, itemY);
      }
   }
}
