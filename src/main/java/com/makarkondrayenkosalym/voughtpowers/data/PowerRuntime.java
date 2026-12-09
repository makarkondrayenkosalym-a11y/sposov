package com.makarkondrayenkosalym.voughtpowers.data;

import com.makarkondrayenkosalym.voughtpowers.network.ModNetwork;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class PowerRuntime {
    private static final Map<UUID, List<PowerOffer>> PENDING = new ConcurrentHashMap<>();

    private PowerRuntime() {}

    public static boolean hasPending(ServerPlayer player) {
        return PENDING.containsKey(player.getUUID());
    }

    public static void resendPending(ServerPlayer player) {
        List<PowerOffer> offers = PENDING.get(player.getUUID());
        if (offers != null && !offers.isEmpty()) ModNetwork.openChoice(player, offers);
    }

    public static void openChoice(ServerPlayer player) {
        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            List<PowerOffer> offers = PowerCatalog.generate(player.getRandom(), data);
            if (offers.isEmpty()) return;
            PENDING.put(player.getUUID(), offers);
            data.setTimerTicks(0);
            ModNetwork.sync(player, data.serializeNBT());
            ModNetwork.openChoice(player, offers);
        });
    }

    public static void choose(ServerPlayer player, int index) {
        List<PowerOffer> offers = PENDING.get(player.getUUID());
        if (offers == null || index < 0 || index >= offers.size()) return;

        PowerOffer chosen = offers.get(index);
        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            data.add(chosen.toSelection());
            data.resetTimer();
            PENDING.remove(player.getUUID());
            ModNetwork.sync(player, data.serializeNBT());
            player.sendSystemMessage(Component.literal("§b[VOUGHT] §fСыворотка принята: §e" + chosen.title()));
            player.sendSystemMessage(Component.literal("§7Выборов в профиле: §f" + data.selections().size() + "/15"));
        });
    }

    public static void clear(ServerPlayer player) {
        PENDING.remove(player.getUUID());
        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            data.clear();
            ModNetwork.sync(player, data.serializeNBT());
            player.sendSystemMessage(Component.literal("§c[VOUGHT] Профиль суперспособностей очищен."));
        });
    }
}
