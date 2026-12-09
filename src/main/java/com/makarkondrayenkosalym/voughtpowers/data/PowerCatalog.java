package com.makarkondrayenkosalym.voughtpowers.data;

import com.makarkondrayenkosalym.voughtpowers.config.VoughtConfig;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.util.RandomSource;

public final class PowerCatalog {
    private static final List<PowerOffer> INDIVIDUALS = List.of(
            one("laser_eyes", "Лазерные глаза", "Выпускай мощный луч из глаз. Активируется клавишей способности.", PowerRarity.EPIC, "narcolepsy"),
            one("flight", "Полёт", "Летай в любом направлении примерно в 30 раз быстрее обычной скорости полёта.", PowerRarity.EPIC, "door_lock"),
            one("super_strength", "Сверхсила", "Удары наносят огромный урон; вместе со сверхскоростью открывается кинетический удар.", PowerRarity.RARE, "no_crafting"),
            one("speedster", "Сверхскорость", "Двигайся примерно в 30 раз быстрее обычного игрока. Сочетается со сверхсилой.", PowerRarity.RARE, "fall_vulnerability"),
            one("regeneration", "Регенерация", "Постепенно восстанавливай здоровье.", PowerRarity.RARE, "chronic_hunger"),
            one("stone_skin", "Каменная кожа", "Снижение входящего урона.", PowerRarity.RARE, "weak_lungs"),
            one("dash", "Сверхрывок", "Мощный рывок вперёд.", PowerRarity.COMMON, "fragile_bones"),
            one("shockwave", "Ударная волна", "Отбрось ближайших врагов ударом по земле.", PowerRarity.RARE, "no_shield"),
            one("teleport", "Короткая телепортация", "Переместись в направлении взгляда.", PowerRarity.EPIC, "teleport_sickness"),
            one("fire_breath", "Огненное дыхание", "Подожги существ перед собой.", PowerRarity.RARE, "sunlight_sickness"),
            one("electric_burst", "Электрический разряд", "Поражай ближайших врагов электричеством.", PowerRarity.RARE, "water_weakness"),
            one("ice_burst", "Ледяной импульс", "Замедли существ вокруг себя.", PowerRarity.COMMON, "temperature_sensitivity"),
            one("invisibility", "Невидимость", "Стань невидимым на короткое время.", PowerRarity.EPIC, "no_trade"),
            one("heal_pulse", "Импульс восстановления", "Мгновенно восстанови часть здоровья.", PowerRarity.COMMON, "no_beds"),
            one("sonic_scream", "Звуковой крик", "Оглуши существ мощной звуковой волной.", PowerRarity.RARE, "migraine"),
            one("night_vision", "Ночное зрение", "Постоянное ночное зрение.", PowerRarity.COMMON, "blindness_spasms"),
            one("water_breathing", "Подводное дыхание", "Дыши под водой.", PowerRarity.COMMON, "sunlight_sickness"),
            one("jump_boost", "Усиленный прыжок", "Прыгай на высоту многоэтажного дома; Прыжок титана даёт ещё более мощный рывок вверх.", PowerRarity.COMMON, "fragile_bones"),
            one("haste", "Ускоренная добыча", "Быстрее добывай блоки.", PowerRarity.COMMON, "chronic_hunger"),
            one("resistance", "Повышенная стойкость", "Постоянно получай меньше урона.", PowerRarity.EPIC, "chronic_hunger"),
            one("slow_fall", "Мягкое падение", "Замедленное падение и снижение риска разбиться.", PowerRarity.COMMON, "short_sight"),
            one("web_shot", "Паутинный выстрел", "Замедли цель плотной энергетической паутиной.", PowerRarity.RARE, "no_bows"),
            one("telekinesis", "Телекинез", "Отбрось существ перед собой силой мысли.", PowerRarity.EPIC, "no_container"),
            one("gravity_well", "Гравитационная яма", "Стяни ближайших существ к точке перед собой.", PowerRarity.EPIC, "vertigo"),
            one("thunder_strike", "Громовой удар", "Обрушь молнию на место, куда смотришь.", PowerRarity.RARE, "electrical_sensitivity"),
            one("phase_shift", "Фазовый сдвиг", "На короткое время стань почти неуязвимым и невидимым.", PowerRarity.EPIC, "fragile_body"),
            one("poison_cloud", "Ядовитое облако", "Окружи себя облаком яда.", PowerRarity.RARE, "weak_lungs"),
            one("earth_spikes", "Каменные шипы", "Подними шипы земли вокруг себя и рани врагов.", PowerRarity.RARE, "slow_mining"),
            one("sonic_boom", "Звуковой взрыв", "Выпусти направленную волну, отбрасывающую противников.", PowerRarity.RARE, "migraine"),
            one("magnetic_pulse", "Магнитный импульс", "Притяни ближайших существ и сбей их с ног.", PowerRarity.EPIC, "armor_weight"),
            one("shadow_step", "Теневой шаг", "Мгновенно сместись вперёд коротким рывком.", PowerRarity.RARE, "short_sight"),
            one("blood_surge", "Кровавый прилив", "Восстанови здоровье за счёт жизненной энергии вокруг.", PowerRarity.EPIC, "fragile_body"),
            one("berserker", "Режим берсерка", "Временно получай огромную силу и скорость.", PowerRarity.EPIC, "no_trade"),
            one("glacier_armor", "Ледяная броня", "Пассивно снижай входящий урон и замедляй нападающих.", PowerRarity.RARE, "fire_vulnerability"),
            one("predator_sense", "Чутьё хищника", "Пассивно ощущай опасность и лучше видь в темноте.", PowerRarity.RARE, "blindness_spasms"),
            one("storm_call", "Призыв бури", "Вызывай молнии вокруг себя.", PowerRarity.EPIC, "water_weakness"),
            one("kinetic_aegis", "Кинетический панцирь", "Пассивно поглощай 40% любого входящего урона и отбрасывай атакующего.", PowerRarity.EPIC, "no_trade"),
            one("super_punch", "Метеорный удар", "Нанеси мощный прямой удар по ближайшей цели перед собой и отбрось её на несколько блоков.", PowerRarity.EPIC, "fragile_body"),
            one("energy_bolt", "Энергетический разряд", "Выстрели сфокусированным электрическим зарядом прямо из ладони на расстояние до 34 блоков.", PowerRarity.EPIC, "electrical_sensitivity"),
            one("titan_leap", "Прыжок титана", "Взлети вверх мощным прыжком на десятки блоков, оставляя за собой ударную волну.", PowerRarity.EPIC, "fall_vulnerability"),
            one("nova_burst", "Сверхновая", "Выпусти огромную энергетическую волну вокруг себя, нанося урон и отбрасывая врагов.", PowerRarity.LEGENDARY, "fragile_body"),
            one("time_stop", "Остановка времени", "На несколько секунд заморозь существ вокруг себя.", PowerRarity.LEGENDARY, "migraine"),
            one("colossus", "Колосс", "Получи дополнительные сердца, огромную физическую силу и повышенную защиту.", PowerRarity.LEGENDARY, "chronic_hunger"),
            one("phoenix_core", "Ядро феникса", "Восстанавливай здоровье, не гори и окружи себя пламенной аурой.", PowerRarity.EPIC, "water_weakness")
    );

