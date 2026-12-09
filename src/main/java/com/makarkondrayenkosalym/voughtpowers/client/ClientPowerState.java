package com.makarkondrayenkosalym.voughtpowers.client;

import com.makarkondrayenkosalym.voughtpowers.data.PowerEffect;
import com.makarkondrayenkosalym.voughtpowers.data.PowerSelection;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public final class ClientPowerState {
    private static CompoundTag synced = new CompoundTag();
    private static final Set<String> ACTIVE_IDS = Set.of("laser_eyes", "dash", "shockwave", "teleport",
            "fire_breath", "electric_burst", "ice_burst", "invisibility", "heal_pulse", "sonic_scream", "web_shot",
            "telekinesis", "gravity_well", "thunder_strike", "phase_shift", "poison_cloud", "earth_spikes",
            "sonic_boom", "magnetic_pulse", "shadow_step", "blood_surge", "berserker", "storm_call", "super_punch",
            "energy_bolt", "titan_leap", "nova_burst", "time_stop");

    private ClientPowerState() {}

    public static synchronized void set(CompoundTag data) {
        synced = data.copy();
    }

    public static synchronized List<PowerSelection> selections() {
        List<PowerSelection> result = new ArrayList<>();
        ListTag list = synced.getList("Selections", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) result.add(PowerSelection.load(list.getCompound(i)));
        return result;
    }

    public static synchronized boolean hasPendingOffers() {
        return !synced.getList("PendingOffers", Tag.TAG_COMPOUND).isEmpty();
    }

    public static synchronized int maxSelections() {
        return synced.contains("MaxSelections", Tag.TAG_INT)
                ? synced.getInt("MaxSelections") : 15;
    }

    public static synchronized int maxSelections() {
        return synced.contains("MaxSelections", Tag.TAG_INT) ? synced.getInt("MaxSelections") : 15;
    }

    public static synchronized boolean debuffsEnabled() {
        return !synced.contains("DebuffsEnabled", Tag.TAG_BYTE) || synced.getBoolean("DebuffsEnabled");
    }

    public static boolean isActiveAbility(String abilityId) {
        return ACTIVE_IDS.contains(abilityId);
    }

    public static synchronized int timerTicks() {
        return synced.getInt("TimerTicks");
    }

    public static synchronized int choiceTimerTicks() {
        return synced.getInt("ChoiceTimerTicks");
    }

    public static synchronized boolean hasDrawback(String drawbackId) {
        // Old sync packets without this flag retain the original enabled behaviour.
        if (synced.contains("DebuffsEnabled", Tag.TAG_BYTE) && !synced.getBoolean("DebuffsEnabled")) return false;
        ListTag selectionList = synced.getList("Selections", Tag.TAG_COMPOUND);
        for (int i = 0; i < selectionList.size(); i++) {
            ListTag effects = selectionList.getCompound(i).getList("Effects", Tag.TAG_COMPOUND);
            for (int j = 0; j < effects.size(); j++) {
                if (drawbackId.equals(effects.getCompound(j).getString("Drawback"))) return true;
            }
        }
        return false;
    }

    public static synchronized int activeAbilityIndex() {
        return synced.getInt("ActiveAbilityIndex");
    }

    public static synchronized String quickAbilityName(int slot) {
        Set<String> active = new LinkedHashSet<>();
        for (PowerSelection selection : selections()) {
            for (PowerEffect effect : selection.effects()) {
                if (ACTIVE_IDS.contains(effect.abilityId())) active.add(effect.abilityId());
            }
        }
        List<String> ids = List.copyOf(active);
        if (slot < 0 || slot > 1 || ids.size() <= slot) return "—";
        return PowerText.shortAbility(ids.get(slot));
    }

    public static synchronized String activeAbilityName() {
        Set<String> active = new LinkedHashSet<>();
        for (PowerSelection selection : selections()) {
            for (PowerEffect effect : selection.effects()) {
                if (ACTIVE_IDS.contains(effect.abilityId())) active.add(effect.abilityId());
            }
        }
        if (active.isEmpty()) return "Нет активной силы";
        List<String> ids = List.copyOf(active);
        return PowerText.ability(ids.get(Math.floorMod(activeAbilityIndex(), ids.size())));
    }
}
