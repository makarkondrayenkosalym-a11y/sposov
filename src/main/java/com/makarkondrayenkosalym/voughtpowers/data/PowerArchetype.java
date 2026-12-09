package com.makarkondrayenkosalym.voughtpowers.data;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class PowerArchetype {
    private PowerArchetype() {}

    public static String classify(List<PowerSelection> selections) {
        if (selections.isEmpty()) return "НЕИЗВЕСТНЫЙ СУБЪЕКТ";

        Set<String> abilities = new HashSet<>();
        Set<String> packages = new HashSet<>();
        for (PowerSelection selection : selections) {
            if (selection.bundle()) packages.add(selection.id());
            for (PowerEffect effect : selection.effects()) abilities.add(effect.abilityId());
        }

        if (packages.contains("kit_homelander")) return "ВОЗДУШНОЕ ПРЕВОСХОДСТВО";
        if (packages.contains("kit_atrain")) return "СКОРОСТНОЙ СУБЪЕКТ";
        if (packages.contains("kit_soldier_boy")) return "БРОНИРОВАННЫЙ ТЯЖЕЛОВЕС";

        if (abilities.containsAll(Set.of("flight", "laser_eyes", "super_strength")))
            return "СУБЪЕКТ КЛАССА ALPHA";
        if (abilities.containsAll(Set.of("speedster", "dash")))
            return "СКОРОСТНОЙ СУБЪЕКТ";
        if (abilities.containsAll(Set.of("stone_skin", "resistance", "super_strength")))
            return "ЖИВОЙ ТАНК";
        if (abilities.containsAll(Set.of("invisibility", "teleport")))
            return "ПРИЗРАЧНЫЙ СУБЪЕКТ";

        long energy = abilities.stream().filter(id ->
                Set.of("laser_eyes", "electric_burst", "fire_breath", "sonic_scream", "ice_burst").contains(id)).count();
        if (energy >= 3) return "ЭНЕРГЕТИЧЕСКАЯ АНОМАЛИЯ";

        if (abilities.contains("regeneration") && abilities.contains("resistance"))
            return "РЕГЕНЕРИРУЮЩИЙ СОЛДАТ";
        if (abilities.contains("telekinesis") && abilities.contains("gravity_well"))
            return "ПСИХОКИНЕТИЧЕСКАЯ АНОМАЛИЯ";
        if (abilities.contains("storm_call") || (abilities.contains("thunder_strike") && abilities.contains("electric_burst")))
            return "ШТОРМОВОЙ СУБЪЕКТ";
        if (abilities.contains("poison_cloud") && (abilities.contains("regeneration") || abilities.contains("blood_surge")))
            return "БИОХИМИЧЕСКИЙ МУТАНТ";
        if (abilities.contains("phase_shift") && abilities.contains("shadow_step"))
            return "ФАЗОВЫЙ ФАНТОМ";
        if (abilities.contains("berserker") && abilities.contains("super_strength"))
            return "БЕРСЕРК-КЛАСС";

        long mobility = abilities.stream().filter(id ->
                Set.of("flight", "speedster", "dash", "teleport", "jump_boost", "slow_fall").contains(id)).count();
        if (mobility >= 3) return "МАСТЕР МОБИЛЬНОСТИ";
        if (abilities.size() >= 10) return "МУЛЬТИФОРМНЫЙ СУБЪЕКТ";
        if (abilities.size() >= 5) return "УСИЛЕННЫЙ СУБЪЕКТ";
        return "ЭКСПЕРИМЕНТАЛЬНЫЙ СУБЪЕКТ";
    }
}