    private static final List<PowerOffer> KITS = List.of(
            new PowerOffer("kit_homelander", "КОМПЛЕКТ: ХОУМЛЕНДЕР",
                    "Экспериментальный профиль Воут: полёт, лазеры, сверхсила и прочная кожа. Каждая сила имеет отдельный побочный эффект.",
                    PowerRarity.LEGENDARY, true, List.of(
                    new PowerEffect("laser_eyes", "blindness_spasms"),
                    new PowerEffect("flight", "door_lock"),
                    new PowerEffect("super_strength", "no_crafting"),
                    new PowerEffect("stone_skin", "chronic_hunger"))),
            new PowerOffer("kit_atrain", "КОМПЛЕКТ: A-TRAIN",
                    "Сверхскорость, рывок, усиленный прыжок и ускоренная добыча. Организм не выдерживает постоянную перегрузку.",
                    PowerRarity.LEGENDARY, true, List.of(
                    new PowerEffect("speedster", "fall_vulnerability"),
                    new PowerEffect("dash", "fragile_bones"),
                    new PowerEffect("jump_boost", "short_sight"),
                    new PowerEffect("haste", "chronic_hunger"))),
            new PowerOffer("kit_soldier_boy", "КОМПЛЕКТ: СОЛДАТИК",
                    "Тяжёлая броня организма, сверхсила и разрушительный удар. Побочные эффекты затрагивают координацию и выносливость.",
                    PowerRarity.LEGENDARY, true, List.of(
                    new PowerEffect("super_strength", "no_trade"),
                    new PowerEffect("stone_skin", "weak_lungs"),
                    new PowerEffect("shockwave", "narcolepsy"),
                    new PowerEffect("resistance", "no_shield"))),
            new PowerOffer("kit_thor", "КОМПЛЕКТ: ТОР",
                    "Повелитель грома: молнии, полёт, ударная волна и стойкость. Сила электричества делает организм нестабильным.",
                    PowerRarity.LEGENDARY, true, List.of(
                    new PowerEffect("electric_burst", "water_weakness"),
                    new PowerEffect("flight", "door_lock"),
                    new PowerEffect("shockwave", "chronic_hunger"),
                    new PowerEffect("resistance", "no_trade"))),
            new PowerOffer("kit_hulk", "КОМПЛЕКТ: ХАЛК",
                    "Экстремальная физическая мутация: сила, каменная кожа, регенерация и разрушительные удары.",
                    PowerRarity.LEGENDARY, true, List.of(
                    new PowerEffect("super_strength", "fragile_bones"),
                    new PowerEffect("stone_skin", "no_crafting"),
                    new PowerEffect("shockwave", "narcolepsy"),
                    new PowerEffect("regeneration", "weak_lungs"))),
            new PowerOffer("kit_spider", "КОМПЛЕКТ: ПАУК",
                    "Паучьи рефлексы, сверхпрыжки, рывки и паутинные выстрелы. Координация и равновесие страдают.",
                    PowerRarity.LEGENDARY, true, List.of(
                    new PowerEffect("web_shot", "no_bows"),
                    new PowerEffect("jump_boost", "fall_vulnerability"),
                    new PowerEffect("speedster", "migraine"),
                    new PowerEffect("dash", "no_shield"))),
            new PowerOffer("kit_wolverine", "КОМПЛЕКТ: РОСОМАХА",
                    "Мутант с ускоренной регенерацией, мощной мускулатурой и повышенной стойкостью.",
                    PowerRarity.LEGENDARY, true, List.of(
                    new PowerEffect("regeneration", "chronic_hunger"),
                    new PowerEffect("super_strength", "fragile_body"),
                    new PowerEffect("resistance", "no_beds"),
                    new PowerEffect("speedster", "water_weakness"))),
            new PowerOffer("kit_strange", "КОМПЛЕКТ: МАГ",
                    "Пространственная аномалия: телепортация, невидимость, замедление и мягкое падение.",
                    PowerRarity.LEGENDARY, true, List.of(
                    new PowerEffect("teleport", "teleport_sickness"),
                    new PowerEffect("invisibility", "blindness_spasms"),
                    new PowerEffect("slow_fall", "short_sight"),
                    new PowerEffect("ice_burst", "no_crafting"))),
            new PowerOffer("kit_iron_man", "КОМПЛЕКТ: ЖЕЛЕЗНЫЙ ЧЕЛОВЕК",
                    "Высокотехнологичный боевой профиль: полёт, энергетические выстрелы и усиленная защита.",
                    PowerRarity.LEGENDARY, true, List.of(
                    new PowerEffect("flight", "door_lock"),
                    new PowerEffect("laser_eyes", "no_trade"),
                    new PowerEffect("resistance", "weak_lungs"),
                    new PowerEffect("electric_burst", "no_shield"))),
            new PowerOffer("kit_storm", "КОМПЛЕКТ: ШТОРМ",
                    "Контроль стихий: молнии, ледяные импульсы, полёт и управление падением.",
                    PowerRarity.LEGENDARY, true, List.of(
                    new PowerEffect("electric_burst", "water_weakness"),
                    new PowerEffect("ice_burst", "chronic_hunger"),
                    new PowerEffect("flight", "no_beds"),
                    new PowerEffect("slow_fall", "migraine"))),
            new PowerOffer("kit_black_noir", "КОМПЛЕКТ: ЧЁРНЫЙ НУАР",
                    "Скрытность, скорость и восстановление. Экспериментальная нервная система даёт тяжёлые сбои.",
                    PowerRarity.LEGENDARY, true, List.of(
                    new PowerEffect("invisibility", "blindness_spasms"),
                    new PowerEffect("dash", "fragile_bones"),
                    new PowerEffect("regeneration", "sunlight_sickness"),
                    new PowerEffect("speedster", "no_bows"))),
            new PowerOffer("kit_maeve", "КОМПЛЕКТ: КОРОЛЕВА МЭЙВ",
                    "Боевая сверхчеловеческая сила, прочность, прыжки и стойкость.",
                    PowerRarity.LEGENDARY, true, List.of(
                    new PowerEffect("super_strength", "no_trade"),
                    new PowerEffect("stone_skin", "no_beds"),
                    new PowerEffect("jump_boost", "fragile_bones"),
                    new PowerEffect("resistance", "slow_mining"))),
            new PowerOffer("kit_stormfront", "КОМПЛЕКТ: ШТОРМФРОНТ",
                    "Жестокий воздушный боец с электрическими атаками, полётом и сверхпрочностью.",
                    PowerRarity.LEGENDARY, true, List.of(
                    new PowerEffect("electric_burst", "water_weakness"),
                    new PowerEffect("flight", "no_trade"),
                    new PowerEffect("resistance", "sunlight_sickness"),
                    new PowerEffect("fire_breath", "no_shield"))),
            new PowerOffer("kit_starlight", "КОМПЛЕКТ: ЗВЁЗДНЫЙ СВЕТ",
                    "Поглощение энергии, ослепляющие вспышки, лечение и ночное зрение.",
                    PowerRarity.LEGENDARY, true, List.of(
                    new PowerEffect("electric_burst", "chronic_hunger"),
                    new PowerEffect("heal_pulse", "no_crafting"),
                    new PowerEffect("night_vision", "blindness_spasms"),
                    new PowerEffect("shockwave", "migraine")))    );

