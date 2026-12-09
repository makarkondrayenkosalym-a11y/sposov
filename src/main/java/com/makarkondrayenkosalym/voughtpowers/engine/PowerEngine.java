package com.makarkondrayenkosalym.voughtpowers.engine;

import com.makarkondrayenkosalym.voughtpowers.config.VoughtConfig;
import com.makarkondrayenkosalym.voughtpowers.data.PowerCapabilities;
import com.makarkondrayenkosalym.voughtpowers.data.PowerData;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.Blocks;

public final class PowerEngine {
    private static final String COOLDOWNS = "VoughtPowerCooldowns";
    private static final UUID SPEEDSTER_MODIFIER_ID =
            UUID.fromString("2d87b448-1fa0-42bc-b53b-41fdc0474e8d");

    private PowerEngine() {}

    public static void tick(ServerPlayer player, PowerData data) {
        applyFlight(player, data);
        applySpeedster(player, data);
        applyPassives(player, data);
        applyDrawbacks(player, data);
        tickCooldowns(player, data);
    }

    private static void applyFlight(ServerPlayer player, PowerData data) {
        if (player.isSpectator()) return;
        CompoundTag persistent = player.getPersistentData();
        boolean granted = persistent.getBoolean("VoughtGrantedFlight");
        boolean boosted = persistent.getBoolean("VoughtFlightSpeedBoosted");
        if (data.hasAbility("flight")) {
            if (!boosted) {
                persistent.putFloat("VoughtOriginalFlyingSpeed", player.getAbilities().getFlyingSpeed());
                persistent.putBoolean("VoughtFlightSpeedBoosted", true);
            }
            if (!player.getAbilities().mayfly) {
                player.getAbilities().mayfly = true;
                persistent.putBoolean("VoughtGrantedFlight", true);
            }
            // Vanilla flying speed is 0.05. 1.5 is a 30x superhero flight speed.
            if (Math.abs(player.getAbilities().getFlyingSpeed() - 1.5F) > 0.001F) {
                player.getAbilities().setFlyingSpeed(1.5F);
                player.onUpdateAbilities();
            }
        } else if (granted || boosted) {
            if (granted) {
                player.getAbilities().flying = false;
                player.getAbilities().mayfly = false;
                persistent.remove("VoughtGrantedFlight");
            }
            if (boosted) {
                player.getAbilities().setFlyingSpeed(persistent.getFloat("VoughtOriginalFlyingSpeed"));
                persistent.remove("VoughtOriginalFlyingSpeed");
                persistent.remove("VoughtFlightSpeedBoosted");
            }
            player.onUpdateAbilities();
        }
    }

    private static void applySpeedster(ServerPlayer player, PowerData data) {
        AttributeInstance movement = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (movement == null) return;
        if (data.hasAbility("speedster")) {
            if (movement.getModifier(SPEEDSTER_MODIFIER_ID) == null) {
                // Base movement speed is multiplied by 30 (1 + 29.0).
                movement.addTransientModifier(new AttributeModifier(SPEEDSTER_MODIFIER_ID,
                        "Vought super speed x30", 29.0D, AttributeModifier.Operation.MULTIPLY_TOTAL));
            }
        } else if (movement.getModifier(SPEEDSTER_MODIFIER_ID) != null) {
            movement.removeModifier(SPEEDSTER_MODIFIER_ID);
        }
    }

