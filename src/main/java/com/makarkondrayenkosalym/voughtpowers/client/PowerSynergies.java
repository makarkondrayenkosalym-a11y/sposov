package com.makarkondrayenkosalym.voughtpowers.client;

import com.makarkondrayenkosalym.voughtpowers.data.PowerEffect;
import com.makarkondrayenkosalym.voughtpowers.data.PowerSelection;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Human-readable summaries of combinations that upgrade existing powers. */
public final class PowerSynergies {
    private PowerSynergies() {}

    public static List<String> unlocked(List<PowerSelection> selections) {
        Set<String> ids = new HashSet<>();
        for (PowerSelection selection : selections) {
            for (PowerEffect effect : selection.effects()) ids.add(effect.abilityId());
        }

        List<String> result = new ArrayList<>();
        if (ids.contains("speedster") && ids.contains("super_strength"))
            result.add("КИНЕТИЧЕСКИЙ УДАР: Метеорный удар сильнее в 3 раза.");
        if (ids.contains("flight") && ids.contains("laser_eyes"))
            result.add("ВОЗДУШНЫЙ ОХОТНИК: лазеры бьют дальше и мощнее.");
        if (ids.contains("electric_burst") && ids.contains("storm_call"))
            result.add("ГРОЗОВОЙ РЕЗОНАНС: призыв бури поражает до 7 целей.");
        if (ids.contains("electric_burst") && ids.contains("energy_bolt"))
            result.add("ГРОЗОВАЯ ЛАДОНЬ: энергетический разряд наносит больше урона.");
        if (ids.contains("super_strength") && ids.contains("colossus"))
            result.add("ТИТАНИЧЕСКАЯ СИЛА: прыжок и ударная волна становятся мощнее.");
        if (ids.contains("regeneration") && ids.contains("kinetic_aegis"))
            result.add("ЖИВОЙ ЩИТ: панцирь восстанавливает здоровье при попадании.");
        if (ids.contains("phoenix_core") && ids.contains("fire_breath"))
            result.add("ПЛАМЯ ФЕНИКСА: огненное дыхание становится дальше и жарче.");
        if (ids.contains("colossus") && ids.contains("nova_burst"))
            result.add("ТИТАНИЧЕСКАЯ НОВА: сверхновая получает повышенный урон.");
        if (ids.contains("speedster") && ids.contains("time_stop"))
            result.add("ХРОНООХОТНИК: остановка времени длится дольше.");

        return result;
    }
}
