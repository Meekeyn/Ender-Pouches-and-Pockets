package org.meekeyn.hoppevoid.client.screen;

import org.meekeyn.hoppevoid.compat.ScreenCompat;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import org.meekeyn.hoppevoid.Config;

public class EnderLogisticsNetworkConfigScreen extends Screen {
   private static final int BUTTON_WIDTH = 230;
   private static final int BUTTON_HEIGHT = 20;
   private static final int ROW_STEP = 22;
   private static final int CAPACITY_BLOCK_HEIGHT = 44;
   private static final int VIEW_TOP = 32;
   private static final int VIEW_BOTTOM_MARGIN = 48;
   private static final int SCROLLBAR_WIDTH = 6;
   private final Screen parent;
   private final List<AbstractWidget> scrollingWidgets = new ArrayList<>();
   private final Map<AbstractWidget, Integer> widgetBaseY = new IdentityHashMap<>();
   private int capacityBlockX;
   private int capacityBlockY;
   private int capacityBlockWidth;
   private int modeDescriptionX;
   private int modeDescriptionY;
   private int modeDescriptionWidth;
   private int contentHeight;
   private int scrollOffset;
   private boolean draggingScrollbar;
   private Button enderHopperFunctionButton;
   private Button linkedBarrelButton;
   private Button doneButton;

   public EnderLogisticsNetworkConfigScreen(Screen parent) {
      super(Component.translatable("config.ender_logistics_network.title"));
      this.parent = parent;
   }