    private static void applyPassives(ServerPlayer player, PowerData data) {
        if (data.hasAbility("super_strength"))
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 4, 9, true, false, true));

        if (data.hasAbility("colossus")) {
            player.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, 4, 3, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 4, 1, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 4, 3, true, false, true));
        }
        if (data.hasAbility("phoenix_core")) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 4, 1, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 4, 0, true, false, true));
        }
        if (data.hasAbility("regeneration"))
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 3, 0, true, false, true));
        if (data.hasAbility("stone_skin") || data.hasAbility("resistance"))
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 3,
                    data.hasAbility("resistance") ? 1 : 0, true, false, true));
        if (data.hasAbility("night_vision") || data.hasAbility("predator_sense"))
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 3, 0, true, false, true));
        if (data.hasAbility("glacier_armor"))
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 3, 1, true, false, true));
        if (data.hasAbility("water_breathing"))
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 3, 0, true, false, true));
        if (data.hasAbility("jump_boost"))
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 4, 6, true, false, true));
        if (data.hasAbility("haste")) {
            int refreshTicks = VoughtConfig.HASTE_REFRESH_TICKS.get();
            if (!player.hasEffect(MobEffects.DIG_SPEED) || data.worldTicks() % refreshTicks == 0L) {
                refreshHasteEffect(player);
            }
        }
        if (data.hasAbility("slow_fall"))
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 3, 0, true, false, true));
        // A short, sparse cloud trail makes the 30x sprint readable without flooding particles.
        if (data.hasAbility("speedster") && data.worldTicks() % 4L == 0L
                && player.getDeltaMovement().horizontalDistanceSqr() > 0.025D) {
            emitBurst(player, ParticleTypes.CLOUD, 7, 0.22D, 0.012D);
            emitBurst(player, dust(0.35F, 0.82F, 1.0F, 0.85F), 3, 0.18D, 0.01D);
        }

        // One small aura pulse every 12 ticks, with only one visual chosen per player.
        if (data.worldTicks() % 12L == 0L) {
            if (data.hasAbility("kinetic_aegis"))
                emitBurst(player, dust(0.18F, 0.78F, 1.0F, 1.15F), 5, 0.42D, 0.018D);
            else if (data.hasAbility("phoenix_core")) {
                emitBurst(player, ParticleTypes.FLAME, 6, 0.40D, 0.035D);
                emitBurst(player, dust(1.0F, 0.28F, 0.05F, 1.0F), 3, 0.36D, 0.018D);
            }
            else if (data.hasAbility("colossus"))
                emitBurst(player, dust(0.9F, 0.62F, 0.18F, 1.35F), 5, 0.38D, 0.025D);
            else if (data.hasAbility("speedster")) emitBurst(player, ParticleTypes.CLOUD, 5, 0.34D, 0.03D);
            else if (data.hasAbility("super_strength")) emitBurst(player, ParticleTypes.CRIT, 3, 0.32D, 0.025D);
            else if (data.hasAbility("regeneration")) emitBurst(player, ParticleTypes.HEART, 2, 0.24D, 0.01D);
            else if (data.hasAbility("glacier_armor")) emitBurst(player, ParticleTypes.SNOWFLAKE, 3, 0.30D, 0.01D);
            else if (data.hasAbility("resistance") || data.hasAbility("stone_skin"))
                emitBurst(player, ParticleTypes.END_ROD, 2, 0.30D, 0.005D);
            else if (data.hasAbility("flight") && player.getAbilities().flying)
                emitBurst(player, ParticleTypes.CLOUD, 2, 0.25D, -0.01D);
        }
    }

    private static void refreshHasteEffect(ServerPlayer player) {
        int refreshTicks = VoughtConfig.HASTE_REFRESH_TICKS.get();
        // Keep the effect active between refreshes without re-sending a potion update every tick.
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, refreshTicks + 40,
                1, true, false, true));
    }

    /** Immediately applies the current Haste refresh settings after an admin changes them. */
    public static void refreshHasteNow(ServerPlayer player, PowerData data) {
        if (data.hasAbility("haste")) refreshHasteEffect(player);
    }

    private static void applyDrawbacks(ServerPlayer player, PowerData data) {
        long tick = data.worldTicks();
        if (data.hasDrawback("chronic_hunger") && tick % 20 == 0)
            player.getFoodData().addExhaustion(0.12F);
        if (data.hasDrawback("narcolepsy") && tick % 6000 < 80) {
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 3, 0, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 3, 4, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 3, 1, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 3, 0, true, false, true));
            player.setSprinting(false);
            player.setDeltaMovement(Vec3.ZERO);
            player.hurtMarked = true;
        }
        if (data.hasDrawback("blindness_spasms") && tick % 6000 < 55)
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 3, 0, true, false, true));
        if (data.hasDrawback("migraine") && tick % 4800 < 65) {
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 3, 0, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 3, 0, true, false, true));
        }
        if (data.hasDrawback("short_sight") && tick % 3600 < 45)
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 3, 0, true, false, true));
        if (data.hasDrawback("weak_lungs") && player.isUnderWater() && tick % 40 == 0)
            player.hurt(player.damageSources().drown(), 1.0F);
        if (data.hasDrawback("water_weakness") && player.isInWater()) {
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 3, 1, true, false, true));
            if (tick % 80 == 0) player.hurt(player.damageSources().drown(), 1.0F);
        }
        if (data.hasDrawback("sunlight_sickness") && player.level().isDay()
                && player.level().canSeeSky(player.blockPosition()) && tick % 40 == 0)
            player.hurt(player.damageSources().onFire(), 0.5F);
        if (data.hasDrawback("teleport_sickness") && tick % 5200 < 60) {
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 3, 0, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 3, 1, true, false, true));
        }
        if (data.hasDrawback("temperature_sensitivity") && player.level().isRainingAt(player.blockPosition()))
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 3, 0, true, false, true));
        if (data.hasDrawback("fragile_bones") && player.isFallFlying())
            player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 3, 0, true, false, true));
        if (data.hasDrawback("vertigo") && tick % 4200 < 70) {
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 3, 0, true, false, true));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 3, 1, true, false, true));
        }
        if (data.hasDrawback("armor_weight") && player.getArmorValue() >= 8)
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 3, 1, true, false, true));
        if (data.hasDrawback("electrical_sensitivity") && player.isInWater() && tick % 40 == 0)
            player.hurt(player.damageSources().magic(), 1.5F);
        if (data.hasDrawback("fire_vulnerability") && player.isOnFire() && tick % 20 == 0)
            player.hurt(player.damageSources().onFire(), 1.0F);
    }

    private static void tickCooldowns(ServerPlayer player, PowerData data) {
        CompoundTag cooldowns = player.getPersistentData().getCompound(COOLDOWNS);
        for (String id : List.copyOf(cooldowns.getAllKeys())) {
            if (!data.hasAbility(id)) {
                cooldowns.remove(id);
                continue;
            }
            int value = cooldowns.getInt(id);
            if (value <= 1) cooldowns.remove(id);
            else cooldowns.putInt(id, value - 1);
        }
        player.getPersistentData().put(COOLDOWNS, cooldowns);
    }

    public static void clearCooldowns(ServerPlayer player) {
        player.getPersistentData().remove(COOLDOWNS);
    }

    private static final Set<String> ACTIVE_ABILITIES = Set.of("laser_eyes", "dash", "shockwave", "teleport",
            "fire_breath", "electric_burst", "ice_burst", "invisibility", "heal_pulse", "sonic_scream", "web_shot",
            "telekinesis", "gravity_well", "thunder_strike", "phase_shift", "poison_cloud", "earth_spikes",
            "sonic_boom", "magnetic_pulse", "shadow_step", "blood_surge", "berserker", "storm_call", "super_punch",
            "energy_bolt", "titan_leap", "nova_burst", "time_stop");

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

    /** Activate one of the two quick-access ability slots (Z or X). */
    public static void activateSlot(ServerPlayer player, int slot) {
        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            List<String> active = activeAbilities(data);
            if (slot < 0 || slot > 1 || active.size() <= slot) {
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "§7В быстром слоте " + (slot == 0 ? "Z" : "X") + " пока нет активной способности."));
                return;
            }
            activate(player, data, active.get(slot));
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
            case "laser_eyes" -> {
                boolean aerialFocus = data.hasAbility("flight");
                double range = aerialFocus ? 38.0D : 26.0D;
                emitLine(player, dust(1.0F, 0.12F, 0.06F, 1.45F), range, 22);
                emitLine(player, ParticleTypes.END_ROD, range, 18);
                emitBurst(player, dust(1.0F, 0.18F, 0.12F, 1.3F), 14, 0.20D, 0.015D);
                playPowerSound(player, SoundEvents.BLAZE_SHOOT, 1.0F, 0.62F);
                coneAttack(player, range, aerialFocus ? 17.0F : 12.0F, true, false);
                cooldown = 100;
            }
            case "super_punch" -> {
                superPunch(player, data);
                emitLine(player, dust(0.28F, 0.86F, 1.0F, 1.25F), 8.0D, 10);
                emitBurst(player, ParticleTypes.CRIT, 18, 0.55D, 0.10D);
                emitBurst(player, ParticleTypes.POOF, 12, 0.45D, 0.075D);
                playPowerSound(player, SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.9F, 0.72F);
                cooldown = 180;
            }
            case "energy_bolt" -> {
                handBeam(player, 34.0D, data.hasAbility("electric_burst") ? 18.0F : 14.0F,
                        dust(0.22F, 0.78F, 1.0F, 1.35F), ParticleTypes.ELECTRIC_SPARK);
                emitBurst(player, ParticleTypes.ELECTRIC_SPARK, 18, 0.30D, 0.075D);
                playPowerSound(player, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.9F, 1.45F);
                cooldown = 90;
            }
            case "titan_leap" -> {
                Vec3 direction = player.getLookAngle().normalize();
                double leapPower = data.hasAbility("super_strength") || data.hasAbility("colossus") ? 2.9D : 2.45D;
                player.setDeltaMovement(direction.x * 1.2D, leapPower, direction.z * 1.2D);
                player.hurtMarked = true;
                emitBurst(player, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()),
                        26, 0.9D, 0.13D);
                emitBurst(player, ParticleTypes.POOF, 18, 0.8D, 0.11D);
                emitBurst(player, dust(1.0F, 0.66F, 0.2F, 1.3F), 12, 0.72D, 0.06D);
                playPowerSound(player, SoundEvents.RAVAGER_ROAR, 0.9F, 1.65F);
                cooldown = 180;
            }
            case "nova_burst" -> {
                radialAttack(player, 15.0D, data.hasAbility("colossus") ? 22.0F : 16.0F, 3.1D, true);
                emitNovaRing(player, dust(0.35F, 0.78F, 1.0F, 1.6F), 4.0D, 14);
                emitNovaRing(player, ParticleTypes.END_ROD, 7.5D, 22);
                emitBurst(player, ParticleTypes.EXPLOSION, 1, 0.2D, 0.01D);
                emitBurst(player, ParticleTypes.POOF, 42, 1.7D, 0.16D);
                playPowerSound(player, SoundEvents.GENERIC_EXPLODE, 1.0F, 0.72F);
                cooldown = 300;
            }
            case "time_stop" -> {
                freezeNearby(player, 13.0D, data.hasAbility("speedster") ? 140 : 90);
                emitNovaRing(player, dust(0.45F, 0.22F, 0.95F, 1.2F), 5.0D, 26);
                emitBurst(player, ParticleTypes.REVERSE_PORTAL, 35, 1.2D, 0.02D);
                playPowerSound(player, SoundEvents.BEACON_ACTIVATE, 0.85F, 0.55F);
                cooldown = 360;
            }
            case "dash" -> {
                double dashForce = data.hasAbility("speedster") ? 6.5D : 4.5D;
                player.setDeltaMovement(player.getLookAngle().scale(dashForce).add(0.0D, 0.35D, 0.0D));
                player.hurtMarked = true;
                emitBurst(player, ParticleTypes.CLOUD, 24, 0.48D, 0.12D);
                emitBurst(player, ParticleTypes.END_ROD, 16, 0.38D, 0.06D);
                emitBurst(player, dust(0.35F, 0.86F, 1.0F, 1.0F), 10, 0.32D, 0.045D);
                playPowerSound(player, SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, 1.35F);
                cooldown = 70;
            }
            case "shockwave" -> {
                radialAttack(player, data.hasAbility("super_strength") || data.hasAbility("colossus") ? 14.0D : 11.0D,
                        data.hasAbility("super_strength") || data.hasAbility("colossus") ? 18.0F : 12.0F, 2.45D, false);
                emitBurst(player, ParticleTypes.POOF, 38, 1.4D, 0.16D);
                emitNovaRing(player, dust(0.18F, 0.78F, 1.0F, 1.35F), 5.0D, 20);
                emitNovaRing(player, ParticleTypes.END_ROD, 9.0D, 28);
                playPowerSound(player, SoundEvents.WARDEN_SONIC_BOOM, 0.8F, 1.15F);
                cooldown = 160;
            }
            case "teleport" -> {
                double teleportRange = data.hasAbility("speedster") || data.hasAbility("flight") ? 24.0D : 16.0D;
                teleportForward(player, teleportRange);
                emitBurst(player, ParticleTypes.PORTAL, 32, 0.55D, 0.18D);
                emitBurst(player, ParticleTypes.END_ROD, 16, 0.42D, 0.08D);
                emitBurst(player, dust(0.55F, 0.18F, 1.0F, 1.2F), 10, 0.42D, 0.045D);
                playPowerSound(player, SoundEvents.ENDERMAN_TELEPORT, 0.8F, 1.0F);
                cooldown = 180;
            }
            case "fire_breath" -> {
                boolean phoenixFlame = data.hasAbility("phoenix_core");
                double range = phoenixFlame ? 15.0D : 9.0D;
                emitLine(player, ParticleTypes.FLAME, range, phoenixFlame ? 18 : 12);
                emitLine(player, dust(1.0F, 0.35F, 0.06F, 1.15F), range * 0.86D, 12);
                emitBurst(player, ParticleTypes.SMOKE, phoenixFlame ? 16 : 9, 0.5D, 0.035D);
                playPowerSound(player, SoundEvents.BLAZE_SHOOT, 0.95F, phoenixFlame ? 0.72F : 0.9F);
                coneAttack(player, range, phoenixFlame ? 13.0F : 7.0F, true, true);
                cooldown = 100;
            }
            case "electric_burst" -> {
                radialAttack(player, 9.0D, 10.0F, 1.4D, true);
                emitBurst(player, ParticleTypes.ELECTRIC_SPARK, 42, 1.1D, 0.16D);
                emitNovaRing(player, dust(0.25F, 0.72F, 1.0F, 1.3F), 4.5D, 20);
                emitNovaRing(player, ParticleTypes.END_ROD, 8.0D, 28);
                emitBurst(player, dust(0.25F, 0.72F, 1.0F, 1.2F), 18, 1.0D, 0.04D);
                playPowerSound(player, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.8F, 1.1F);
                cooldown = 140;
            }
            case "ice_burst" -> {
                slowNearby(player, 7.0D);
                emitBurst(player, ParticleTypes.SNOWFLAKE, 22, 0.9D, 0.04D);
                emitBurst(player, dust(0.42F, 0.88F, 1.0F, 1.0F), 9, 0.8D, 0.012D);
                playPowerSound(player, SoundEvents.GLASS_BREAK, 0.55F, 1.4F);
                cooldown = 120;
            }
            case "invisibility" -> {
                player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 140, 0, false, true, true));
                emitBurst(player, ParticleTypes.REVERSE_PORTAL, 16, 0.48D, 0.08D);
                emitBurst(player, dust(0.28F, 0.12F, 0.62F, 1.0F), 8, 0.4D, 0.015D);
                playPowerSound(player, SoundEvents.ENDERMAN_TELEPORT, 0.45F, 1.5F);
                cooldown = 240;
            }
            case "heal_pulse" -> {
                player.heal(7.0F);
                emitBurst(player, ParticleTypes.HEART, 7, 0.48D, 0.04D);
                emitBurst(player, ParticleTypes.HAPPY_VILLAGER, 6, 0.42D, 0.025D);
                playPowerSound(player, SoundEvents.EXPERIENCE_ORB_PICKUP, 0.7F, 1.3F);
                cooldown = 220;
            }
            case "sonic_scream" -> {
                emitLine(player, ParticleTypes.SONIC_BOOM, 10.0D, 6);
                emitBurst(player, ParticleTypes.POOF, 10, 0.55D, 0.035D);
                playPowerSound(player, SoundEvents.WARDEN_SONIC_BOOM, 0.7F, 1.35F);
                coneAttack(player, 10.0D, 4.0F, false, false);
                slowNearby(player, 5.0D);
                cooldown = 150;
            }
            case "web_shot" -> {
                emitLine(player, ParticleTypes.CLOUD, 16.0D, 10);
                emitBurst(player, ParticleTypes.SNOWFLAKE, 8, 0.28D, 0.01D);
                playPowerSound(player, SoundEvents.SHULKER_SHOOT, 0.7F, 1.2F);
                coneAttack(player, 16.0D, 1.0F, false, false);
                slowNearby(player, 4.0D);
                cooldown = 100;
            }
            case "telekinesis" -> {
                telekinesisPulse(player);
                emitLine(player, ParticleTypes.END_ROD, 10.0D, 9);
                emitBurst(player, ParticleTypes.REVERSE_PORTAL, 9, 0.55D, 0.025D);
                playPowerSound(player, SoundEvents.EVOKER_CAST_SPELL, 0.8F, 1.45F);
                cooldown = 150;
            }
            case "gravity_well" -> {
                gravityWell(player);
                emitBurst(player, ParticleTypes.REVERSE_PORTAL, 22, 1.0D, 0.04D);
                emitBurst(player, dust(0.35F, 0.12F, 0.72F, 1.3F), 12, 0.9D, 0.02D);
                playPowerSound(player, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 0.8F, 0.65F);
                cooldown = 220;
            }
            case "thunder_strike" -> {
                thunderStrike(player);
                playPowerSound(player, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.8F, 1.0F);
                cooldown = 180;
            }
            case "phase_shift" -> {
                player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 100, 0, false, true, true));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 2, false, true, true));
                emitBurst(player, ParticleTypes.PORTAL, 20, 0.65D, 0.1D);
                emitBurst(player, dust(0.2F, 0.75F, 1.0F, 1.15F), 10, 0.55D, 0.02D);
                playPowerSound(player, SoundEvents.ENDERMAN_TELEPORT, 0.8F, 0.8F);
                cooldown = 300;
            }
            case "poison_cloud" -> {
                poisonCloud(player);
                emitBurst(player, ParticleTypes.WITCH, 20, 1.0D, 0.04D);
                emitBurst(player, dust(0.32F, 0.82F, 0.22F, 1.2F), 10, 0.9D, 0.012D);
                playPowerSound(player, SoundEvents.WITCH_THROW, 0.75F, 0.8F);
                cooldown = 200;
            }
            case "earth_spikes" -> {
                earthSpikes(player);
                emitBurst(player, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()),
                        34, 1.0D, 0.12D);
                playPowerSound(player, SoundEvents.STONE_BREAK, 0.8F, 0.65F);
                cooldown = 170;
            }
            case "sonic_boom" -> {
                sonicBoom(player);
                emitLine(player, ParticleTypes.SONIC_BOOM, 28.0D, 16);
                emitBurst(player, ParticleTypes.POOF, 28, 0.9D, 0.06D);
                emitNovaRing(player, dust(0.9F, 0.95F, 1.0F, 1.4F), 3.5D, 18);
                playPowerSound(player, SoundEvents.WARDEN_SONIC_BOOM, 0.85F, 0.8F);
                cooldown = 160;
            }
            case "magnetic_pulse" -> {
                magneticPulse(player);
                emitBurst(player, ParticleTypes.ELECTRIC_SPARK, 17, 0.95D, 0.08D);
                emitBurst(player, ParticleTypes.END_ROD, 8, 0.8D, 0.025D);
                playPowerSound(player, SoundEvents.IRON_GOLEM_ATTACK, 0.45F, 1.7F);
                cooldown = 190;
            }
            case "shadow_step" -> {
                teleportForward(player, 5.5D);
                player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 35, 0, true, false, true));
                emitBurst(player, ParticleTypes.PORTAL, 14, 0.38D, 0.11D);
                emitBurst(player, ParticleTypes.SMOKE, 7, 0.3D, 0.02D);
                playPowerSound(player, SoundEvents.ENDERMAN_TELEPORT, 0.65F, 1.25F);
                cooldown = 120;
            }
            case "blood_surge" -> {
                radialAttack(player, 4.5D, 3.0F, 0.35D, false);
                player.heal(5.0F);
                emitBurst(player, ParticleTypes.DAMAGE_INDICATOR, 11, 0.55D, 0.05D);
                emitBurst(player, dust(0.9F, 0.08F, 0.12F, 1.0F), 8, 0.45D, 0.015D);
                playPowerSound(player, SoundEvents.PLAYER_HURT, 0.45F, 0.65F);
                cooldown = 260;
            }
            case "berserker" -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 2));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 0));
                emitBurst(player, ParticleTypes.FLAME, 13, 0.5D, 0.06D);
                emitBurst(player, ParticleTypes.ANGRY_VILLAGER, 7, 0.38D, 0.025D);
                playPowerSound(player, SoundEvents.RAVAGER_ROAR, 0.7F, 1.1F);
                cooldown = 360;
            }
            case "storm_call" -> {
                stormCall(player, data);
                emitBurst(player, ParticleTypes.ELECTRIC_SPARK, 18, 0.9D, 0.09D);
                emitBurst(player, dust(0.2F, 0.68F, 1.0F, 1.25F), 10, 0.8D, 0.025D);
                playPowerSound(player, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.85F, 0.85F);
                cooldown = 260;
            }
        }
        cooldowns.putInt(id, cooldown);
        player.getPersistentData().put(COOLDOWNS, cooldowns);
        player.sendSystemMessage(net.minecraft.network.chat.Component.literal("§b[VOUGHT] §fСпособность активирована."));
    }

    private static ParticleOptions dust(float red, float green, float blue, float scale) {
        return new net.minecraft.core.particles.DustParticleOptions(
                new org.joml.Vector3f(red, green, blue), scale);
    }

    private static void playPowerSound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, volume, pitch);
    }

    private static void emitBurst(ServerPlayer player, ParticleOptions particle, int count,
                                  double spread, double speed) {
        if (!(player.level() instanceof ServerLevel serverLevel)) return;
        serverLevel.sendParticles(particle,
                player.getX(), player.getY() + player.getBbHeight() * 0.55D, player.getZ(),
                count, spread, spread * 0.7D, spread, speed);
    }

    private static void emitLine(ServerPlayer player, ParticleOptions particle, double range, int steps) {
        if (!(player.level() instanceof ServerLevel serverLevel)) return;
        Vec3 origin = player.getEyePosition();
        Vec3 direction = player.getLookAngle().normalize();
        for (int i = 1; i <= steps; i++) {
            Vec3 point = origin.add(direction.scale(range * i / steps));
            serverLevel.sendParticles(particle, point.x, point.y, point.z,
                    2, 0.07D, 0.07D, 0.07D, 0.01D);
        }
    }

    private static void superPunch(ServerPlayer player, PowerData data) {
        Vec3 direction = player.getLookAngle().normalize();
        Vec3 origin = player.getEyePosition();
        LivingEntity target = null;
        double nearestForward = Double.MAX_VALUE;

        for (LivingEntity candidate : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(9.0D),
                entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player))) {
            Vec3 targetPoint = candidate.getBoundingBox().getCenter();
            Vec3 offset = targetPoint.subtract(origin);
            double forward = offset.dot(direction);
            if (forward < 0.0D || forward > 9.0D || forward >= nearestForward) continue;
            if (offset.subtract(direction.scale(forward)).lengthSqr() > 5.0D) continue;
            var blockHit = player.level().clip(new net.minecraft.world.level.ClipContext(
                    origin, targetPoint, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                    net.minecraft.world.level.ClipContext.Fluid.NONE, player));
            if (blockHit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
                    && blockHit.getLocation().distanceToSqr(origin) < offset.lengthSqr() - 0.25D) continue;
            nearestForward = forward;
            target = candidate;
        }

        if (target == null) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                    "§7Метеорный удар: перед тобой нет цели."));
            return;
        }

        float damage = 14.0F;
        double knockback = 1.75D;
        // Damage multipliers are applied by the shared combat event; velocity is handled here.
        if (data.hasAbility("speedster")) knockback += 1.1D;
        if (data.hasAbility("super_strength")) knockback += 0.55D;
        target.hurt(player.damageSources().playerAttack(player), damage);
        target.setDeltaMovement(target.getDeltaMovement()
                .add(direction.scale(knockback)).add(0.0D, 0.55D, 0.0D));
        target.hurtMarked = true;
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.CRIT,
                    target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(),
                    20, 0.48D, 0.50D, 0.48D, 0.12D);
            serverLevel.sendParticles(ParticleTypes.POOF,
                    target.getX(), target.getY() + 0.2D, target.getZ(),
                    10, 0.35D, 0.25D, 0.35D, 0.07D);
        }
    }

    /** A visible energy shot emitted from the player's right hand, with ray-based damage. */
    private static void handBeam(ServerPlayer player, double range, float damage,
                                 ParticleOptions core, ParticleOptions sparks) {
        if (!(player.level() instanceof ServerLevel level)) return;
        Vec3 direction = player.getLookAngle().normalize();
        Vec3 right = direction.cross(new Vec3(0.0D, 1.0D, 0.0D)).normalize();
        if (right.lengthSqr() < 0.001D) right = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 origin = player.position().add(0.0D, player.getEyeHeight() * 0.72D, 0.0D)
                .add(right.scale(0.34D));
        Vec3 desiredEnd = origin.add(direction.scale(range));
        var blockHit = player.level().clip(new net.minecraft.world.level.ClipContext(
                origin, desiredEnd, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, player));
        Vec3 end = blockHit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
                ? blockHit.getLocation() : desiredEnd;
        double effectiveRange = origin.distanceTo(end);
        int steps = Math.max(8, (int) (effectiveRange * 1.35D));
        for (int i = 1; i <= steps; i++) {
            Vec3 point = origin.lerp(end, i / (double) steps);
            level.sendParticles(core, point.x, point.y, point.z, 2, 0.045D, 0.045D, 0.045D, 0.008D);
            if (i % 3 == 0) {
                level.sendParticles(sparks, point.x, point.y, point.z, 1, 0.07D, 0.07D, 0.07D, 0.025D);
            }
        }
        AABB area = player.getBoundingBox().expandTowards(direction.scale(effectiveRange)).inflate(1.15D);
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player))) {
            Vec3 targetPoint = target.getBoundingBox().getCenter();
            Vec3 offset = targetPoint.subtract(origin);
            double forward = offset.dot(direction);
            if (forward < 0.0D || forward > effectiveRange + 0.5D) continue;
            if (offset.subtract(direction.scale(forward)).lengthSqr() > 1.05D) continue;
            target.hurt(player.damageSources().playerAttack(player), damage);
            target.setSecondsOnFire(2);
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 45, 0));
            target.setDeltaMovement(target.getDeltaMovement().add(direction.scale(0.55D)));
            target.hurtMarked = true;
        }
        level.sendParticles(sparks, end.x, end.y, end.z, 18, 0.34D, 0.34D, 0.34D, 0.1D);
    }

    private static void emitNovaRing(ServerPlayer player, ParticleOptions particle, double radius, int points) {
        if (!(player.level() instanceof ServerLevel level)) return;
        double y = player.getY() + 0.35D;
        for (int i = 0; i < points; i++) {
            double angle = (Math.PI * 2.0D * i) / points;
            double x = player.getX() + Math.cos(angle) * radius;
            double z = player.getZ() + Math.sin(angle) * radius;
            level.sendParticles(particle, x, y, z, 2, 0.08D, 0.10D, 0.08D, 0.015D);
        }
    }

    private static void freezeNearby(ServerPlayer player, double radius, int ticks) {
        long until = player.level().getGameTime() + ticks;
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(radius),
                entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player))) {
            target.getPersistentData().putLong("VoughtTimeStopUntil", until);
            if (target instanceof net.minecraft.world.entity.Mob mob) {
                CompoundTag data = target.getPersistentData();
                if (!data.getBoolean("VoughtTimeStopNoAIStored")) {
                    data.putBoolean("VoughtTimeStopOriginalNoAI", mob.isNoAi());
                    data.putBoolean("VoughtTimeStopNoAIStored", true);
                }
                mob.setNoAi(true);
            }
            target.setDeltaMovement(Vec3.ZERO);
            target.hurtMarked = true;
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 8));
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks, 0));
        }
    }

    private static void telekinesisPulse(ServerPlayer player) {
        Vec3 direction = player.getLookAngle().normalize();
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(10.0D), entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player))) {
            Vec3 offset = target.getBoundingBox().getCenter().subtract(player.getEyePosition());
            double forward = offset.dot(direction);
            if (forward < 0.0D || forward > 10.0D) continue;
            if (offset.subtract(direction.scale(forward)).lengthSqr() > 4.0D) continue;
            target.hurt(player.damageSources().playerAttack(player), 3.0F);
            target.setDeltaMovement(target.getDeltaMovement().add(direction.scale(0.75D)).add(0.0D, 0.55D, 0.0D));
            target.hurtMarked = true;
        }
    }

    private static void gravityWell(ServerPlayer player) {
        Vec3 center = player.position().add(player.getLookAngle().scale(5.0D));
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                new AABB(center, center).inflate(5.0D), entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player))) {
            Vec3 pull = center.subtract(target.position()).normalize().scale(0.85D);
            target.setDeltaMovement(target.getDeltaMovement().add(pull));
            target.hurt(player.damageSources().playerAttack(player), 2.0F);
            target.hurtMarked = true;
        }
    }

    private static void thunderStrike(ServerPlayer player) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(24.0D));
        var hit = player.level().clip(new net.minecraft.world.level.ClipContext(start, end,
                net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, player));
        net.minecraft.core.BlockPos pos = hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
                ? net.minecraft.core.BlockPos.containing(hit.getLocation())
                : net.minecraft.core.BlockPos.containing(end);
        summonLightning(player, pos);
    }

    private static void poisonCloud(ServerPlayer player) {
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(5.0D), entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player))) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
        }
    }

    private static void earthSpikes(ServerPlayer player) {
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(5.5D), entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player))) {
            target.hurt(player.damageSources().playerAttack(player), 6.0F);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2));
            target.setDeltaMovement(target.getDeltaMovement().add(0.0D, 0.45D, 0.0D));
            target.hurtMarked = true;
        }
    }

    private static void sonicBoom(ServerPlayer player) {
        Vec3 direction = player.getLookAngle().normalize();
        Vec3 origin = player.getEyePosition();
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(28.0D), entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player))) {
            Vec3 offset = target.getBoundingBox().getCenter().subtract(origin);
            double forward = offset.dot(direction);
            if (forward < 0.0D || forward > 28.0D) continue;
            if (offset.subtract(direction.scale(forward)).lengthSqr() > 7.0D) continue;
            target.hurt(player.damageSources().playerAttack(player), 12.0F);
            target.knockback(2.4D, -direction.x, -direction.z);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 1));
        }
    }

    private static void magneticPulse(ServerPlayer player) {
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(8.0D), entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player))) {
            Vec3 pull = player.position().add(0.0D, 0.8D, 0.0D).subtract(target.position()).normalize().scale(0.95D);
            target.setDeltaMovement(target.getDeltaMovement().add(pull));
            target.hurtMarked = true;
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
        }
    }

    private static void stormCall(ServerPlayer player, PowerData data) {
        List<LivingEntity> targets = player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(11.0D), entity -> entity != player && entity.isAlive() && !entity.isAlliedTo(player));
        int strikes = 0;
        for (LivingEntity target : targets) {
            int maxStrikes = data.hasAbility("electric_burst") || data.hasAbility("energy_bolt") ? 7 : 3;
            if (strikes++ >= maxStrikes) break;
            summonLightning(player, target.blockPosition());
        }
    }

    private static void summonLightning(ServerPlayer player, net.minecraft.core.BlockPos pos) {
        net.minecraft.world.entity.LightningBolt bolt = net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(player.level());
        if (bolt == null) return;
        bolt.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        bolt.setCause(player);
        player.level().addFreshEntity(bolt);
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
