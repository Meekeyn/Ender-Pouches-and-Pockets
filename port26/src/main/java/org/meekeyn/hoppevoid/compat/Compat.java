package org.meekeyn.hoppevoid.compat;

import com.mojang.logging.LogUtils;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import org.meekeyn.hoppevoid.Item.EnderPouchItem;
import org.meekeyn.hoppevoid.Config;
import org.slf4j.Logger;

public final class Compat {
   private static final String CURIOS_MODID = "curios";
   private static final Logger LOGGER = LogUtils.getLogger();
   private static boolean isCuriosLoaded = ModList.get().isLoaded("curios");

   private static boolean isCreateLoaded = ModList.get().isLoaded("create");

   public static boolean isCreateLoaded() {
      return isCreateLoaded;
   }

   public static void registerCreate(net.neoforged.bus.api.IEventBus modEventBus) {
      if (!isCreateLoaded) {
         return;
      }

      try {
         Class.forName("org.meekeyn.hoppevoid.compat.create.CreateCompat")
            .getMethod("register", net.neoforged.bus.api.IEventBus.class)
            .invoke(null, modEventBus);
      } catch (ReflectiveOperationException | LinkageError var2) {
         isCreateLoaded = false;
         LOGGER.warn("Failed to register Create compatibility: {}", var2.toString());
      }
   }

   public static boolean isCuriosLoaded() {
      return isCuriosLoaded;
   }

   public static void registerEvents() {
      if (!isCuriosLoaded) {
         return;
      }

      try {
         Class<?> dropRulesEventClass = Class.forName("top.theillusivec4.curios.api.event.DropRulesEvent");
         NeoForge.EVENT_BUS.addListener((Class)dropRulesEventClass, (Consumer)Compat::onCuriosDropRules);
      } catch (ReflectiveOperationException | LinkageError var1) {
         isCuriosLoaded = false;
         LOGGER.warn("Failed to register Curios compatibility events: {}", var1.toString());
      }
   }

   public static Optional<ItemStack> getEquippedPouch(Player player) {
      if (isCuriosLoaded) {
         try {
            Object stacks = getPouchStacks(player);
            if (stacks == null) {
               return Optional.empty();
            }

            Object itemHandler = stacks.getClass().getMethod("getStacks").invoke(stacks);
            int slots = (Integer)itemHandler.getClass().getMethod("getSlots").invoke(itemHandler);

            for (int i = 0; i < slots; i++) {
               ItemStack stack = (ItemStack)itemHandler.getClass().getMethod("getStackInSlot", Integer.TYPE).invoke(itemHandler, i);
               if (!stack.isEmpty() && stack.getItem() instanceof EnderPouchItem) {
                  return Optional.of(stack);
               }
            }
         } catch (ReflectiveOperationException | ClassCastException var4) {
            LOGGER.warn("Failed to query equipped Curios pouch: {}", var4.toString());
         }
      }

      return Optional.empty();
   }

   public static int countEquippedPouches(Player player) {
      if (isCuriosLoaded) {
         try {
            Object stacks = getPouchStacks(player);
            if (stacks == null) {
               return 0;
            }

            int count = 0;
            Object itemHandler = stacks.getClass().getMethod("getStacks").invoke(stacks);
            int slots = (Integer)itemHandler.getClass().getMethod("getSlots").invoke(itemHandler);

            for (int i = 0; i < slots; i++) {
               ItemStack stack = (ItemStack)itemHandler.getClass().getMethod("getStackInSlot", Integer.TYPE).invoke(itemHandler, i);
               if (!stack.isEmpty() && stack.getItem() instanceof EnderPouchItem) {
                  count++;
               }
            }

            return count;
         } catch (ReflectiveOperationException | ClassCastException var5) {
            LOGGER.warn("Failed to count equipped Curios pouches: {}", var5.toString());
         }
      }

      return 0;
   }

   private static Object getPouchStacks(Player player) throws ReflectiveOperationException {
      Object helper = Class.forName("top.theillusivec4.curios.api.CuriosApi").getMethod("getCuriosHelper").invoke(null);
      Method getCuriosHandler = helper.getClass().getMethod("getCuriosHandler", LivingEntity.class);
      Optional<?> handler = (Optional<?>)getCuriosHandler.invoke(helper, player);
      if (handler.isEmpty()) {
         return null;
      }

      Optional<?> stacks = (Optional<?>)handler.get().getClass().getMethod("getStacksHandler", String.class).invoke(handler.get(), "pouch");
      return stacks.orElse(null);
   }

   private static void onCuriosDropRules(Object event) {
      if (!Config.curiosPouchKeepOnDeath) {
         return;
      }

      try {
         Object entity = event.getClass().getMethod("getEntity").invoke(event);
         if (!(entity instanceof Player)) {
            return;
         }

         Class<?> dropRuleClass = Class.forName("top.theillusivec4.curios.api.type.capability.ICurio$DropRule");
         Object alwaysKeep = Enum.valueOf((Class<Enum>)dropRuleClass, "ALWAYS_KEEP");
         Method addOverride = event.getClass().getMethod("addOverride", Predicate.class, dropRuleClass);
         addOverride.invoke(event, (Predicate<ItemStack>)(stack -> !stack.isEmpty() && stack.getItem() instanceof EnderPouchItem), alwaysKeep);
      } catch (ReflectiveOperationException | ClassCastException var4) {
         LOGGER.warn("Failed to apply Curios pouch drop rule: {}", var4.toString());
      }
   }
}
