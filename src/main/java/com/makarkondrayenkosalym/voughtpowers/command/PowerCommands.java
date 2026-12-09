package com.makarkondrayenkosalym.voughtpowers.command;

import com.makarkondrayenkosalym.voughtpowers.config.VoughtConfig;
import com.makarkondrayenkosalym.voughtpowers.data.PowerCapabilities;
import com.makarkondrayenkosalym.voughtpowers.data.PowerData;
import com.makarkondrayenkosalym.voughtpowers.data.PowerArchetype;
import com.makarkondrayenkosalym.voughtpowers.data.PowerRuntime;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class PowerCommands {
    @SubscribeEvent
    public void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("powers")
                .then(Commands.literal("interval")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> {
                            context.getSource().sendSuccess(() -> Component.literal(
                                    "§b[VOUGHT] Текущий интервал: " + VoughtConfig.INTERVAL_SECONDS.get()
                                            + " сек. Используй /powers interval <10-3600> для изменения."), false);
                            return 1;
                        })
                        .then(Commands.argument("seconds", com.mojang.brigadier.arguments.IntegerArgumentType.integer(10, 3600))
                                .executes(context -> {
                                    int seconds = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "seconds");
                                    VoughtConfig.INTERVAL_SECONDS.set(seconds);
                                    VoughtConfig.INTERVAL_SECONDS.save();
                                    for (ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
                                        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(PowerData::resetTimer);
                                    }
                                    context.getSource().sendSuccess(() -> Component.literal("§b[VOUGHT] Интервал выбора установлен: " + seconds + " сек. Таймеры игроков обновлены."), true);
                                    return 1;
                                })))
                .then(Commands.literal("open")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    PowerRuntime.openChoice(player);
                    return 1;
                }))
                .then(Commands.literal("clear").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    PowerRuntime.clear(player);
                    return 1;
                }))
                .then(Commands.literal("list").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
                        player.sendSystemMessage(Component.literal("§b§lVOUGHT PROFILE §7(" + data.selections().size() + "/15)"));
                        player.sendSystemMessage(Component.literal("§6Тип субъекта: §f" + PowerArchetype.classify(data.selections())));
                        if (data.selections().isEmpty()) {
                            player.sendSystemMessage(Component.literal("§7Пока нет полученных способностей."));
                        } else {
                            for (int i = 0; i < data.selections().size(); i++) {
                                var selection = data.selections().get(i);
                                player.sendSystemMessage(Component.literal("§7" + (i + 1) + ". §f" + selection.title()
                                        + " §8[" + selection.rarity().displayName() + "]"));
                            }
                        }
                    });
                    return 1;
                }))
                .then(Commands.literal("help").executes(context -> {
                    context.getSource().sendSuccess(() -> Component.literal(
                            "§b/powers open §7— открыть выбор; §b/powers list §7— профиль; §b/powers clear §7— сбросить; §b/powers interval §7— текущий интервал; §b/powers interval <10-3600> §7— изменить интервал (OP)."), false);
                    return 1;
                })));
    }
}
