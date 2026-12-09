package com.makarkondrayenkosalym.voughtpowers.client;

import com.makarkondrayenkosalym.voughtpowers.data.PowerEffect;
import com.makarkondrayenkosalym.voughtpowers.data.PowerOffer;
import com.makarkondrayenkosalym.voughtpowers.network.ModNetwork;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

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
        cardWidth = Math.min(214, Math.max(80, (width - 54 - (count - 1) * 12) / count));
        int gap = 12;
        int total = count * cardWidth + (count - 1) * gap;
        left = (width - total) / 2;
        panelTop = Math.max(42, height / 2 - 112);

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
            int x = left + i * (cardWidth + 12);
            int y = panelTop + 12;
            int color = offer.rarity().color();
            graphics.fill(x, y, x + cardWidth, y + 170, 0xFF202D39);
            graphics.fill(x, y, x + cardWidth, y + 3, color);
            graphics.fill(x + 1, y + 4, x + 2, y + 169, color);
            graphics.drawCenteredString(font, Component.literal(offer.rarity().displayName()), x + cardWidth / 2, y + 10, color);

            int titleY = y + 27;
            for (var line : font.split(Component.literal(offer.title()), cardWidth - 18)) {
                graphics.drawCenteredString(font, line, x + cardWidth / 2, titleY, 0xFFFFFFFF);
                titleY += 11;
                if (titleY > y + 54) break;
            }

            int descY = y + 60;
            for (var line : font.split(Component.literal(offer.description()), cardWidth - 18)) {
                if (descY > y + 109) break;
                graphics.drawString(font, line, x + 9, descY, 0xFFCED8E0, false);
                descY += 10;
            }

            graphics.fill(x + 8, y + 116, x + cardWidth - 8, y + 117, 0xFF435463);
            graphics.drawString(font, Component.literal(offer.bundle() ? "СОСТАВ / ПОБОЧНЫЕ ЭФФЕКТЫ" : "СПОСОБНОСТЬ / НЕДОСТАТОК"), x + 9, y + 120, 0xFF9FC7D4, false);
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
