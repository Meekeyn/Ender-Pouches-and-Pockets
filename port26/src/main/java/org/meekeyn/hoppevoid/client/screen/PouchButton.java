package org.meekeyn.hoppevoid.client.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class PouchButton extends Button.Plain {
   private final ItemStack pouchStack;

   public PouchButton(int x, int y, int width, int height, ItemStack pouchStack, OnPress onPress) {
      super(x, y, width, height, Component.empty(), onPress, DEFAULT_NARRATION);
      this.pouchStack = pouchStack.copy();
   }

   @Override
   protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
      this.extractDefaultSprite(graphics);
      if (!this.pouchStack.isEmpty()) {
         int itemX = this.getX() + 1;
         int itemY = this.getY() + 1;
         graphics.item(this.pouchStack, itemX, itemY);
         graphics.itemDecorations(Minecraft.getInstance().font, this.pouchStack, itemX, itemY);
      }
   }
}