    private PowerCatalog() {}

    private static PowerOffer one(String id, String title, String description, PowerRarity rarity, String drawback) {
        return new PowerOffer(id, title, description, rarity, false, List.of(new PowerEffect(id, drawback)));
    }

    public static List<PowerOffer> generate(RandomSource random, PowerData data) {
        int count = random.nextDouble() < VoughtConfig.THREE_CHOICE_CHANCE.get() ? 3 : 2;
        List<PowerOffer> result = new ArrayList<>();
        Set<String> used = new HashSet<>();
        Set<String> usedAbilities = new HashSet<>();
        boolean kitAllowed = data.choicesMade() >= 2 && random.nextDouble() < VoughtConfig.KIT_CHANCE.get();

        for (int i = 0; i < count; i++) {
            PowerOffer chosen = null;
            if (kitAllowed && result.stream().noneMatch(PowerOffer::bundle)) {
                List<PowerOffer> availableKits = KITS.stream()
                        .filter(o -> !data.hasSelection(o.id()) && !used.contains(o.id())
                                && o.effects().stream().noneMatch(effect -> data.hasAbility(effect.abilityId())
                                        || usedAbilities.contains(effect.abilityId()))).toList();
                if (!availableKits.isEmpty()) {
                    chosen = availableKits.get(random.nextInt(availableKits.size()));
                    kitAllowed = false;
                }
            }
            if (chosen == null) {
                List<PowerOffer> available = INDIVIDUALS.stream()
                        .filter(o -> !data.hasAbility(o.id()) && !used.contains(o.id())
                                && !usedAbilities.contains(o.id())).toList();
                if (available.isEmpty()) {
                    available = INDIVIDUALS.stream()
                            .filter(o -> !used.contains(o.id()) && !usedAbilities.contains(o.id())).toList();
                }
                if (available.isEmpty()) available = INDIVIDUALS;
                chosen = pickWeighted(available, random, data.choicesMade());
            }
            used.add(chosen.id());
            chosen.effects().forEach(effect -> usedAbilities.add(effect.abilityId()));
            result.add(chosen);
        }
        return result;
    }

    private static PowerOffer pickWeighted(List<PowerOffer> pool, RandomSource random, int choicesMade) {
        // The compound slowly stabilizes: later serum doses increasingly produce epic and legendary mutations.
        double progression = Math.min(1.0D, Math.max(0, choicesMade) / 25.0D);
        int commonEnd = (int) Math.round(54.0D - 24.0D * progression);
        int rareEnd = (int) Math.round(84.0D - 10.0D * progression);
        int epicEnd = (int) Math.round(98.0D - 4.0D * progression);
        int roll = random.nextInt(100);
        PowerRarity wanted = roll < commonEnd ? PowerRarity.COMMON
                : roll < rareEnd ? PowerRarity.RARE
                : roll < epicEnd ? PowerRarity.EPIC : PowerRarity.LEGENDARY;
        List<PowerOffer> matching = pool.stream().filter(o -> o.rarity() == wanted).toList();
        if (matching.isEmpty()) matching = pool;
        return matching.get(random.nextInt(matching.size()));
    }
}
