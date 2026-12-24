package org.meekeyn.hoppevoid.client.screen;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.meekeyn.hoppevoid.Item.EnderPouchItem;
import org.meekeyn.hoppevoid.block.entity.BinderStationBlockEntity;
import org.meekeyn.hoppevoid.menu.BinderStationMenu;

public class BinderStationScreen extends AbstractContainerScreen<BinderStationMenu> {
   private static final float BUTTON_TEXT_SCALE = 0.72F;
   private static final int SLOT_SIZE = 18;

   public BinderStationScreen(BinderStationMenu menu, Inventory playerInv, Component title) {
      super(menu, playerInv, title, 176, 166);
      this.titleLabelY = 5;
      this.inventoryLabelY = 74;
   }

   @Override
   protected void init() {
      super.init();
      int x = this.leftPos;
      int y = this.topPos;
      this.addRenderableWidget(
         new BinderStationScreen.SmallTextButton(
            x + 50,
            y + 18,
            60,
            20,
            Component.translatable("button.ender_logistics_network.bind_channel"),
            Component.translatable("tooltip.ender_logistics_network.binder_station.bind_button"),
            btn -> {
               if (this.minecraft != null && this.minecraft.gameMode != null) {
                  this.minecraft.gameMode.handleInventoryButtonClick(((BinderStationMenu)this.menu).containerId, 0);
               }
            }
         )
      );
      this.addRenderableWidget(
         new BinderStationScreen.SmallTextButton(
            x + 120,
            y + 40,
            52,
            20,
            Component.translatable("button.ender_logistics_network.clear_channel"),
            Component.translatable("tooltip.ender_logistics_network.binder_station.clear_button"),
            btn -> {
               if (this.minecraft != null && this.minecraft.gameMode != null) {
                  this.minecraft.gameMode.handleInventoryButtonClick(((BinderStationMenu)this.menu).containerId, 1);
               }
            }
         )
      );
   }

   @Override
   public void extractBackground(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.extractBackground(guiGraphics, mouseX, mouseY, partialTick);
      int x = this.leftPos;
      int y = this.topPos;
      int bgColor = -3750202;
      int lightBorder = -1;
      int darkBorder = -11184811;
      int blackBorder = -16777216;
      guiGraphics.fill(x + 2, y, x + this.imageWidth - 2, y + this.imageHeight, bgColor);
      guiGraphics.fill(x, y + 2, x + this.imageWidth, y + this.imageHeight - 2, bgColor);
      guiGraphics.fill(x + 1, y + 1, x + this.imageWidth - 1, y + this.imageHeight - 1, bgColor);
      guiGraphics.fill(x + 2, y - 1, x + this.imageWidth - 2, y, blackBorder);
      guiGraphics.fill(x + 2, y + this.imageHeight, x + this.imageWidth - 2, y + this.imageHeight + 1, blackBorder);
      guiGraphics.fill(x - 1, y + 2, x, y + this.imageHeight - 2, blackBorder);
      guiGraphics.fill(x + this.imageWidth, y + 2, x + this.imageWidth + 1, y + this.imageHeight - 2, blackBorder);
      guiGraphics.fill(x + 1, y, x + 2, y + 1, blackBorder);
      guiGraphics.fill(x, y + 1, x + 1, y + 2, blackBorder);
      guiGraphics.fill(x + this.imageWidth - 2, y, x + this.imageWidth - 1, y + 1, blackBorder);
      guiGraphics.fill(x + this.imageWidth - 1, y + 1, x + this.imageWidth, y + 2, blackBorder);
      guiGraphics.fill(x + 1, y + this.imageHeight - 1, x + 2, y + this.imageHeight, blackBorder);
      guiGraphics.fill(x, y + this.imageHeight - 2, x + 1, y + this.imageHeight - 1, blackBorder);
      guiGraphics.fill(x + this.imageWidth - 2, y + this.imageHeight - 1, x + this.imageWidth - 1, y + this.imageHeight, blackBorder);
      guiGraphics.fill(x + this.imageWidth - 1, y + this.imageHeight - 2, x + this.imageWidth, y + this.imageHeight - 1, blackBorder);
      guiGraphics.fill(x + 2, y, x + this.imageWidth - 2, y + 1, lightBorder);
      guiGraphics.fill(x, y + 2, x + 1, y + this.imageHeight - 2, lightBorder);
      guiGraphics.fill(x + this.imageWidth - 1, y + 2, x + this.imageWidth, y + this.imageHeight - 2, darkBorder);
      guiGraphics.fill(x + 2, y + this.imageHeight - 1, x + this.imageWidth - 2, y + this.imageHeight, darkBorder);
      this.drawVanillaSlot(guiGraphics, x + 26 - 1, y + 21 - 1);
      this.drawVanillaSlot(guiGraphics, x + 26 - 1, y + 55 - 1);
      this.drawVanillaSlot(guiGraphics, x + 80 - 1, y + 55 - 1);
      this.drawVanillaSlot(guiGraphics, x + 134 - 1, y + 18 - 1);

      for (int row = 0; row < 3; row++) {
         for (int col = 0; col < 9; col++) {
            this.drawVanillaSlot(guiGraphics, x + 8 + col * 18 - 1, y + 84 + row * 18 - 1);
         }
      }

      for (int col = 0; col < 9; col++) {
         this.drawVanillaSlot(guiGraphics, x + 8 + col * 18 - 1, y + 142 - 1);
      }

      guiGraphics.fill(x + 8, y + 45, x + 117, y + 46, -7631989);
      guiGraphics.fill(x + 8, y + 46, x + 117, y + 47, -1);
      guiGraphics.fill(x + 116, y + 8, x + 117, y + 78, -7631989);
      guiGraphics.fill(x + 117, y + 8, x + 118, y + 78, -1);
      this.drawArrowRight(guiGraphics, x + 55, y + 59);
      BlockPos pos = ((BinderStationMenu)this.menu).getPos();
      if (pos != null && this.minecraft.level != null && this.minecraft.level.getBlockEntity(pos) instanceof BinderStationBlockEntity station) {
         String channelId = station.getChannelId();
         if (channelId != null && !channelId.isEmpty()) {
            String displayId = channelId.length() > 6 ? channelId.substring(0, 6) : channelId;
            Component text = Component.literal("ID: " + displayId);
            int textWidth = this.font.width(text);
            int idX = x + this.imageWidth - 5 - textWidth;
            guiGraphics.text(this.font, text, idX, y + 5, 0xFF808080, false);
         }
      }
   }

