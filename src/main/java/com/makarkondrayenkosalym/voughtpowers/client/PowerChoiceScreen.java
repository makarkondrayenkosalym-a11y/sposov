package com.makarkondrayenkosalym.voughtpowers.client;

import com.makarkondrayenkosalym.voughtpowers.data.PowerEffect;
import com.makarkondrayenkosalym.voughtpowers.data.PowerOffer;
import com.makarkondrayenkosalym.voughtpowers.network.ModNetwork;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class PowerChoiceScreen extends Screen {
    private final List<PowerOffer> offers;
    private int panelTop;
    private int cardWidth;
    private int left;

    public PowerChoiceScreen(List<PowerOffer> offers) {
        super(Component.literal("VOUGHT LABORATORIES"));
        this.offers = List.copyOf(offers);
    }

    @Override
    protected void init() {
        int count = Math.max(1, offers.size());
        int gap = 10;
        int availableWidth = Math.max(180, width - 32);
        cardWidth = Math.min(224, Math.max(72, (availableWidth - (count - 1) * gap) / count));
        int total = count * cardWidth + (count - 1) * gap;
        left = Math.max(8, (width - total) / 2);
        panelTop = Math.max(32, Math.min(Math.max(32, height - 260), height / 2 - 112));

        for (int i = 0; i < offers.size(); i++) {
            final int index = i;
            int x = left + i * (cardWidth + gap);
            addRenderableWidget(Button.builder(Component.literal("ВЫБРАТЬ"), button -> {
                ModNetwork.requestChoice(index);
                minecraft.setScreen(null);
            }).bounds(x + 10, panelTop + 190, cardWidth - 20, 20).build());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.fill(0, 0, width, height, 0xB900080E);
        int panelWidth = Math.min(width - 20, offers.size() * cardWidth + (offers.size() - 1) * 12 + 32);
        int panelLeft = (width - panelWidth) / 2;
        graphics.fill(panelLeft, panelTop - 34, panelLeft + panelWidth, panelTop + 226, 0xF0111C26);
        graphics.fill(panelLeft, panelTop - 34, panelLeft + panelWidth, panelTop - 31, 0xFF42A9C6);
        graphics.drawCenteredString(font, Component.literal("VOUGHT  /  COMPOUND V"), width / 2, panelTop - 25, 0xFFB8E9F4);
        graphics.drawCenteredString(font, Component.literal("ВЫБЕРИ СВОЮ СЫВОРОТКУ"), width / 2, panelTop - 8, 0xFFFFFFFF);

        for (int i = 0; i < offers.size(); i++) {
            PowerOffer offer = offers.get(i);
            int x = left + i * (cardWidth + 10);
            int y = panelTop + 12;
            int color = offer.rarity().color();
            graphics.fill(x, y, x + cardWidth, y + 170, 0xFF202D39);
            graphics.fill(x, y, x + cardWidth, y + 3, color);
            graphics.fill(x + 1, y + 4, x + 2, y + 169, color);
            graphics.drawCenteredString(font, Component.literal(offer.rarity().displayName()), x + cardWidth / 2, y + 10, color);

            graphics.renderItem(iconFor(offer), x + cardWidth / 2 - 8, y + 23);
            int titleY = y + 42;
            for (var line : font.split(Component.literal(offer.title()), cardWidth - 18)) {
                graphics.drawCenteredString(font, line, x + cardWidth / 2, titleY, 0xFFFFFFFF);
                titleY += 10;
                if (titleY > y + 64) break;
            }

            int descY = y + 68;
            for (var line : font.split(Component.literal(offer.description()), cardWidth - 18)) {
                if (descY > y + 109) break;
                graphics.drawString(font, line, x + 9, descY, 0xFFCED8E0, false);
                descY += 10;
            }

            graphics.fill(x + 8, y + 116, x + cardWidth - 8, y + 117, 0xFF435463);
            String effectHeader = offer.bundle() ? "СИЛЫ / ДЕБАФЫ" : "СИЛА / ДЕБАФ";
            graphics.drawString(font, Component.literal(font.plainSubstrByWidth(effectHeader, cardWidth - 18)),
                    x + 9, y + 120, 0xFF9FC7D4, false);
            int effectY = y + 133;
            for (PowerEffect effect : offer.effects()) {
                String line = PowerText.shortAbility(effect.abilityId()) + "  •  − " + PowerText.shortDrawback(effect.drawbackId());
                graphics.drawString(font, Component.literal(font.plainSubstrByWidth(line, cardWidth - 18)), x + 9, effectY, 0xFFE9D7B5, false);
                effectY += 9;
                if (effectY > y + 168) break;
            }
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private static ItemStack iconFor(PowerOffer offer) {
        if (offer.bundle()) return new ItemStack(Items.NETHER_STAR);
        if (offer.effects().isEmpty()) return new ItemStack(Items.POTION);
        return switch (offer.effects().get(0).abilityId()) {
            case "laser_eyes", "fire_breath" -> new ItemStack(Items.BLAZE_POWDER);
            case "flight", "slow_fall" -> new ItemStack(Items.FEATHER);
            case "super_strength", "stone_skin" -> new ItemStack(Items.IRON_INGOT);
            case "speedster", "haste" -> new ItemStack(Items.SUGAR);
            case "regeneration", "heal_pulse" -> new ItemStack(Items.GOLDEN_APPLE);
            case "dash", "jump_boost" -> new ItemStack(Items.RABBIT_FOOT);
            case "shockwave" -> new ItemStack(Items.TNT);
            case "teleport" -> new ItemStack(Items.ENDER_PEARL);
            case "electric_burst" -> new ItemStack(Items.LIGHTNING_ROD);
            case "ice_burst" -> new ItemStack(Items.SNOWBALL);
            case "invisibility" -> new ItemStack(Items.GLASS_BOTTLE);
            case "sonic_scream" -> new ItemStack(Items.GOAT_HORN);
            case "night_vision" -> new ItemStack(Items.GOLDEN_CARROT);
            case "water_breathing" -> new ItemStack(Items.PUFFERFISH);
            case "resistance" -> new ItemStack(Items.SHIELD);
            case "web_shot" -> new ItemStack(Items.STRING);
            case "telekinesis" -> new ItemStack(Items.LEAD);
            case "gravity_well" -> new ItemStack(Items.COMPASS);
            case "thunder_strike", "storm_call" -> new ItemStack(Items.LIGHTNING_ROD);
            case "phase_shift", "shadow_step" -> new ItemStack(Items.ENDER_PEARL);
            case "poison_cloud" -> new ItemStack(Items.SPIDER_EYE);
            case "earth_spikes" -> new ItemStack(Items.POINTED_DRIPSTONE);
            case "sonic_boom" -> new ItemStack(Items.GOAT_HORN);
            case "magnetic_pulse" -> new ItemStack(Items.IRON_INGOT);
            case "blood_surge" -> new ItemStack(Items.REDSTONE);
            case "berserker" -> new ItemStack(Items.IRON_AXE);
            case "glacier_armor" -> new ItemStack(Items.PACKED_ICE);
            case "predator_sense" -> new ItemStack(Items.SPYGLASS);
            default -> new ItemStack(Items.POTION);
        };
    }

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

    @Override
    public boolean shouldCloseOnEsc() { return false; }

    @Override
    public boolean isPauseScreen() { return false; }
}
