package com.makarkondrayenkosalym.voughtpowers.engine;

import com.makarkondrayenkosalym.voughtpowers.data.PowerCapabilities;
import com.makarkondrayenkosalym.voughtpowers.data.PowerData;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class PowerEngine {
    private static final String COOLDOWNS = "VoughtPowerCooldowns";

    private PowerEngine() {}

    public static void tick(ServerPlayer player, PowerData data) {
        applyFlight(player, data);
        applyPassives(player, data);
        applyDrawbacks(player, data);
        tickCooldowns(player);
    }

    private static void applyFlight(ServerPlayer player, PowerData data) {
        if (player.isCreative() || player.isSpectator()) return;
        CompoundTag persistent = player.getPersistentData();
        boolean granted = persistent.getBoolean("VoughtGrantedFlight");
        if (data.hasAbility("flight")) {
            if (!player.getAbilities().mayfly) {
                player.getAbilities().mayfly = true;
                persistent.putBoolean("VoughtGrantedFlight", true);
                player.onUpdateAbilities();
            }
        } else if (granted) {
            player.getAbilities().flying = false;
            player.getAbilities().mayfly = false;
            persistent.remove("VoughtGrantedFlight");
            player.onUpdateAbilities();
        }
    }

    private static void applyPassives(ServerPlayer player, PowerData data) {
        if (data.hasAbility("super_strength"))
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 45, 1, true, false, true));
        if (data.hasAbility("speedster"))
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 45, 1, true, false, true));
        if (data.hasAbility("regeneration"))
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 45, 0, true, false, true));
        if (data.hasAbility("stone_skin") || data.hasAbility("resistance"))
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 45,
                    data.hasAbility("resistance") ? 1 : 0, true, false, true));
        if (data.hasAbility("night_vision"))
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, true));
        if (data.hasAbility("water_breathing"))
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 45, 0, true, false, true));
        if (data.hasAbility("jump_boost"))
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 45, 1, true, false, true));
        if (data.hasAbility("haste"))
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 45, 1, true, false, true));
        if (data.hasAbility("slow_fall"))
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 45, 0, true, false, true));
    }

    private static void applyDrawbacks(ServerPlayer player, PowerData data) {
        long tick = data.worldTicks();
        if (data.hasDrawback("chronic_hunger") && tick % 20 == 0)
            player.getFoodData().addExhaustion(0.12F);
        if (data.hasDrawback("narcolepsy") && tick % 6000 < 80) {
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 4, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0, true, false, true));
            player.setSprinting(false);
            player.setDeltaMovement(Vec3.ZERO);
            player.hurtMarked = true;
        }
        if (data.hasDrawback("blindness_spasms") && tick % 7200 < 55)
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 55, 0, true, false, true));
        if (data.hasDrawback("migraine") && tick % 4800 < 65) {
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 65, 0, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 65, 0, true, false, true));
        }
        if (data.hasDrawback("short_sight") && tick % 3600 < 45)
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 45, 0, true, false, true));
        if (data.hasDrawback("weak_lungs") && player.isUnderWater() && tick % 40 == 0)
            player.hurt(player.damageSources().drown(), 1.0F);
        if (data.hasDrawback("water_weakness") && player.isInWater()) {
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 45, 1, true, false, true));
            if (tick % 80 == 0) player.hurt(player.damageSources().drown(), 1.0F);
        }
        if (data.hasDrawback("sunlight_sickness") && player.level().isDay()
                && player.level().canSeeSky(player.blockPosition()) && tick % 40 == 0)
            player.hurt(player.damageSources().onFire(), 0.5F);
        if (data.hasDrawback("teleport_sickness") && tick % 5200 < 60) {
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60, 0, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1, true, false, true));
        }
        if (data.hasDrawback("temperature_sensitivity") && player.level().isRainingAt(player.blockPosition())
                && tick % 40 == 0)
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, true, false, true));
        if (data.hasDrawback("fragile_bones") && player.isFallFlying())
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 45, 0, true, false, true));
    }

    private static void tickCooldowns(ServerPlayer player) {
        CompoundTag cooldowns = player.getPersistentData().getCompound(COOLDOWNS);
        for (String id : List.copyOf(cooldowns.getAllKeys())) {
            int value = cooldowns.getInt(id);
            if (value <= 1) cooldowns.remove(id);
            else cooldowns.putInt(id, value - 1);
        }
        player.getPersistentData().put(COOLDOWNS, cooldowns);
    }

    private static final Set<String> ACTIVE_ABILITIES = Set.of("laser_eyes", "dash", "shockwave", "teleport",
            "fire_breath", "electric_burst", "ice_burst", "invisibility", "heal_pulse", "sonic_scream", "web_shot");

    private static List<String> activeAbilities(PowerData data) {
        List<String> result = new ArrayList<>();
        for (var selection : data.selections()) {
            for (var effect : selection.effects()) {
                String id = effect.abilityId();
                if (ACTIVE_ABILITIES.contains(id) && !result.contains(id)) result.add(id);
            }
        }
        return result;
    }

    public static void cycleActive(ServerPlayer player) {
        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            List<String> active = activeAbilities(data);
            if (active.isEmpty()) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§7Нет активных способностей для переключения."));
                return;
            }
            int next = (data.activeAbilityIndex() + 1) % active.size();
            data.setActiveAbilityIndex(next);
            com.makarkondrayenkosalym.voughtpowers.network.ModNetwork.sync(player, data.serializeNBT());
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§b[VOUGHT] §fВыбрана способность: §e" + active.get(next)));
        });
    }

    public static void activateCurrent(ServerPlayer player) {
        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            List<String> active = activeAbilities(data);
            if (active.isEmpty()) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§7Нет доступных активных способностей."));
                return;
            }
            int selected = Math.floorMod(data.activeAbilityIndex(), active.size());
            activate(player, data, active.get(selected));
        });
    }

    private static void activate(ServerPlayer player, PowerData data, String id) {
        CompoundTag cooldowns = player.getPersistentData().getCompound(COOLDOWNS);
        if (cooldowns.getInt(id) > 0) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§cСпособность перезаряжается: "
                    + (cooldowns.getInt(id) / 20) + " сек."));
            return;
        }

        int cooldown = 100;
        switch (id) {
            case "laser_eyes" -> { coneAttack(player, 22.0D, 7.0F, true, false); cooldown = 120; }
            case "dash" -> {
                player.setDeltaMovement(player.getLookAngle().scale(1.85D).add(0.0D, 0.18D, 0.0D));
                player.hurtMarked = true;
                cooldown = 70;
            }
            case "shockwave" -> { radialAttack(player, 6.0D, 5.0F, 1.35D, false); cooldown = 160; }
            case "teleport" -> { teleportForward(player, 9.0D); cooldown = 180; }
            case "fire_breath" -> { coneAttack(player, 8.0D, 5.0F, true, true); cooldown = 100; }
            case "electric_burst" -> { radialAttack(player, 5.5D, 4.0F, 0.6D, true); cooldown = 140; }
            case "ice_burst" -> { slowNearby(player, 7.0D); cooldown = 120; }
            case "invisibility" -> {
                player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 140, 0, false, true, true));
                cooldown = 240;
            }
            case "heal_pulse" -> { player.heal(7.0F); cooldown = 220; }
            case "sonic_scream" -> { coneAttack(player, 10.0D, 4.0F, false, false); slowNearby(player, 5.0D); cooldown = 150; }
            case "web_shot" -> { coneAttack(player, 16.0D, 1.0F, false, false); slowNearby(player, 4.0D); cooldown = 100; }
        }
        cooldowns.putInt(id, cooldown);
        player.getPersistentData().put(COOLDOWNS, cooldowns);
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§b[VOUGHT] §fСпособность активирована."));
    }

    private static void coneAttack(ServerPlayer player, double range, float damage, boolean ignite, boolean narrow) {
        Vec3 origin = player.getEyePosition();
        Vec3 direction = player.getLookAngle().normalize();
        AABB area = player.getBoundingBox().inflate(range);
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player))) {
            Vec3 offset = target.getBoundingBox().getCenter().subtract(origin);
            double forward = offset.dot(direction);
            if (forward < 0.0D || forward > range) continue;
            double radius = narrow ? 0.65D : 1.35D;
            if (offset.subtract(direction.scale(forward)).lengthSqr() > radius * radius) continue;
            target.hurt(player.damageSources().playerAttack(player), damage);
            if (ignite) target.setSecondsOnFire(3);
            if (narrow) target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
        }
    }

    private static void radialAttack(ServerPlayer player, double radius, float damage, double knockback, boolean glowing) {
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(radius), entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player))) {
            target.hurt(player.damageSources().playerAttack(player), damage);
            target.knockback(knockback, player.getX() - target.getX(), player.getZ() - target.getZ());
            if (glowing) target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 70, 0));
        }
    }

    private static void slowNearby(ServerPlayer player, double radius) {
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(radius), entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player))) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
        }
    }

    private static void teleportForward(ServerPlayer player, double distance) {
        Vec3 origin = player.getEyePosition();
        Vec3 direction = player.getLookAngle().normalize();
        Vec3 desired = player.position().add(direction.scale(distance));
        net.minecraft.world.phys.HitResult hit = player.level().clip(new net.minecraft.world.level.ClipContext(
                origin, origin.add(direction.scale(distance)), net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, player));
        if (hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK)
            desired = hit.getLocation().subtract(direction.scale(1.4D));
        player.teleportTo(desired.x, desired.y, desired.z);
    }
}