   protected void init() {
      this.scrollingWidgets.clear();
      this.widgetBaseY.clear();
      this.scrollOffset = 0;
      this.draggingScrollbar = false;
      int centerX = this.width / 2;
      int columnWidth = Math.min(230, this.width - 36);
      int columnX = centerX - columnWidth / 2;
      int y = 34;
      this.capacityBlockX = columnX;
      this.capacityBlockY = y;
      this.capacityBlockWidth = columnWidth;
      EditBox capacityInput = new EditBox(
         this.font,
         this.capacityBlockX + 36,
         this.capacityBlockY + 20,
         columnWidth - 72,
         20,
         Component.translatable("config.ender_logistics_network.advanced_bundle_capacity")
      );
      capacityInput.setValue(Integer.toString(Config.advancedBundleCapacity));
      capacityInput.setMaxLength(4);
      capacityInput.setResponder(value -> {
         if (value.matches("[0-9]{1,4}")) {
            Config.setAdvancedBundleCapacity(Integer.parseInt(value));
         }
      });
      this.addScrollingWidget(Button.builder(Component.literal("-"), button -> {
         Config.setAdvancedBundleCapacity(Config.advancedBundleCapacity - 16);
         capacityInput.setValue(Integer.toString(Config.advancedBundleCapacity));
      }).bounds(this.capacityBlockX + 4, this.capacityBlockY + 20, 28, 20).build());
      this.addScrollingWidget(capacityInput);
      this.addScrollingWidget(Button.builder(Component.literal("+"), button -> {
         Config.setAdvancedBundleCapacity(Config.advancedBundleCapacity + 16);
         capacityInput.setValue(Integer.toString(Config.advancedBundleCapacity));
      }).bounds(this.capacityBlockX + columnWidth - 32, this.capacityBlockY + 20, 28, 20).build());
      y += 46;
      this.addScrollingWidget(Button.builder(advancedBundleModeText(), button -> {
         Config.setAdvancedBundleMode(Config.advancedBundleMode.next());
         button.setMessage(advancedBundleModeText());
      }).bounds(columnX, y, columnWidth, 20).build());
      y += 22;
      this.modeDescriptionX = columnX;
      this.modeDescriptionY = y;
      this.modeDescriptionWidth = columnWidth;
      y += 40;
      this.addScrollingWidget(Button.builder(keepPouchText(), button -> {
         Config.setCuriosPouchKeepOnDeath(!Config.curiosPouchKeepOnDeath);
         button.setMessage(keepPouchText());
      }).bounds(columnX, y, columnWidth, 20).build());
      y += 22;
      this.addScrollingWidget(Button.builder(enderPouchChestEnabledText(), button -> {
         Config.setEnderPouchChestEnabled(!Config.enderPouchChestEnabled);
         button.setMessage(enderPouchChestEnabledText());
      }).bounds(columnX, y, columnWidth, 20).build());
      y += 22;
      this.addScrollingWidget(Button.builder(stationCreationEnabledText(), button -> {
         Config.setBinderStationPouchCreationEnabled(!Config.binderStationPouchCreationEnabled);
         button.setMessage(stationCreationEnabledText());
      }).bounds(columnX, y, columnWidth, 20).build());
      y += 22;
      this.addScrollingWidget(Button.builder(advancedBundleEnabledText(), button -> {
         Config.setAdvancedBundleEnabled(!Config.advancedBundleEnabled);
         button.setMessage(advancedBundleEnabledText());
      }).bounds(columnX, y, columnWidth, 20).build());
      y += 22;
      this.addScrollingWidget(Button.builder(woodenHopperEnabledText(), button -> {
         Config.setWoodenHopperEnabled(!Config.woodenHopperEnabled);
         button.setMessage(woodenHopperEnabledText());
      }).bounds(columnX, y, columnWidth, 20).build());
      y += 22;
      this.addScrollingWidget(Button.builder(enderHopperEnabledText(), button -> {
         Config.setEnderHopperEnabled(!Config.enderHopperEnabled);
         button.setMessage(enderHopperEnabledText());
         this.refreshHopperDependencyButtons();
      }).bounds(columnX, y, columnWidth, 20).build());
      y += 22;
      this.enderHopperFunctionButton = Button.builder(enderHopperFunctionEnabledText(), button -> {
         Config.setEnderHopperFunctionEnabled(!Config.enderHopperFunctionEnabled);
         button.setMessage(enderHopperFunctionEnabledText());
         this.refreshHopperDependencyButtons();
      }).bounds(columnX, y, columnWidth, 20).build();
      this.addScrollingWidget(this.enderHopperFunctionButton);
      y += 22;
      this.linkedBarrelButton = Button.builder(linkedBarrelEnabledText(), button -> {
         Config.setLinkedBarrelEnabled(!Config.linkedBarrelEnabled);
         button.setMessage(linkedBarrelEnabledText());
      }).bounds(columnX, y, columnWidth, 20).build();
      this.addScrollingWidget(this.linkedBarrelButton);
      this.refreshHopperDependencyButtons();
      this.contentHeight = y + 20 - 32 + 4;
      this.applyScroll();
      this.doneButton = (Button)this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_DONE, button -> ScreenCompat.setScreen(this.minecraft, this.parent)).bounds(centerX - 90, this.height - 32, 180, 20).build()
      );
   }

   public void onClose() {
      ScreenCompat.setScreen(this.minecraft, this.parent);
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
      guiGraphics.centeredText(this.font, this.title, this.width / 2, 12, 0xFFFFFFFF);
      int viewBottom = this.getViewBottom();
      guiGraphics.enableScissor(0, 32, this.width, viewBottom);
      this.renderCapacityBlock(guiGraphics);
      this.renderModeDescription(guiGraphics);

      for (AbstractWidget widget : this.scrollingWidgets) {
         widget.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
      }

      guiGraphics.disableScissor();
      this.renderScrollbar(guiGraphics);
      this.doneButton.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);
   }

   private static Component keepPouchText() {
      return Component.translatable("config.ender_logistics_network.curios_pouch_keep_on_death.button", new Object[]{onOff(Config.curiosPouchKeepOnDeath)});
   }

   private static Component advancedBundleEnabledText() {
      return Component.translatable("config.ender_logistics_network.advanced_bundle_enabled.button", new Object[]{onOff(Config.advancedBundleEnabled)});
   }

   private static Component advancedBundleModeText() {
      return Component.translatable(
         "config.ender_logistics_network.advanced_bundle_mode.button", new Object[]{Component.translatable(Config.advancedBundleMode.getTranslationKey())}
      );
   }

   private static Component linkedBarrelEnabledText() {
      return Component.translatable("config.ender_logistics_network.linked_barrel_enabled.button", new Object[]{onOff(Config.linkedBarrelEnabled)});
   }

   private static Component woodenHopperEnabledText() {
      return Component.translatable("config.ender_logistics_network.wooden_hopper_enabled.button", new Object[]{onOff(Config.woodenHopperEnabled)});
   }

   private static Component enderHopperEnabledText() {
      return Component.translatable("config.ender_logistics_network.ender_hopper_enabled.button", new Object[]{onOff(Config.enderHopperEnabled)});
   }

   private static Component enderHopperFunctionEnabledText() {
      return Component.translatable(
         "config.ender_logistics_network.ender_hopper_function_enabled.button", new Object[]{onOff(Config.enderHopperFunctionEnabled)}
      );
   }

   private static Component stationCreationEnabledText() {
      return Component.translatable(
         "config.ender_logistics_network.binder_station_pouch_creation_enabled.button", new Object[]{onOff(Config.binderStationPouchCreationEnabled)}
      );
   }

   private static Component enderPouchChestEnabledText() {
      return Component.translatable("config.ender_logistics_network.ender_pouch_chest_enabled.button", new Object[]{onOff(Config.enderPouchChestEnabled)});
   }

   private static Component onOff(boolean value) {
      return Component.translatable(value ? "options.on" : "options.off");
   }

   private void refreshHopperDependencyButtons() {
      if (this.enderHopperFunctionButton != null) {
         this.enderHopperFunctionButton.active = Config.enderHopperEnabled;
         this.enderHopperFunctionButton.setMessage(enderHopperFunctionEnabledText());
      }

      if (this.linkedBarrelButton != null) {
         this.linkedBarrelButton.active = Config.enderHopperEnabled && Config.enderHopperFunctionEnabled;
         this.linkedBarrelButton.setMessage(linkedBarrelEnabledText());
      }
   }

   private <T extends AbstractWidget> T addScrollingWidget(T widget) {
      this.addWidget(widget);
      this.scrollingWidgets.add(widget);
      this.widgetBaseY.put(widget, widget.getY());
      return widget;
   }

   private int getViewBottom() {
      return Math.max(52, this.height - 48);
   }

   private int getViewportHeight() {
      return this.getViewBottom() - 32;
   }

   private int getMaxScroll() {
      return Math.max(0, this.contentHeight - this.getViewportHeight());
   }

   private void applyScroll() {
      this.scrollOffset = Mth.clamp(this.scrollOffset, 0, this.getMaxScroll());
      int viewBottom = this.getViewBottom();

      for (AbstractWidget widget : this.scrollingWidgets) {
         int y = this.widgetBaseY.get(widget) - this.scrollOffset;
         widget.setY(y);
         widget.visible = y < viewBottom && y + widget.getHeight() > 32;
      }
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (this.getMaxScroll() > 0 && mouseY >= 32.0 && mouseY < (double)this.getViewBottom()) {
         this.scrollOffset = Mth.clamp(this.scrollOffset - (int)Math.signum(scrollY) * 22, 0, this.getMaxScroll());
         this.applyScroll();
         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
      }
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
      if (event.button() == 0 && this.isOverScrollbar(event.x(), event.y())) {
         this.draggingScrollbar = true;
         this.updateScrollFromMouse(event.y());
         return true;
      } else {
         return super.mouseClicked(event, doubleClick);
      }
   }

   @Override
   public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
      if (event.button() == 0 && this.draggingScrollbar) {
         this.updateScrollFromMouse(event.y());
         return true;
      } else {
         return super.mouseDragged(event, dragX, dragY);
      }
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent event) {
      this.draggingScrollbar = false;
      return super.mouseReleased(event);
   }

   private void updateScrollFromMouse(double mouseY) {
      int viewportHeight = this.getViewportHeight();
      int thumbHeight = this.getScrollbarThumbHeight();
      int travel = Math.max(1, viewportHeight - thumbHeight);
      double relative = (mouseY - 32.0 - (double)thumbHeight / 2.0) / (double)travel;
      this.scrollOffset = Mth.clamp((int)Math.round(relative * (double)this.getMaxScroll()), 0, this.getMaxScroll());
      this.applyScroll();
   }

   private boolean isOverScrollbar(double mouseX, double mouseY) {
      int x = this.width / 2 + this.capacityBlockWidth / 2 + 5;
      return this.getMaxScroll() > 0 && mouseX >= (double)x && mouseX < (double)(x + 6) && mouseY >= 32.0 && mouseY < (double)this.getViewBottom();
   }

   private int getScrollbarThumbHeight() {
      int viewportHeight = this.getViewportHeight();
      return Math.max(20, viewportHeight * viewportHeight / Math.max(viewportHeight, this.contentHeight));
   }

   private void renderScrollbar(GuiGraphicsExtractor guiGraphics) {
      if (this.getMaxScroll() > 0) {
         int x = this.width / 2 + this.capacityBlockWidth / 2 + 5;
         int bottom = this.getViewBottom();
         int thumbHeight = this.getScrollbarThumbHeight();
         int travel = this.getViewportHeight() - thumbHeight;
         int thumbY = 32 + Math.round((float)this.scrollOffset / (float)this.getMaxScroll() * (float)travel);
         guiGraphics.fill(x, 32, x + 6, bottom, 1711276032);
         guiGraphics.fill(x, thumbY, x + 6, thumbY + thumbHeight, this.draggingScrollbar ? -2039584 : -5592406);
      }
   }

   private void renderCapacityBlock(GuiGraphicsExtractor guiGraphics) {
      if (this.capacityBlockWidth > 0) {
         int y = this.capacityBlockY - this.scrollOffset;
         int right = this.capacityBlockX + this.capacityBlockWidth;
         int bottom = y + 44;
         guiGraphics.fill(this.capacityBlockX, y, right, bottom, 1711276032);
         guiGraphics.fill(this.capacityBlockX, y, right, y + 1, -10461088);
         guiGraphics.fill(this.capacityBlockX, bottom - 1, right, bottom, -14671840);
         guiGraphics.fill(this.capacityBlockX, y, this.capacityBlockX + 1, bottom, -10461088);
         guiGraphics.fill(right - 1, y, right, bottom, -14671840);
         guiGraphics.centeredText(
            this.font, Component.translatable("config.ender_logistics_network.advanced_bundle_capacity.label"), this.width / 2, y + 7, 0xFFFFFFFF
         );
      }
   }

   private void renderModeDescription(GuiGraphicsExtractor guiGraphics) {
      if (this.modeDescriptionWidth > 0) {
         int y = this.modeDescriptionY - this.scrollOffset;
         int bottom = y + 36;
         guiGraphics.fill(this.modeDescriptionX, y, this.modeDescriptionX + this.modeDescriptionWidth, bottom, 1711276032);
         Component description = Component.translatable(
            Config.advancedBundleMode == Config.AdvancedBundleMode.VANILLA_UNSTACKABLES
               ? "config.ender_logistics_network.advanced_bundle_mode.vanilla_unstackables.description"
               : "config.ender_logistics_network.advanced_bundle_mode.default.description"
         );
         int textY = y + 5;

         for (FormattedCharSequence line : this.font.split(description, this.modeDescriptionWidth - 10)) {
            if (textY + 9 > bottom) {
               break;
            }

            guiGraphics.text(this.font, line, this.modeDescriptionX + 5, textY, 0xFFD0D0D0, false);
            textY += 9;
         }
      }
   }
}
