package org.meekeyn.hoppevoid.client;

import java.util.function.Supplier;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import org.meekeyn.hoppevoid.client.screen.EnderLogisticsNetworkConfigScreen;

public final class ClientConfigScreens {
   private ClientConfigScreens() {
   }

   public static void register(ModContainer modContainer) {
      modContainer.registerExtensionPoint(
         IConfigScreenFactory.class, (Supplier<IConfigScreenFactory>)(() -> (container, parent) -> new EnderLogisticsNetworkConfigScreen(parent))
      );
   }
}
