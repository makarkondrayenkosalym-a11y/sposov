package com.makarkondrayenkosalym.voughtpowers.client;

import com.makarkondrayenkosalym.voughtpowers.data.PowerOffer;
import com.makarkondrayenkosalym.voughtpowers.data.PowerSelection;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Reuses vanilla item sprites as readable, dependency-free power icons.
 */
public final class PowerIcons {
    private PowerIcons() {}

    public static ItemStack forOffer(PowerOffer offer) {
        if (offer.bundle()) return new ItemStack(Items.NETHER_STAR);
        if (offer.effects().isEmpty()) return new ItemStack(Items.POTION);
        return forAbility(offer.effects().get(0).abilityId());
    }

    public static ItemStack forSelection(PowerSelection selection) {
        if (selection.bundle()) return new ItemStack(Items.NETHER_STAR);
        if (selection.effects().isEmpty()) return new ItemStack(Items.POTION);
        return forAbility(selection.effects().get(0).abilityId());
    }

    public static ItemStack forAbility(String id) {
        return switch (id) {
            case "laser_eyes", "fire_breath" -> new ItemStack(Items.BLAZE_POWDER);
            case "flight", "slow_fall" -> new ItemStack(Items.FEATHER);
            case "super_strength", "stone_skin" -> new ItemStack(Items.IRON_INGOT);
            case "kinetic_aegis" -> new ItemStack(Items.SHIELD);
            case "super_punch" -> new ItemStack(Items.NETHERITE_INGOT);
            case "speedster", "haste" -> new ItemStack(Items.SUGAR);
            case "regeneration", "heal_pulse", "blood_surge" -> new ItemStack(Items.GOLDEN_APPLE);
            case "dash", "jump_boost" -> new ItemStack(Items.RABBIT_FOOT);
            case "shockwave", "earth_spikes" -> new ItemStack(Items.POINTED_DRIPSTONE);
            case "teleport", "phase_shift", "shadow_step" -> new ItemStack(Items.ENDER_PEARL);
            case "electric_burst", "thunder_strike", "storm_call" -> new ItemStack(Items.LIGHTNING_ROD);
            case "ice_burst", "glacier_armor" -> new ItemStack(Items.PACKED_ICE);
            case "invisibility" -> new ItemStack(Items.GLASS_BOTTLE);
            case "sonic_scream", "sonic_boom" -> new ItemStack(Items.GOAT_HORN);
            case "night_vision", "predator_sense" -> new ItemStack(Items.SPYGLASS);
            case "water_breathing" -> new ItemStack(Items.PUFFERFISH);
            case "resistance" -> new ItemStack(Items.SHIELD);
            case "web_shot" -> new ItemStack(Items.STRING);
            case "telekinesis" -> new ItemStack(Items.LEAD);
            case "gravity_well" -> new ItemStack(Items.COMPASS);
            case "poison_cloud" -> new ItemStack(Items.SPIDER_EYE);
            case "magnetic_pulse" -> new ItemStack(Items.IRON_INGOT);
            case "berserker" -> new ItemStack(Items.IRON_AXE);
            case "energy_bolt" -> new ItemStack(Items.LIGHTNING_ROD);
            case "titan_leap" -> new ItemStack(Items.RABBIT_FOOT);
            case "nova_burst" -> new ItemStack(Items.NETHER_STAR);
            case "time_stop" -> new ItemStack(Items.CLOCK);
            case "colossus" -> new ItemStack(Items.ANVIL);
            case "phoenix_core" -> new ItemStack(Items.BLAZE_POWDER);
            default -> new ItemStack(Items.POTION);
        };
    }
}
