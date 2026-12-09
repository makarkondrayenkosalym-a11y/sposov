package com.makarkondrayenkosalym.voughtpowers.client;

import com.makarkondrayenkosalym.voughtpowers.data.PowerArchetype;
import com.makarkondrayenkosalym.voughtpowers.data.PowerEffect;
import com.makarkondrayenkosalym.voughtpowers.data.PowerSelection;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Compact medical-record view of the player's latest 15 serum selections. */
public final class PowerProfileScreen extends Screen {
    private static final int CARD_HEIGHT = 62;
    private int scrollOffset;

    public PowerProfileScreen() {
        super(Component.literal("VOUGHT SUBJECT PROFILE"));
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("ЗАКРЫТЬ"), button -> onClose())
                .bounds(width / 2 - 48, height - 31, 96, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.fill(0, 0, width, height, 0xC800080E);

        int panelWidth = Math.min(width - 24, 700);
        int left = (width - panelWidth) / 2;
        int top = 14;
        int bottom = height - 14;

        graphics.fill(left, top, left + panelWidth, bottom, 0xF0111C26);
        graphics.fill(left, top, left + panelWidth, top + 3, 0xFF42A9C6);
        graphics.fill(left, top + 3, left + 2, bottom, 0xFF263D4C);
        graphics.fill(left + panelWidth - 2, top + 3, left + panelWidth, bottom, 0xFF263D4C);

        List<PowerSelection> powers = ClientPowerState.selections();
        int effectCount = powers.stream().mapToInt(selection -> selection.effects().size()).sum();
        int drawbackCount = effectCount;
        int timerSeconds = Math.max(0, ClientPowerState.timerTicks() / 20);
        String timerText = timerSeconds == 0 ? "СЫВОРОТКА ГОТОВА"
                : String.format(java.util.Locale.ROOT, "%02d:%02d", timerSeconds / 60, timerSeconds % 60);

        graphics.drawCenteredString(font, Component.literal("VOUGHT INTERNATIONAL  /  MEDICAL RECORD"),
                width / 2, top + 10, 0xFFB8E9F4);
        graphics.drawCenteredString(font, Component.literal("ДОСЬЕ ИСПЫТУЕМОГО"),
                width / 2, top + 27, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.literal("ТИП СУБЪЕКТА: " + PowerArchetype.classify(powers)),
                width / 2, top + 44, 0xFFFFC46B);

        int summaryY = top + 59;
        if (panelWidth < 430) {
            String summary = "СЛОТЫ " + powers.size() + "/15  •  СИЛЫ " + effectCount
                    + "  •  ДЕБАФЫ " + drawbackCount;
            graphics.drawCenteredString(font,
                    Component.literal(font.plainSubstrByWidth(summary, panelWidth - 18)),
                    width / 2, summaryY, 0xFFB9DCE7);
        } else {
            graphics.drawCenteredString(font, Component.literal("СЛОТОВ: " + powers.size() + " / 15"),
                    width / 2 - 180, summaryY, 0xFFB9DCE7);
            graphics.drawCenteredString(font, Component.literal("СИЛ: " + effectCount),
                    width / 2, summaryY, 0xFFB9DCE7);
            graphics.drawCenteredString(font, Component.literal("ДЕБАФОВ: " + drawbackCount),
                    width / 2 + 180, summaryY, 0xFFE7B7A5);
        }
        graphics.drawCenteredString(font, Component.literal("СЛЕДУЮЩАЯ СЫВОРОТКА: " + timerText),
                width / 2, top + 74, timerSeconds == 0 ? 0xFFFFC46B : 0xFF91A9B8);

        int columns = panelWidth < 430 ? 1 : 2;
        int gap = 8;
        int cardWidth = (panelWidth - 24 - (columns - 1) * gap) / columns;
        int listTop = top + 88;
        int maxRows = Math.max(1, (bottom - listTop - 43) / CARD_HEIGHT);
        int visibleCards = columns * maxRows;
        scrollOffset = Math.min(scrollOffset, Math.max(0, powers.size() - visibleCards));

        for (int i = 0; i < powers.size(); i++) {
            int visibleIndex = i - scrollOffset;
            if (visibleIndex < 0 || visibleIndex >= visibleCards) continue;

            int column = visibleIndex % columns;
            int row = visibleIndex / columns;
            int x = left + 10 + column * (cardWidth + gap);
            int y = listTop + row * CARD_HEIGHT;
            if (x + cardWidth > left + panelWidth - 8 || y + CARD_HEIGHT - 3 > bottom - 38) continue;

            PowerSelection selection = powers.get(i);
            boolean hovered = mouseX >= x && mouseX < x + cardWidth
                    && mouseY >= y && mouseY < y + CARD_HEIGHT - 3;

            graphics.fill(x, y, x + cardWidth, y + CARD_HEIGHT - 3,
                    hovered ? 0xFF2A3D4B : 0xFF202D39);
            graphics.fill(x, y, x + 3, y + CARD_HEIGHT - 3, selection.rarity().color());
            graphics.renderItem(PowerIcons.forSelection(selection), x + 7, y + 7);

            int textX = x + 29;
            int textWidth = Math.max(42, cardWidth - 37);
            String title = (i + 1) + ". " + selection.title();
            graphics.drawString(font,
                    Component.literal(font.plainSubstrByWidth(title, textWidth)),
                    textX, y + 5, 0xFFFFFFFF, false);
            graphics.drawString(font,
                    Component.literal(selection.rarity().displayName()
                            + (selection.bundle() ? "  •  КОМПЛЕКТ" : "")),
                    textX, y + 17, selection.rarity().color(), false);

            String abilities = selection.effects().stream().map(PowerEffect::abilityId)
                    .map(PowerText::shortAbility).limit(2)
                    .reduce((a, b) -> a + ", " + b).orElse("—");
            String drawbacks = selection.effects().stream().map(PowerEffect::drawbackId)
                    .map(PowerText::shortDrawback).limit(2)
                    .reduce((a, b) -> a + ", " + b).orElse("—");
            if (selection.effects().size() > 2) {
                abilities += " +" + (selection.effects().size() - 2);
                drawbacks += " +" + (selection.effects().size() - 2);
            }

            graphics.drawString(font,
                    Component.literal(font.plainSubstrByWidth("СИЛЫ: " + abilities, textWidth)),
                    textX, y + 31, 0xFFB9DCE7, false);
            graphics.drawString(font,
                    Component.literal(font.plainSubstrByWidth("ДЕБАФЫ: " + drawbacks, textWidth)),
                    textX, y + 44, 0xFFE7B7A5, false);
        }

        int maxOffset = Math.max(0, powers.size() - visibleCards);
        if (maxOffset > 0) {
            graphics.drawCenteredString(font,
                    Component.literal("ПРОКРУТКА КОЛЁСИКОМ  •  " + (scrollOffset + 1)
                            + "–" + Math.min(powers.size(), scrollOffset + visibleCards)
                            + " ИЗ " + powers.size()),
                    width / 2, bottom - 26, 0xFF91A9B8);
        }

        if (powers.isEmpty()) {
            graphics.drawCenteredString(font, Component.literal("СЫВОРОТКА ЕЩЁ НЕ ВЫБРАНА"),
                    width / 2, height / 2 - 2, 0xFF94A8B5);
            graphics.drawCenteredString(font, Component.literal("Первый выбор появится после завершения таймера."),
                    width / 2, height / 2 + 12, 0xFF718592);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int panelWidth = Math.min(width - 24, 700);
        int columns = panelWidth < 430 ? 1 : 2;
        int bottom = height - 14;
        int listTop = 14 + 88;
        int maxRows = Math.max(1, (bottom - listTop - 43) / CARD_HEIGHT);
        int visibleCards = columns * maxRows;
        int maxOffset = Math.max(0, ClientPowerState.selections().size() - visibleCards);
        int step = Math.max(1, columns);
        scrollOffset = Math.max(0, Math.min(maxOffset,
                scrollOffset - (int) Math.signum(delta) * step));
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
