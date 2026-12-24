package org.meekeyn.hoppevoid;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import org.meekeyn.hoppevoid.Item.ModItems;
import org.meekeyn.hoppevoid.Tab.CreateItem;
import org.meekeyn.hoppevoid.block.ModBlocks;
import org.meekeyn.hoppevoid.block.entity.ModCapabilities;
import org.meekeyn.hoppevoid.block.entity.ModBlockEntities;
import org.meekeyn.hoppevoid.compat.Compat;
import org.meekeyn.hoppevoid.loot.ModLootModifiers;
import org.meekeyn.hoppevoid.menu.ModMenuTypes;
import org.meekeyn.hoppevoid.network.ModNetwork;
import org.meekeyn.hoppevoid.recipe.ModRecipeSerializers;

@Mod("ender_logistics_network")
public class EnderLogisticsNetwork {
   public static final String MODID = "ender_logistics_network";

   public EnderLogisticsNetwork(IEventBus modEventBus, ModContainer modContainer) {
      ModBlocks.register(modEventBus);
      ModItems.register(modEventBus);
      ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
      ModMenuTypes.register(modEventBus);
      CreateItem.register(modEventBus);
      ModLootModifiers.register(modEventBus);
      org.meekeyn.hoppevoid.worldgen.ModStructures.register(modEventBus);
      ModRecipeSerializers.register(modEventBus);
      Compat.registerCreate(modEventBus);
      modEventBus.addListener(this::commonSetup);
      modEventBus.addListener(Config::onLoad);
      modEventBus.addListener(Config::onReload);
      modEventBus.addListener(ModNetwork::register);
      modEventBus.addListener(ModCapabilities::register);
      modContainer.registerConfig(org.meekeyn.hoppevoid.compat.ConfigCompat.commonType(), Config.SPEC);
      registerClientConfigScreen(modContainer);
   }

   private void commonSetup(FMLCommonSetupEvent event) {
      Compat.registerEvents();
   }

   private static void registerClientConfigScreen(ModContainer modContainer) {
      if (FMLEnvironment.getDist() == Dist.CLIENT) {
         try {
            Class.forName("org.meekeyn.hoppevoid.client.ClientConfigScreens").getMethod("register", ModContainer.class).invoke(null, modContainer);
         } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Failed to register Ender Pouches & Pockets config screen", exception);
         }
      }
   }
}
