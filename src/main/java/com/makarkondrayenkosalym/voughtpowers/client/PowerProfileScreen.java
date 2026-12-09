package com.makarkondrayenkosalym.voughtpowers.client;

import com.makarkondrayenkosalym.voughtpowers.data.PowerEffect;
import com.makarkondrayenkosalym.voughtpowers.data.PowerSelection;
import com.makarkondrayenkosalym.voughtpowers.data.PowerArchetype;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PowerProfileScreen extends Screen {
    private int scrollOffset;

    public PowerProfileScreen() {
        super(Component.literal("VOUGHT SUBJECT PROFILE"));
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("ЗАКРЫТЬ"), button -> onClose())
                .bounds(width / 2 - 48, height - 34, 96, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.fill(0, 0, width, height, 0xC800080E);
        int panelWidth = Math.min(width - 24, 620);
        int left = (width - panelWidth) / 2;
        int top = 24;
        graphics.fill(left, top, left + panelWidth, height - 22, 0xF0111C26);
        graphics.fill(left, top, left + panelWidth, top + 3, 0xFF42A9C6);
        List<PowerSelection> powers = ClientPowerState.selections();

        graphics.drawCenteredString(font, Component.literal("VOUGHT INTERNATIONAL  /  SUBJECT RECORD"), width / 2, top + 13, 0xFFB8E9F4);
        graphics.drawCenteredString(font, Component.literal("ТВОЙ ПРОФИЛЬ СУПЕРЧЕЛОВЕКА"), width / 2, top + 31, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.literal(powers.size() + " / 15 СЛОТОВ ЗАНЯТО"), width / 2, top + 49, 0xFF91A9B8);
        graphics.drawCenteredString(font, Component.literal("ТИП СУБЪЕКТА: " + PowerArchetype.classify(powers)),
                width / 2, top + 64, 0xFFFFC46B);

        int columns = panelWidth < 430 ? 1 : 2;
        int gap = 10;
        int cardWidth = (panelWidth - 26 - (columns - 1) * gap) / columns;
        int rowHeight = 58;
        int listTop = top + 84;
        int maxRows = Math.max(1, (height - listTop - 65) / rowHeight);

        for (int i = 0; i < powers.size(); i++) {
            int visibleIndex = i - scrollOffset;
            if (visibleIndex < 0 || visibleIndex >= columns * maxRows) continue;
            int column = visibleIndex / maxRows;
            int row = visibleIndex % maxRows;
            int x = left + 10 + column * (cardWidth + gap);
            int y = listTop + row * rowHeight;
            if (x + cardWidth > left + panelWidth - 8) continue;
            PowerSelection selection = powers.get(i);
            graphics.fill(x, y, x + cardWidth, y + rowHeight - 3, 0xFF202D39);
            graphics.fill(x, y, x + 2, y + rowHeight - 3, selection.rarity().color());
            graphics.drawString(font, Component.literal((i + 1) + ". " + selection.title()),
                    x + 8, y + 5, 0xFFFFFFFF, false);
            graphics.drawString(font, Component.literal(selection.rarity().displayName()
                    + (selection.bundle() ? "  •  КОМПЛЕКТ" : "")), x + 8, y + 18, selection.rarity().color(), false);
            String abilities = selection.effects().stream().map(PowerEffect::abilityId)
                    .map(PowerText::ability).limit(2).reduce((a, b) -> a + ", " + b).orElse("—");
            String drawbacks = selection.effects().stream().map(PowerEffect::drawbackId)
                    .map(PowerText::drawback).limit(2).reduce((a, b) -> a + ", " + b).orElse("—");
            if (selection.effects().size() > 2) {
                abilities += " +" + (selection.effects().size() - 2);
                drawbacks += " +" + (selection.effects().size() - 2);
            }
            graphics.drawString(font, Component.literal(font.plainSubstrByWidth("Силы: " + abilities, cardWidth - 16)),
                    x + 8, y + 31, 0xFFB9DCE7, false);
            graphics.drawString(font, Component.literal(font.plainSubstrByWidth("Недостатки: " + drawbacks, cardWidth - 16)),
                    x + 8, y + 43, 0xFFE7B7A5, false);
        }

        int maxOffset = Math.max(0, powers.size() - columns * maxRows);
        if (maxOffset > 0) graphics.drawCenteredString(font,
                Component.literal("ПРОКРУТКА: " + (scrollOffset + 1) + "–" + Math.min(powers.size(), scrollOffset + columns * maxRows)
                        + " ИЗ " + powers.size() + "  •  КОЛЕСО МЫШИ"),
                width / 2, height - 48, 0xFF91A9B8);

        if (powers.isEmpty()) {
            graphics.drawCenteredString(font, Component.literal("СЫВОРОТКА ЕЩЁ НЕ ВЫБРАНА"), width / 2, height / 2, 0xFF94A8B5);
            graphics.drawCenteredString(font, Component.literal("Следующий выбор появится автоматически."), width / 2, height / 2 + 14, 0xFF718592);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int panelWidth = Math.min(width - 24, 620);
        int columns = panelWidth < 430 ? 1 : 2;
        int rowHeight = 58;
        int listTop = 24 + 70;
        int maxRows = Math.max(1, (height - listTop - 65) / rowHeight);
        int maxOffset = Math.max(0, ClientPowerState.selections().size() - columns * maxRows);
        scrollOffset = (int) Math.max(0, Math.min(maxOffset, scrollOffset - Math.signum(delta) * 2));
        return true;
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
    public boolean isPauseScreen() { return false; }
}
