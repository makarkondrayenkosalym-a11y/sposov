package com.makarkondrayenkosalym.voughtpowers.data;

import com.makarkondrayenkosalym.voughtpowers.network.ModNetwork;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class PowerRuntime {
    private PowerRuntime() {}

    public static boolean hasPending(ServerPlayer player) {
        return player.getCapability(PowerCapabilities.PLAYER_POWER)
                .map(data -> !data.pendingOffers().isEmpty())
                .orElse(false);
    }

    public static void resendPending(ServerPlayer player) {
        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            List<PowerOffer> offers = data.pendingOffers();
            if (!offers.isEmpty()) ModNetwork.openChoice(player, offers);
        });
    }

    public static void openChoice(ServerPlayer player) {
        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            List<PowerOffer> pending = data.pendingOffers();
            if (!pending.isEmpty()) {
                ModNetwork.openChoice(player, pending);
                return;
            }

            List<PowerOffer> offers = PowerCatalog.generate(player.getRandom(), data);
            if (offers.isEmpty()) return;

            data.setPendingOffers(offers);
            data.setTimerTicks(0);
            data.setChoiceTimerTicks(10 * 20);
            ModNetwork.sync(player, data.serializeNBT());
            ModNetwork.openChoice(player, data.pendingOffers());
        });
    }

    public static void chooseRandom(ServerPlayer player) {
        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            List<PowerOffer> offers = data.pendingOffers();
            if (!offers.isEmpty()) choose(player, player.getRandom().nextInt(offers.size()), true);
        });
    }

    public static void choose(ServerPlayer player, int index) {
        choose(player, index, false);
    }

    private static void choose(ServerPlayer player, int index, boolean automatic) {
        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            List<PowerOffer> offers = data.pendingOffers();
            if (offers.isEmpty() || index < 0 || index >= offers.size()) return;

            PowerOffer chosen = offers.get(index);
            data.add(chosen.toSelection());
            data.clearPendingOffers();
            data.resetTimer();

            ModNetwork.sync(player, data.serializeNBT());
            player.sendSystemMessage(Component.literal(automatic
                    ? "§e[VOUGHT] Время вышло! Автоматически выбрана сыворотка: §f" + chosen.title()
                    : "§b[VOUGHT] §fСыворотка принята: §e" + chosen.title()));
            player.sendSystemMessage(Component.literal("§7Выборов в профиле: §f"
                    + data.selections().size() + "/15"));
        });
    }

    public static void clear(ServerPlayer player) {
        com.makarkondrayenkosalym.voughtpowers.engine.PowerEngine.clearCooldowns(player);
        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            data.clear();
            ModNetwork.sync(player, data.serializeNBT());
            player.sendSystemMessage(Component.literal("§c[VOUGHT] Профиль суперспособностей очищен."));
        });
    }
}
