package org.meekeyn.hoppevoid.client;

import net.minecraft.client.gui.screens.Screen;

public final class ContainerChannelIdClient {
   private static String pendingShortId = "";
   private static boolean pendingShowBackButton;
   private static int pendingRightPadding = 20;
   private static boolean pendingShowPouchDepositLockButton;
   private static boolean pendingPouchDepositLocked;
   private static String activeShortId = "";
   private static boolean activeShowBackButton;
   private static int activeRightPadding = 20;
   private static boolean activeShowPouchDepositLockButton;
   private static boolean activePouchDepositLocked;
   private static Screen activeScreen;

   private ContainerChannelIdClient() {
   }

   public static void setPendingShortId(
      String shortId, boolean showBackButton, int rightPadding, boolean showPouchDepositLockButton, boolean pouchDepositLocked
   ) {
      pendingShortId = shortId == null ? "" : shortId;
      pendingShowBackButton = showBackButton;
      pendingRightPadding = Math.max(0, rightPadding);
      pendingShowPouchDepositLockButton = showPouchDepositLockButton;
      pendingPouchDepositLocked = pouchDepositLocked;
   }

   public static void attachTo(Screen screen) {
      activeScreen = screen;
      activeShortId = pendingShortId;
      activeShowBackButton = pendingShowBackButton;
      activeRightPadding = pendingRightPadding;
      activeShowPouchDepositLockButton = pendingShowPouchDepositLockButton;
      activePouchDepositLocked = pendingPouchDepositLocked;
      pendingShortId = "";
      pendingShowBackButton = false;
      pendingRightPadding = 20;
      pendingShowPouchDepositLockButton = false;
      pendingPouchDepositLocked = false;
   }

   public static String getActiveShortId(Screen screen) {
      return screen != activeScreen ? "" : activeShortId;
   }

   public static boolean hasPendingShortId() {
      return pendingShowBackButton || pendingShowPouchDepositLockButton || !pendingShortId.isEmpty();
   }

   public static boolean shouldShowBackButton(Screen screen) {
      return screen == activeScreen && activeShowBackButton;
   }

   public static int getActiveRightPadding(Screen screen) {
      return screen == activeScreen ? activeRightPadding : 20;
   }

   public static boolean shouldShowPouchDepositLockButton(Screen screen) {
      return screen == activeScreen && activeShowPouchDepositLockButton;
   }

   public static boolean isPouchDepositLocked(Screen screen) {
      return screen == activeScreen && activePouchDepositLocked;
   }

   public static void setPouchDepositLocked(Screen screen, boolean locked) {
      if (screen == activeScreen) {
         activePouchDepositLocked = locked;
      }
   }
}