   private void drawVanillaSlot(GuiGraphicsExtractor guiGraphics, int x, int y) {
      int bgColor = -7631989;
      int shadow = -13158601;
      int highlight = -1;
      guiGraphics.fill(x + 1, y + 1, x + 17, y + 17, bgColor);
      guiGraphics.fill(x, y, x + 18, y + 1, shadow);
      guiGraphics.fill(x, y, x + 1, y + 18, shadow);
      guiGraphics.fill(x, y + 17, x + 18, y + 18, highlight);
      guiGraphics.fill(x + 17, y, x + 18, y + 18, highlight);
   }

   private void drawArrowRight(GuiGraphicsExtractor guiGraphics, int x, int y) {
      int color = -12566464;
      guiGraphics.fill(x, y + 2, x + 8, y + 3, color);
      guiGraphics.fill(x + 6, y + 1, x + 7, y + 2, color);
      guiGraphics.fill(x + 7, y + 2, x + 8, y + 3, color);
      guiGraphics.fill(x + 6, y + 3, x + 7, y + 4, color);
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
      super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
      if (this.hoveredSlot == null || !this.hoveredSlot.hasItem()) {
         this.renderStationSlotTooltip(guiGraphics, mouseX, mouseY);
      }

      this.renderChannelIdTooltip(guiGraphics, mouseX, mouseY);
   }

   private void renderStationSlotTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      Component tooltip = null;
      if (this.isHoveringStationSlot(mouseX, mouseY, 26, 21)) {
         tooltip = Component.translatable("tooltip.ender_logistics_network.binder_station.bind_slot");
      } else if (this.isHoveringStationSlot(mouseX, mouseY, 26, 55)) {
         tooltip = Component.translatable("tooltip.ender_logistics_network.binder_station.copy_input_slot");
      } else if (this.isHoveringStationSlot(mouseX, mouseY, 134, 18)) {
         tooltip = Component.translatable("tooltip.ender_logistics_network.binder_station.clear_slot");
      }

      if (tooltip != null) {
         guiGraphics.setTooltipForNextFrame(this.font, tooltip, mouseX, mouseY);
      }
   }

   private void renderChannelIdTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
      BlockPos pos = ((BinderStationMenu)this.menu).getPos();
      if (pos != null && this.minecraft != null && this.minecraft.level != null) {
         if (this.minecraft.level.getBlockEntity(pos) instanceof BinderStationBlockEntity station && station.hasBoundChannel()) {
            String displayId = EnderPouchItem.getShortChannelId(station.getChannelId());
            Component idText = Component.literal("ID: " + displayId);
            int width = this.font.width(idText);
            int x = this.leftPos + this.imageWidth - 5 - width;
            int y = this.topPos + 5;
            if (mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + 9) {
               guiGraphics.setComponentTooltipForNextFrame(
                  this.font,
                  List.of(
                     Component.translatable("tooltip.ender_logistics_network.binder_station.channel_id"),
                     Component.translatable("tooltip.ender_logistics_network.binder_station.channel_id_clear")
                  ),
                  mouseX,
                  mouseY
               );
            }

            return;
         }
      }
   }

   private boolean isHoveringStationSlot(int mouseX, int mouseY, int slotX, int slotY) {
      int x = this.leftPos + slotX;
      int y = this.topPos + slotY;
      return mouseX >= x && mouseX < x + 18 && mouseY >= y && mouseY < y + 18;
   }

   private static class SmallTextButton extends Button.Plain {
      SmallTextButton(int x, int y, int width, int height, Component message, Component tooltip, OnPress onPress) {
         super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
         this.setTooltip(Tooltip.create(tooltip));
      }

      @Override
      protected void extractContents(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
         this.extractDefaultSprite(guiGraphics);
         Font font = Minecraft.getInstance().font;
         int color = this.active ? 0xFFFFFFFF : 0xFFA0A0A0;
         int textWidth = (int)Math.ceil((double)((float)font.width(this.getMessage()) * 0.72F));
         int textHeight = (int)Math.ceil((double)(9.0F * 0.72F));
         int x = this.getX() + (this.getWidth() - textWidth) / 2;
         int y = this.getY() + (this.getHeight() - textHeight) / 2 + 1;
         guiGraphics.pose().pushMatrix();
         guiGraphics.pose().translate((float)x, (float)y);
         guiGraphics.pose().scale(0.72F, 0.72F);
         guiGraphics.text(font, this.getMessage(), 0, 0, color, false);
         guiGraphics.pose().popMatrix();
      }
   }
}
