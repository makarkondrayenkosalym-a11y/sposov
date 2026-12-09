package com.makarkondrayenkosalym.voughtpowers.event;

import com.makarkondrayenkosalym.voughtpowers.client.ClientPowerState;
import com.makarkondrayenkosalym.voughtpowers.data.PowerCapabilities;
import com.makarkondrayenkosalym.voughtpowers.data.PowerData;
import com.makarkondrayenkosalym.voughtpowers.data.PowerDataProvider;
import com.makarkondrayenkosalym.voughtpowers.data.PowerRuntime;
import com.makarkondrayenkosalym.voughtpowers.engine.PowerEngine;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import com.makarkondrayenkosalym.voughtpowers.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class PowerEvents {
    @SubscribeEvent
    public void attachPlayerData(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            PowerDataProvider provider = new PowerDataProvider();
            event.addCapability(PowerDataProvider.KEY, provider);
            event.addListener(provider::invalidate);
        }
    }

    @SubscribeEvent
    public void clonePlayer(PlayerEvent.Clone event) {
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(oldData ->
                event.getEntity().getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(newData ->
                        newData.deserializeNBT(oldData.serializeNBT())));
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public void playerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
                ModNetwork.sync(player, data.serializeNBT());
                PowerRuntime.resendPending(player);
            });
        }
    }

    @SubscribeEvent
    public void playerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
                ModNetwork.sync(player, data.serializeNBT());
                PowerRuntime.resendPending(player);
            });
        }
    }

    @SubscribeEvent
    public void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            data.tick();
            PowerEngine.tick(player, data);
            if (PowerRuntime.hasPending(player) && data.choiceTimerTicks() == 0) {
                PowerRuntime.chooseRandom(player);
            } else if (!PowerRuntime.hasPending(player) && data.timerTicks() == 0) {
                PowerRuntime.openChoice(player);
            }
            if (data.worldTicks() % 20 == 0) ModNetwork.sync(player, data.serializeNBT());
        });
    }

    @SubscribeEvent
    public void blockInteraction(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            var block = event.getLevel().getBlockState(event.getPos()).getBlock();
            if (block instanceof CraftingTableBlock && data.hasDrawback("no_crafting")) {
                event.setCanceled(true);
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("§cПобочный эффект: ты больше не можешь пользоваться верстаком."), true);
            }
            if ((block instanceof DoorBlock || block instanceof TrapDoorBlock || block instanceof FenceGateBlock)
                    && data.hasDrawback("door_lock")) {
                event.setCanceled(true);
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("§cПобочный эффект: ты не можешь открывать двери."), true);
            }
            if (data.hasDrawback("no_container") && event.getLevel().getBlockState(event.getPos()).hasBlockEntity()) {
                event.setCanceled(true);
                player.displayClientMessage(net.minecraft.network.chat.Component.literal("§cПобочный эффект: взаимодействие с хранилищами и механизмами заблокировано."), true);
            }
        });
    }

    @SubscribeEvent
    public void entityInteraction(PlayerInteractEvent.EntityInteract event) {
        if (event.getEntity().level().isClientSide) return;
        if (!(event.getTarget() instanceof AbstractVillager)) return;
        event.getEntity().getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            if (data.hasDrawback("no_trade")) {
                event.setCanceled(true);
                event.getEntity().displayClientMessage(net.minecraft.network.chat.Component.literal("§cПобочный эффект: жители отказываются с тобой торговать."), true);
            }
        });
    }

    @SubscribeEvent
    public void itemInteraction(PlayerInteractEvent.RightClickItem event) {
        if (event.getEntity().level().isClientSide) return;
        event.getEntity().getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            var item = event.getItemStack().getItem();
            if (item instanceof ShieldItem && data.hasDrawback("no_shield")) event.setCanceled(true);
            if ((item instanceof BowItem || item instanceof CrossbowItem) && data.hasDrawback("no_bows")) event.setCanceled(true);
        });
    }

    @SubscribeEvent
    public void superStrengthDamage(LivingHurtEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer attacker)) return;
        attacker.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            if (!data.hasAbility("super_strength")) return;
            float multiplier = 2.0F;
            // Speed + strength converts the hit into a kinetic strike.
            if (data.hasAbility("speedster")) multiplier *= 1.5F;
            if (data.hasAbility("colossus")) multiplier *= 1.25F;
            event.setAmount(event.getAmount() * multiplier);
        });
    }

    @SubscribeEvent
    public void timeStopTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) return;
        long until = entity.getPersistentData().getLong("VoughtTimeStopUntil");
        if (until <= 0L) return;
        if (entity.level().getGameTime() <= until) {
            entity.setDeltaMovement(Vec3.ZERO);
            entity.hurtMarked = true;
            if (entity instanceof Mob mob) {
                mob.setNoAi(true);
                mob.getNavigation().stop();
            }
        } else {
            entity.getPersistentData().remove("VoughtTimeStopUntil");
            if (entity instanceof Mob mob
                    && entity.getPersistentData().getBoolean("VoughtTimeStopNoAIStored")) {
                mob.setNoAi(entity.getPersistentData().getBoolean("VoughtTimeStopOriginalNoAI"));
                entity.getPersistentData().remove("VoughtTimeStopOriginalNoAI");
                entity.getPersistentData().remove("VoughtTimeStopNoAIStored");
            }
        }
    }

    @SubscribeEvent
    public void defensivePassives(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        Entity sourceEntity = event.getSource().getEntity();
        LivingEntity attacker = null;
        if (sourceEntity instanceof LivingEntity living) {
            attacker = living;
        } else if (sourceEntity instanceof Projectile projectile
                && projectile.getOwner() instanceof LivingEntity owner) {
            attacker = owner;
        }
        LivingEntity finalAttacker = attacker;

        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            if (data.hasAbility("colossus")) {
                event.setAmount(event.getAmount() * 0.80F);
            }
            if (data.hasAbility("kinetic_aegis")) {
                // Kinetic Aegis protects against every damage source, not only melee hits.
                event.setAmount(event.getAmount() * 0.60F);
                if (data.hasAbility("regeneration")) player.heal(1.0F);
                if (player.level() instanceof ServerLevel level) {
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                            player.getX(), player.getY() + player.getBbHeight() * 0.55D, player.getZ(),
                            12, 0.48D, 0.50D, 0.48D, 0.08D);
                    level.sendParticles(ParticleTypes.CRIT,
                            player.getX(), player.getY() + player.getBbHeight() * 0.55D, player.getZ(),
                            7, 0.40D, 0.42D, 0.40D, 0.035D);
                    level.playSound(null, player.blockPosition(), SoundEvents.SHIELD_BLOCK,
                            SoundSource.PLAYERS, 0.65F, 1.45F);
                }
                if (finalAttacker != null && finalAttacker.isAlive() && finalAttacker != player) {
                    Vec3 away = finalAttacker.position().subtract(player.position());
                    if (away.lengthSqr() > 0.0001D) {
                        finalAttacker.setDeltaMovement(finalAttacker.getDeltaMovement()
                                .add(away.normalize().scale(0.9D)).add(0.0D, 0.28D, 0.0D));
                        finalAttacker.hurtMarked = true;
                    }
                }
            }

            if (data.hasAbility("glacier_armor") && finalAttacker != null && finalAttacker.isAlive()) {
                finalAttacker.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                        net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            }
        });
    }

    @SubscribeEvent
    public void damageTaken(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide) return;
        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            if (event.getSource().is(DamageTypeTags.IS_FALL) && (data.hasDrawback("fall_vulnerability") || data.hasDrawback("fragile_bones")))
                event.setAmount(event.getAmount() * 2.0F);
            if (data.hasDrawback("fragile_body"))
                event.setAmount(event.getAmount() * 1.35F);
            if (data.hasDrawback("fire_vulnerability") && event.getSource().is(DamageTypeTags.IS_FIRE))
                event.setAmount(event.getAmount() * 1.75F);
        });
    }

    @SubscribeEvent
    public void breakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        // BreakSpeed is queried on both the client and the server. Apply the same
        // drawback multiplier on both sides so the client never predicts a break
        // earlier than the server will accept it (which causes delayed block drops).
        if (player.level().isClientSide) {
            if (ClientPowerState.hasDrawback("slow_mining")) {
                event.setNewSpeed(event.getNewSpeed() * 0.80F);
            }
            return;
        }
        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            if (data.hasDrawback("slow_mining")) event.setNewSpeed(event.getNewSpeed() * 0.80F);
        });
    }

    @SubscribeEvent
    public void sleep(PlayerSleepInBedEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide) return;
        player.getCapability(PowerCapabilities.PLAYER_POWER).ifPresent(data -> {
            if (data.hasDrawback("no_beds")) event.setResult(Player.BedSleepingProblem.OTHER_PROBLEM);
        });
    }
}
