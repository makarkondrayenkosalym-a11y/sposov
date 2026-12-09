package com.makarkondrayenkosalym.voughtpowers.client;

import java.util.Map;

public final class PowerText {
    private static final Map<String, String> ABILITIES = Map.ofEntries(
            Map.entry("laser_eyes", "Лазерные глаза"),
            Map.entry("flight", "Полёт"),
            Map.entry("super_strength", "Сверхсила"),
            Map.entry("speedster", "Сверхскорость"),
            Map.entry("regeneration", "Регенерация"),
            Map.entry("stone_skin", "Каменная кожа"),
            Map.entry("dash", "Сверхрывок"),
            Map.entry("shockwave", "Ударная волна"),
            Map.entry("teleport", "Телепортация"),
            Map.entry("fire_breath", "Огненное дыхание"),
            Map.entry("electric_burst", "Электрический разряд"),
            Map.entry("ice_burst", "Ледяной импульс"),
            Map.entry("invisibility", "Невидимость"),
            Map.entry("heal_pulse", "Импульс лечения"),
            Map.entry("sonic_scream", "Звуковой крик"),
            Map.entry("night_vision", "Ночное зрение"),
            Map.entry("water_breathing", "Подводное дыхание"),
            Map.entry("jump_boost", "Усиленный прыжок"),
            Map.entry("haste", "Ускоренная добыча"),
            Map.entry("resistance", "Повышенная стойкость"),
            Map.entry("slow_fall", "Мягкое падение"),
            Map.entry("web_shot", "Паутинный выстрел")
    );

    private static final Map<String, String> DRAWBACKS = Map.ofEntries(
            Map.entry("no_trade", "запрет торговли с жителями"),
            Map.entry("no_crafting", "нельзя пользоваться верстаком"),
            Map.entry("fall_vulnerability", "двойной урон от падения"),
            Map.entry("fragile_bones", "хрупкие кости"),
            Map.entry("narcolepsy", "приступ сна каждые 5 минут"),
            Map.entry("blindness_spasms", "приступы слепоты"),
            Map.entry("door_lock", "нельзя открывать двери"),
            Map.entry("chronic_hunger", "голод расходуется быстрее"),
            Map.entry("weak_lungs", "урон при нахождении под водой"),
            Map.entry("sunlight_sickness", "солнечные ожоги"),
            Map.entry("water_weakness", "слабость и урон в воде"),
            Map.entry("no_shield", "нельзя пользоваться щитом"),
            Map.entry("no_beds", "нельзя спать в кровати"),
            Map.entry("teleport_sickness", "приступы дезориентации"),
            Map.entry("temperature_sensitivity", "слабость под дождём"),
            Map.entry("slow_mining", "скорость добычи снижена"),
            Map.entry("migraine", "приступы мигрени"),
            Map.entry("short_sight", "периодическое затемнение"),
            Map.entry("no_bows", "нельзя использовать лук и арбалет"),
            Map.entry("fragile_body", "получаемый урон увеличен на 35%")
    );

    private static final Map<String, String> SHORT_ABILITIES = Map.ofEntries(
            Map.entry("laser_eyes", "Лазеры"), Map.entry("flight", "Полёт"),
            Map.entry("super_strength", "Сверхсила"), Map.entry("speedster", "Скорость"),
            Map.entry("regeneration", "Регенерация"), Map.entry("stone_skin", "Каменная кожа"),
            Map.entry("dash", "Рывок"), Map.entry("shockwave", "Ударная волна"),
            Map.entry("teleport", "Телепорт"), Map.entry("fire_breath", "Огненное дыхание"),
            Map.entry("electric_burst", "Молния"), Map.entry("ice_burst", "Лёд"),
            Map.entry("invisibility", "Невидимость"), Map.entry("heal_pulse", "Лечение"),
            Map.entry("sonic_scream", "Звуковой крик"), Map.entry("night_vision", "Ночное зрение"),
            Map.entry("water_breathing", "Дыхание под водой"), Map.entry("jump_boost", "Прыжок"),
            Map.entry("haste", "Быстрая добыча"), Map.entry("resistance", "Стойкость"),
            Map.entry("slow_fall", "Мягкое падение"), Map.entry("web_shot", "Паутина")
    );

    private static final Map<String, String> SHORT_DRAWBACKS = Map.ofEntries(
            Map.entry("no_trade", "нет торговли"), Map.entry("no_crafting", "нет верстака"),
            Map.entry("fall_vulnerability", "падение x2"), Map.entry("fragile_bones", "хрупкие кости"),
            Map.entry("narcolepsy", "приступ сна"), Map.entry("blindness_spasms", "слепота"),
            Map.entry("door_lock", "нет дверей"), Map.entry("chronic_hunger", "голод x2"),
            Map.entry("weak_lungs", "слабые лёгкие"), Map.entry("sunlight_sickness", "ожог на солнце"),
            Map.entry("water_weakness", "слабость в воде"), Map.entry("no_shield", "нет щита"),
            Map.entry("no_beds", "нет кровати"), Map.entry("teleport_sickness", "дезориентация"),
            Map.entry("temperature_sensitivity", "дождь замедляет"), Map.entry("slow_mining", "медленная добыча"),
            Map.entry("migraine", "мигрень"), Map.entry("short_sight", "затемнение"),
            Map.entry("no_bows", "нет лука"), Map.entry("fragile_body", "урон +35%")
    );

    private PowerText() {}

    public static String ability(String id) { return ABILITIES.getOrDefault(id, pretty(id)); }
    public static String drawback(String id) { return DRAWBACKS.getOrDefault(id, pretty(id)); }
    public static String shortAbility(String id) { return SHORT_ABILITIES.getOrDefault(id, pretty(id)); }
    public static String shortDrawback(String id) { return SHORT_DRAWBACKS.getOrDefault(id, pretty(id)); }

    private static String pretty(String id) {
        String[] parts = id.replace('_', ' ').split(" ");
        StringBuilder out = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (out.length() > 0) out.append(' ');
            out.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return out.toString();
    }
}
