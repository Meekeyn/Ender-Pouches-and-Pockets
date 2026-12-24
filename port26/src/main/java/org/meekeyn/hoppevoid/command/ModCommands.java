package org.meekeyn.hoppevoid.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.meekeyn.hoppevoid.Config;

@EventBusSubscriber(
   modid = "ender_logistics_network"
)
public class ModCommands {
   @SubscribeEvent
   public static void onRegisterCommands(RegisterCommandsEvent event) {
      register(event.getDispatcher());
   }

   private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("PouchCuriosKeep").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)))
            .then(
               Commands.argument("value", BoolArgumentType.bool())
                  .executes(context -> setKeepPouchOnDeath((CommandSourceStack)context.getSource(), BoolArgumentType.getBool(context, "value")))
            )
      );
      dispatcher.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("ender_logistics_network")
                  .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)))
               .then(
                  Commands.literal("getKeepPouchOnDeath")
                     .executes(
                        context -> {
                           ((CommandSourceStack)context.getSource())
                              .sendSuccess(
                                 () -> Component.translatable(
                                       "command.ender_logistics_network.curios_pouch_keep_on_death", new Object[]{Config.curiosPouchKeepOnDeath}
                                    ),
                                 false
                              );
                           return 1;
                        }
                     )
               ))
            .then(Commands.literal("setKeepPouchOnDeath").then(Commands.argument("value", BoolArgumentType.bool()).executes(context -> {
               boolean value = BoolArgumentType.getBool(context, "value");
               return setKeepPouchOnDeath((CommandSourceStack)context.getSource(), value);
            })))
      );
   }

   private static int setKeepPouchOnDeath(CommandSourceStack source, boolean value) {
      Config.setCuriosPouchKeepOnDeath(value);
      source.sendSuccess(() -> Component.translatable("command.ender_logistics_network.curios_pouch_keep_on_death_saved", new Object[]{value}), true);
      return 1;
   }
}
