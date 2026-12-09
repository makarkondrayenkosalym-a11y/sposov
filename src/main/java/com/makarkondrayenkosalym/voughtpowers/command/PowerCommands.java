package com.makarkondrayenkosalym.voughtpowers.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.makarkondrayenkosalym.voughtpowers.config.VoughtConfig;
import com.makarkondrayenkosalym.voughtpowers.data.PowerArchetype;
import com.makarkondrayenkosalym.voughtpowers.data.PowerCapabilities;
import com.makarkondrayenkosalym.voughtpowers.data.PowerData;
import com.makarkondrayenkosalym.voughtpowers.data.PowerRuntime;
import com.makarkondrayenkosalym.voughtpowers.engine.PowerEngine;
import com.makarkondrayenkosalym.voughtpowers.network.ModNetwork;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class PowerCommands {
    @SubscribeEvent
    public void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("powers")
                .then(intervalCommand("interval"))
                .then(intervalCommand("timer"))
                .then(hasteIntervalCommand())
                .then(debuffsCommand())
                .then(limitCommand())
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
                        player.sendSystemMessage(Component.literal("§b§lVOUGHT PROFILE §7(" + data.selections().size() + "/" + (VoughtConfig.MAX_SELECTIONS.get() == 0 ? "∞" : VoughtConfig.MAX_SELECTIONS.get()) + ")"));
                        player.sendSystemMessage(Component.literal("§6Тип субъекта: §f" + PowerArchetype.classify(data.selections())));
                        if (data.selections().isEmpty()) {
                            player.sendSystemMessage(Component.literal("§7Пока нет полученных способностей."));
                        } else {
                            int shown = Math.min(12, data.selections().size());
                            for (int i = 0; i < shown; i++) {
                                var selection = data.selections().get(i);
                                player.sendSystemMessage(Component.literal("§7" + (i + 1) + ". §f" + selection.title()
                                        + " §8[" + selection.rarity().displayName() + "]"));
                            }
                            if (data.selections().size() > shown) {
                                player.sendSystemMessage(Component.literal("§7И ещё "
                                        + (data.selections().size() - shown)
                                        + " сил. Нажми §fV§7, чтобы открыть категории и страницы досье."));
                            } else {
                                player.sendSystemMessage(Component.literal("§7Нажми §fV§7, чтобы открыть досье."));
                            }
                        }
                    });
                    return 1;
                }))
                .then(Commands.literal("help").executes(context -> {
                    context.getSource().sendSuccess(() -> Component.literal(
                            "§b/powers open §7— открыть выбор; §b/powers list §7— профиль; §b/powers clear §7— сбросить; "
                                    + "§b/powers interval §7или §b/powers timer §7— показать интервал; "
                                    + "§b/powers interval <10-3600> §7— изменить интервал выбора в секундах (OP); "
                                    + "§b/powers hasteinterval <5-200> §7— частота обновления Спешки в тиках (OP); "
                                    + "§b/powers debuffs <on|off|toggle> §7— включить или отключить дебаффы (OP); "
                                    + "§b/powers limit <0-500> §7— изменить лимит способностей, 0 = без лимита (OP); "
                                    + "§7Клавиши: G — переключить силу, R — активировать выбранную, Z/X — быстрые слоты."), false);
                    return 1;
                })));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> debuffsCommand() {
        return Commands.literal("debuffs")
                .requires(source -> source.hasPermission(2))
                .executes(context -> {
                    boolean enabled = VoughtConfig.DEBUFFS_ENABLED.get();
                    context.getSource().sendSuccess(() -> Component.literal(
                            "§b[VOUGHT] Дебаффы сейчас: " + (enabled ? "§cВКЛЮЧЕНЫ" : "§aОТКЛЮЧЕНЫ")
                                    + "§7. Используй /powers debuffs on|off|toggle."), false);
                    return 1;
                })
                .then(Commands.literal("on").executes(context -> setDebuffs(context.getSource(), true)))
                .then(Commands.literal("off").executes(context -> setDebuffs(context.getSource(), false)))
                .then(Commands.literal("toggle").executes(context ->
                        setDebuffs(context.getSource(), !VoughtConfig.DEBUFFS_ENABLED.get())));
    }

    private static int setDebuffs(CommandSourceStack source, boolean enabled) {
        VoughtConfig.DEBUFFS_ENABLED.set(enabled);
        VoughtConfig.DEBUFFS_ENABLED.save();
        for (ServerPlayer player : source.getServer().getPlayerList().getPlayers()) {
            player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data ->
                    ModNetwork.sync(player, data.serializeNBT()));
        }
        source.sendSuccess(() -> Component.literal(
                "§b[VOUGHT] Дебаффы " + (enabled ? "§aвключены" : "§cотключены")
                        + "§7 для всех игроков. Настройка сохранена."), true);
        return 1;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> limitCommand() {
        return Commands.literal("limit")
                .requires(source -> source.hasPermission(2))
                .executes(context -> {
                    int limit = VoughtConfig.MAX_SELECTIONS.get();
                    context.getSource().sendSuccess(() -> Component.literal(
                            "§b[VOUGHT] Лимит способностей: " + (limit == 0 ? "§aБЕЗ ОГРАНИЧЕНИЯ" : "§e" + limit)
                                    + "§7. Изменить: /powers limit <0-500> (0 = без лимита)."), false);
                    return 1;
                })
                .then(Commands.argument("amount", IntegerArgumentType.integer(0, 500))
                        .executes(context -> {
                            int amount = IntegerArgumentType.getInteger(context, "amount");
                            VoughtConfig.MAX_SELECTIONS.set(amount);
                            VoughtConfig.MAX_SELECTIONS.save();
                            for (ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
                                player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
                                    data.trimToConfiguredLimit();
                                    ModNetwork.sync(player, data.serializeNBT());
                                });
                            }
                            context.getSource().sendSuccess(() -> Component.literal(
                                    "§b[VOUGHT] Лимит способностей установлен: "
                                            + (amount == 0 ? "§aБЕЗ ОГРАНИЧЕНИЯ" : "§e" + amount)
                                            + "§7. Настройка применена и сохранена."), true);
                            return 1;
                        }));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> hasteIntervalCommand() {
        return Commands.literal("hasteinterval")
                .requires(source -> source.hasPermission(2))
                .executes(context -> {
                    int ticks = VoughtConfig.HASTE_REFRESH_TICKS.get();
                    String seconds = String.format(java.util.Locale.ROOT, "%.2f", ticks / 20.0D);
                    context.getSource().sendSuccess(() -> Component.literal(
                            "§b[VOUGHT] Спешка обновляется каждые " + ticks + " тиков (" + seconds
                                    + " сек.). Изменить: /powers hasteinterval <5-200>."), false);
                    return 1;
                })
                .then(Commands.argument("ticks", IntegerArgumentType.integer(5, 200))
                        .executes(context -> {
                            int ticks = IntegerArgumentType.getInteger(context, "ticks");
                            VoughtConfig.HASTE_REFRESH_TICKS.set(ticks);
                            VoughtConfig.HASTE_REFRESH_TICKS.save();
                            for (ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
                                player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data ->
                                        PowerEngine.refreshHasteNow(player, data));
                            }
                            String seconds = String.format(java.util.Locale.ROOT, "%.2f", ticks / 20.0D);
                            context.getSource().sendSuccess(() -> Component.literal(
                                    "§b[VOUGHT] Частота обновления Спешки: " + ticks + " тиков ("
                                            + seconds + " сек.). Настройка применена."), true);
                            return 1;
                        }));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> intervalCommand(String name) {
        return Commands.literal(name)
                .requires(source -> source.hasPermission(2))
                .executes(context -> {
                    context.getSource().sendSuccess(() -> Component.literal(
                            "§b[VOUGHT] Следующий выбор: каждые " + VoughtConfig.INTERVAL_SECONDS.get()
                                    + " сек. Изменить: /powers " + name + " <10-3600>."), false);
                    return 1;
                })
                .then(Commands.argument("seconds", IntegerArgumentType.integer(10, 3600))
                        .executes(context -> {
                            int seconds = IntegerArgumentType.getInteger(context, "seconds");
                            VoughtConfig.INTERVAL_SECONDS.set(seconds);
                            VoughtConfig.INTERVAL_SECONDS.save();
                            for (ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
                                player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(PowerData::resetTimer);
                            }
                            context.getSource().sendSuccess(() -> Component.literal(
                                    "§b[VOUGHT] Интервал выбора установлен: " + seconds
                                            + " сек. Таймеры игроков обновлены."), true);
                            return 1;
                        }));
    }
}
