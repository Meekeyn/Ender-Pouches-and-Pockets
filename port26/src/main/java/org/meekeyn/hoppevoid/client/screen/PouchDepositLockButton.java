package org.meekeyn.hoppevoid.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

/**
 * Vanilla-styled toggle: a standard vanilla button with a padlock icon on it.
 * Closed gold padlock = pouch deposit is locked, open grey padlock = unlocked.
 */
public class PouchDepositLockButton extends Button.Plain {
   private static final int SHACKLE = 0xFF3A3A3A;
   private static final int SHACKLE_LIGHT = 0xFF6B6B6B;
   private static final int BODY_LOCKED = 0xFFE8B923;
   private static final int BODY_LOCKED_SHADE = 0xFF9A6B0C;
   private static final int BODY_UNLOCKED = 0xFFA8A8A8;
   private static final int BODY_UNLOCKED_SHADE = 0xFF5A5A5A;
   private static final int KEYHOLE = 0xFF2B2B2B;

   private boolean locked;

   public PouchDepositLockButton(int x, int y, int width, int height, boolean locked, OnPress onPress) {
      super(x, y, width, height, Component.empty(), onPress, DEFAULT_NARRATION);
      this.locked = locked;
      this.updateTooltip();
   }

   public void setLocked(boolean locked) {
      this.locked = locked;
      this.updateTooltip();
   }

   public boolean isLocked() {
      return this.locked;
   }

   private void updateTooltip() {
      this.setTooltip(Tooltip.create(Component.translatable(
         "tooltip.ender_logistics_network.ender_chest_pouch_lock_button." + (this.locked ? "on" : "off"))));
   }

   @Override
   protected void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
      // vanilla button background / hover / disabled handling
      this.extractDefaultSprite(g);

      int ox = this.getX() + (this.getWidth() - 8) / 2;
      int oy = this.getY() + (this.getHeight() - 9) / 2;

      // shackle
      if (this.locked) {
         g.fill(ox + 2, oy, ox + 6, oy + 1, SHACKLE);
         g.fill(ox + 1, oy + 1, ox + 3, oy + 3, SHACKLE);
         g.fill(ox + 5, oy + 1, ox + 7, oy + 3, SHACKLE);
         g.fill(ox + 2, oy + 1, ox + 3, oy + 3, SHACKLE_LIGHT);
      } else {
         // open: right leg lifted out of the body
         g.fill(ox + 2, oy, ox + 6, oy + 1, SHACKLE);
         g.fill(ox + 1, oy + 1, ox + 3, oy + 3, SHACKLE);
         g.fill(ox + 5, oy + 1, ox + 7, oy + 2, SHACKLE);
         g.fill(ox + 2, oy + 1, ox + 3, oy + 3, SHACKLE_LIGHT);
      }

      // body
      int body = this.locked ? BODY_LOCKED : BODY_UNLOCKED;
      int shade = this.locked ? BODY_LOCKED_SHADE : BODY_UNLOCKED_SHADE;
      g.fill(ox, oy + 3, ox + 8, oy + 9, shade);
      g.fill(ox, oy + 3, ox + 7, oy + 8, body);
      // keyhole
      g.fill(ox + 3, oy + 4, ox + 5, oy + 6, KEYHOLE);
      g.fill(ox + 3, oy + 6, ox + 4, oy + 7, KEYHOLE);
   }

   @Override
   public void onPress(InputWithModifiers input) {
      this.locked = !this.locked;
      this.updateTooltip();
      super.onPress(input);
   }
}
