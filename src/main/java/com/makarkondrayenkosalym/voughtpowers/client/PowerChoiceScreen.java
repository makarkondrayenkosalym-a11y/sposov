package com.makarkondrayenkosalym.voughtpowers.client;

import com.makarkondrayenkosalym.voughtpowers.data.PowerEffect;
import com.makarkondrayenkosalym.voughtpowers.data.PowerOffer;
import com.makarkondrayenkosalym.voughtpowers.network.ModNetwork;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Vought serum draft screen. It deliberately uses vanilla item sprites and
 * Minecraft's font so the GUI remains crisp at every GUI scale.
 */
public final class PowerChoiceScreen extends Screen {
    private static final int CARD_GAP = 10;
    private static final int PANEL_INSET = 16;

    private final List<PowerOffer> offers;
    private final List<Button> choiceButtons = new ArrayList<>();
    private boolean selectionSubmitted;
    private int panelTop;
    private int cardWidth;
    private int cardHeight;
    private int left;
    private long openedAt;

    public PowerChoiceScreen(List<PowerOffer> offers) {
        super(Component.literal("VOUGHT LABORATORIES"));
        this.offers = List.copyOf(offers);
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
        choiceButtons.clear();
        int count = Math.max(1, offers.size());
        int usableWidth = Math.max(120, width - 32);
        cardWidth = Math.min(224, Math.max(40,
                (usableWidth - (count - 1) * CARD_GAP) / count));
        int totalWidth = count * cardWidth + (count - 1) * CARD_GAP;
        left = Math.max(8, (width - totalWidth) / 2);

        cardHeight = Math.min(220, Math.max(126, height - 82));
        int fullPanelHeight = cardHeight + 70;
        panelTop = Math.max(14, (height - fullPanelHeight) / 2 + 34);
        panelTop = Math.min(panelTop, Math.max(14, height - cardHeight - 38));

        for (int i = 0; i < offers.size(); i++) {
            final int index = i;
            int x = left + i * (cardWidth + CARD_GAP);
            Button choiceButton = Button.builder(Component.literal(cardWidth < 84 ? "OK" : "ВЫБРАТЬ"), button -> {
                if (selectionSubmitted) return;
                selectionSubmitted = true;
                for (Button pendingButton : choiceButtons) {
                    pendingButton.active = false;
                    pendingButton.setMessage(Component.literal("..."));
                }
                ModNetwork.requestChoice(index);
            }).bounds(x + 7, panelTop + cardHeight + 10, cardWidth - 14, 20).build();
            if (selectionSubmitted) {
                choiceButton.active = false;
                choiceButton.setMessage(Component.literal("..."));
            }
            choiceButtons.add(choiceButton);
            addRenderableWidget(choiceButton);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (!ClientPowerState.hasPendingOffers()) {
            minecraft.setScreen(null);
            return;
        }
        renderBackground(graphics);
        graphics.fill(0, 0, width, height, 0xB900080E);

        int totalWidth = offers.size() * cardWidth + Math.max(0, offers.size() - 1) * CARD_GAP;
        int panelWidth = totalWidth + PANEL_INSET * 2;
        int panelLeft = (width - panelWidth) / 2;
        int panelBottom = panelTop + cardHeight + 36;

        graphics.fill(panelLeft, panelTop - 34, panelLeft + panelWidth, panelBottom, 0xF0111C26);
        graphics.fill(panelLeft, panelTop - 34, panelLeft + panelWidth, panelTop - 31, 0xFF42A9C6);
        graphics.fill(panelLeft, panelTop - 31, panelLeft + 2, panelBottom, 0xFF263D4C);
        graphics.fill(panelLeft + panelWidth - 2, panelTop - 31, panelLeft + panelWidth, panelBottom, 0xFF263D4C);

        String brandHeader = width < 360 ? "VOUGHT  /  COMPOUND V" : "VOUGHT INTERNATIONAL  /  COMPOUND V";
        graphics.drawCenteredString(font, Component.literal(brandHeader),
                width / 2, panelTop - 25, 0xFFB8E9F4);
        int secondsLeft = Math.max(0, (ClientPowerState.choiceTimerTicks() + 19) / 20);
        String choiceStatus = selectionSubmitted
                ? "ПОДТВЕРЖДЕНИЕ СЫВОРОТКИ"
                : "ВЫБЕРИ СЫВОРОТКУ  ·  " + secondsLeft + " СЕК";
        choiceStatus = font.plainSubstrByWidth(choiceStatus, Math.max(60, panelWidth - 12));
        graphics.drawCenteredString(font, Component.literal(choiceStatus),
                width / 2, panelTop - 11, selectionSubmitted ? 0xFFFFC46B : 0xFFFFFFFF);

        long elapsed = Math.max(0L, System.currentTimeMillis() - openedAt);
        for (int i = 0; i < offers.size(); i++) {
            PowerOffer offer = offers.get(i);
            int x = left + i * (cardWidth + CARD_GAP);
            int y = panelTop;
            int color = offer.rarity().color();
            boolean hovered = mouseX >= x && mouseX < x + cardWidth
                    && mouseY >= y && mouseY < y + cardHeight;

            graphics.fill(x, y, x + cardWidth, y + cardHeight, hovered ? 0xFF2A3D4B : 0xFF202D39);
            graphics.fill(x, y, x + cardWidth, y + 3, color);
            graphics.fill(x, y + 3, x + 2, y + cardHeight - 1, color);
            graphics.fill(x + 2, y + cardHeight - 1, x + cardWidth - 1, y + cardHeight, 0xFF405361);

            int pulse = (int) (Math.sin(elapsed / 360.0D + i * 0.8D) * 12.0D + 24.0D);
            int scanX = x + 2 + (int) ((elapsed / 22L + i * 31L) % Math.max(1, cardWidth - 5));
            int scanColor = (pulse << 24) | (color & 0x00FFFFFF);
            graphics.fill(scanX, y + 2, Math.min(x + cardWidth - 2, scanX + 8), y + 4, scanColor);

            graphics.drawCenteredString(font, Component.literal(offer.rarity().displayName()),
                    x + cardWidth / 2, y + 8, color);
            graphics.renderItem(PowerIcons.forOffer(offer), x + cardWidth / 2 - 8, y + 20);

            int titleY = y + 40;
            var titleLines = font.split(Component.literal(offer.title()), Math.max(20, cardWidth - 16));
            int titleLineCount = 0;
            for (var line : titleLines) {
                if (titleLineCount >= 2) break;
                graphics.drawCenteredString(font, line, x + cardWidth / 2, titleY, 0xFFFFFFFF);
                titleY += 9;
                titleLineCount++;
            }

            int descY = y + 60;
            int descLines = 0;
            for (var line : font.split(Component.literal(offer.description()), Math.max(48, cardWidth - 16))) {
                if (descLines >= 2 || descY > y + 79) break;
                graphics.drawString(font, line, x + 8, descY, 0xFFCED8E0, false);
                descY += 9;
                descLines++;
            }

            int dividerY = y + 83;
            graphics.fill(x + 7, dividerY, x + cardWidth - 7, dividerY + 1, 0xFF435463);
            String effectHeader = ClientPowerState.debuffsEnabled()
                    ? (offer.bundle() ? "СИЛЫ  /  ДЕБАФФЫ" : "СИЛА  /  ДЕБАФФ")
                    : "СИЛЫ  /  ДЕБАФФЫ ОТКЛЮЧЕНЫ";
            graphics.drawString(font,
                    Component.literal(font.plainSubstrByWidth(effectHeader, Math.max(20, cardWidth - 14))),
                    x + 7, y + 87, 0xFF9FC7D4, false);

            int effectY = y + 100;
            boolean detailedDebuffs = cardHeight >= 190;
            int rowHeight = detailedDebuffs ? 20 : 13;
            int maxEffectRows = Math.max(1, (cardHeight - 108) / rowHeight);
            int shown = Math.min(offer.effects().size(), maxEffectRows);
            for (int effectIndex = 0; effectIndex < shown; effectIndex++) {
                PowerEffect effect = offer.effects().get(effectIndex);
                if (detailedDebuffs) {
                    graphics.drawString(font,
                            Component.literal(PowerText.shortAbility(effect.abilityId())),
                            x + 7, effectY, 0xFFE9D7B5, false);
                    String debuffText = ClientPowerState.debuffsEnabled()
                            ? "ДЕБАФФ: " + PowerText.drawback(effect.drawbackId())
                            : "ДЕБАФФЫ ОТКЛЮЧЕНЫ";
                    var debuffLines = font.split(
                            Component.literal(debuffText), Math.max(40, cardWidth - 14));
                    int lineCount = Math.min(2, debuffLines.size());
                    for (int lineIndex = 0; lineIndex < lineCount; lineIndex++) {
                        graphics.drawString(font, debuffLines.get(lineIndex),
                                x + 7, effectY + 8 + lineIndex * 8, 0xFFE7B7A5, false);
                    }
                } else {
                    String line = PowerText.shortAbility(effect.abilityId()) + " → "
                            + (ClientPowerState.debuffsEnabled()
                            ? PowerText.shortDrawback(effect.drawbackId()) : "БЕЗ ДЕБАФФА");
                    graphics.drawString(font,
                            Component.literal(font.plainSubstrByWidth(line, Math.max(40, cardWidth - 14))),
                            x + 7, effectY, 0xFFE7B7A5, false);
                }
                effectY += rowHeight;
            }

            int hiddenEffects = offer.effects().size() - shown;
            if (hiddenEffects > 0) {
                graphics.drawString(font, Component.literal("+ " + hiddenEffects + " ЕЩЁ"),
                        x + 7, Math.min(y + cardHeight - 10, effectY), 0xFF9FC7D4, false);
            }
        }

        if (offers.isEmpty()) {
            graphics.drawCenteredString(font, Component.literal("НЕТ ДОСТУПНЫХ СЫВОРОТОК"),
                    width / 2, height / 2, 0xFFFFFFFF);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }

    @Override
    public boolean isPauseScreen() { return false; }
}
