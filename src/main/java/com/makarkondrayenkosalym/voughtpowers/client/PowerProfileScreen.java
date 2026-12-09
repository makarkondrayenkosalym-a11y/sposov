package com.makarkondrayenkosalym.voughtpowers.client;

import com.makarkondrayenkosalym.voughtpowers.data.PowerArchetype;
import com.makarkondrayenkosalym.voughtpowers.data.PowerEffect;
import com.makarkondrayenkosalym.voughtpowers.data.PowerSelection;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Compact, categorized, paged Vought dossier. Large power collections are
 * divided into Active, Passive and Hero-kit views instead of one endless list.
 */
public final class PowerProfileScreen extends Screen {
    private static final int CARD_HEIGHT = 64;
    private static final String[] FILTER_LABELS = {"ВСЕ", "АКТИВНЫЕ", "ПАССИВНЫЕ", "КОМПЛЕКТЫ"};

    private int filter;
    private int page;
    private final List<Button> filterButtons = new ArrayList<>();
    private Button previousButton;
    private Button nextButton;

    public PowerProfileScreen() {
        super(Component.literal("VOUGHT SUBJECT PROFILE"));
    }

    @Override
    protected void init() {
        filterButtons.clear();
        int panelWidth = Math.min(width - 24, 700);
        int left = (width - panelWidth) / 2;
        int buttonGap = 4;
        int buttonWidth = (panelWidth - 20 - buttonGap * 3) / 4;
        int tabY = 14 + 105;

        for (int i = 0; i < FILTER_LABELS.length; i++) {
            final int selected = i;
            Button button = Button.builder(Component.literal(FILTER_LABELS[i]), b -> {
                filter = selected;
                page = 0;
                updateNavigation();
                updateFilterButtons();
            }).bounds(left + 10 + i * (buttonWidth + buttonGap), tabY, buttonWidth, 20).build();
            filterButtons.add(button);
            addRenderableWidget(button);
        }

        previousButton = Button.builder(Component.literal("◀"), b -> {
            page = Math.max(0, page - 1);
            updateNavigation();
        }).bounds(left + 12, height - 31, 28, 20).build();
        addRenderableWidget(previousButton);

        nextButton = Button.builder(Component.literal("▶"), b -> {
            page = Math.min(pageCount() - 1, page + 1);
            updateNavigation();
        }).bounds(left + panelWidth - 40, height - 31, 28, 20).build();
        addRenderableWidget(nextButton);

        addRenderableWidget(Button.builder(Component.literal("ЗАКРЫТЬ"), button -> onClose())
                .bounds(width / 2 - 48, height - 31, 96, 20).build());

        updateFilterButtons();
        updateNavigation();
    }

    private List<PowerSelection> filteredPowers() {
        List<PowerSelection> all = ClientPowerState.selections();
        List<PowerSelection> result = new ArrayList<>();
        for (PowerSelection selection : all) {
            if (filter == 1 && (selection.bundle()
                    || selection.effects().stream().noneMatch(e -> ClientPowerState.isActiveAbility(e.abilityId())))) continue;
            if (filter == 2 && (selection.bundle()
                    || selection.effects().stream().anyMatch(e -> ClientPowerState.isActiveAbility(e.abilityId())))) continue;
            if (filter == 3 && !selection.bundle()) continue;
            result.add(selection);
        }
        return result;
    }

    private int columns() {
        return Math.min(width - 24, 700) < 430 ? 1 : 2;
    }

    private int pageSize() {
        int bottom = height - 48;
        int listTop = 14 + 132;
        int rows = Math.max(1, (bottom - listTop) / CARD_HEIGHT);
        return columns() * rows;
    }

    private int pageCount() {
        return Math.max(1, (filteredPowers().size() + pageSize() - 1) / pageSize());
    }

    private void updateNavigation() {
        if (previousButton != null) previousButton.active = page > 0;
        if (nextButton != null) nextButton.active = page < pageCount() - 1;
    }

    private void updateFilterButtons() {
        for (int i = 0; i < filterButtons.size(); i++) {
            Button button = filterButtons.get(i);
            button.active = i != filter;
            if (i == filter) button.setMessage(Component.literal("• " + FILTER_LABELS[i] + " •"));
            else button.setMessage(Component.literal(FILTER_LABELS[i]));
        }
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

        List<PowerSelection> allPowers = ClientPowerState.selections();
        List<PowerSelection> powers = filteredPowers();
        List<String> synergies = PowerSynergies.unlocked(allPowers);
        int effectCount = allPowers.stream().mapToInt(selection -> selection.effects().size()).sum();
        String limit = ClientPowerState.maxSelections() == 0 ? "∞" : String.valueOf(ClientPowerState.maxSelections());
        int timerSeconds = Math.max(0, ClientPowerState.timerTicks() / 20);
        String timerText = timerSeconds == 0 ? "СЫВОРОТКА ГОТОВА"
                : String.format(java.util.Locale.ROOT, "%02d:%02d", timerSeconds / 60, timerSeconds % 60);

        graphics.drawCenteredString(font, Component.literal("VOUGHT INTERNATIONAL  /  MEDICAL RECORD"),
                width / 2, top + 10, 0xFFB8E9F4);
        graphics.drawCenteredString(font, Component.literal("ДОСЬЕ ИСПЫТУЕМОГО  •  " + allPowers.size() + "/" + limit),
                width / 2, top + 27, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.literal("СУПЕРСИЛ: " + effectCount
                        + "  •  ТИП: " + (allPowers.isEmpty() ? "НЕ ОПРЕДЕЛЁН" : PowerArchetype.classify(allPowers))),
                width / 2, top + 44, 0xFFFFC46B);
        graphics.drawCenteredString(font, Component.literal("СЛЕДУЮЩАЯ СЫВОРОТКА: " + timerText),
                width / 2, top + 61, timerSeconds == 0 ? 0xFFFFC46B : 0xFF91A9B8);

        String synergyLine = synergies.isEmpty() ? "СИНЕРГИИ: собирай связанные силы, чтобы усиливать их"
                : "СИНЕРГИИ " + synergies.size() + ": " + synergies.get(0);
        graphics.drawCenteredString(font,
                Component.literal(font.plainSubstrByWidth(synergyLine, panelWidth - 18)),
                width / 2, top + 81, synergies.isEmpty() ? 0xFF91A9B8 : 0xFF79E0D0);

        int maxPage = pageCount() - 1;
        page = Math.max(0, Math.min(page, maxPage));
        int start = page * pageSize();
        int end = Math.min(powers.size(), start + pageSize());
        int columns = columns();
        int gap = 8;
        int cardWidth = (panelWidth - 24 - (columns - 1) * gap) / columns;
        int listTop = top + 132;

        for (int index = start; index < end; index++) {
            PowerSelection selection = powers.get(index);
            int visibleIndex = index - start;
            int column = visibleIndex % columns;
            int row = visibleIndex / columns;
            int x = left + 10 + column * (cardWidth + gap);
            int y = listTop + row * CARD_HEIGHT;
            int cardBottom = y + CARD_HEIGHT - 3;
            boolean hovered = mouseX >= x && mouseX < x + cardWidth
                    && mouseY >= y && mouseY < cardBottom;

            graphics.fill(x, y, x + cardWidth, cardBottom, hovered ? 0xFF2A3D4B : 0xFF202D39);
            graphics.fill(x, y, x + 3, cardBottom, selection.rarity().color());
            graphics.renderItem(PowerIcons.forSelection(selection), x + 7, y + 7);

            int textX = x + 29;
            int textWidth = Math.max(40, cardWidth - 37);
            graphics.drawString(font,
                    Component.literal(font.plainSubstrByWidth(selection.title(), textWidth)),
                    textX, y + 5, 0xFFFFFFFF, false);
            graphics.drawString(font,
                    Component.literal(selection.rarity().displayName()
                            + (selection.bundle() ? "  •  КОМПЛЕКТ" : "")),
                    textX, y + 17, selection.rarity().color(), false);

            int shown = Math.min(2, selection.effects().size());
            for (int i = 0; i < shown; i++) {
                PowerEffect effect = selection.effects().get(i);
                String detail = PowerText.shortAbility(effect.abilityId());
                if (ClientPowerState.debuffsEnabled())
                    detail += " → " + PowerText.shortDrawback(effect.drawbackId());
                else
                    detail += " → БЕЗ ДЕБАФФОВ";
                graphics.drawString(font,
                        Component.literal(font.plainSubstrByWidth(detail, textWidth)),
                        textX, y + 31 + i * 11, ClientPowerState.debuffsEnabled() ? 0xFFE7B7A5 : 0xFF8EE6C7, false);
            }
            if (selection.effects().size() > shown) {
                graphics.drawString(font, Component.literal("+ " + (selection.effects().size() - shown) + " силы"),
                        textX, y + 53, 0xFF9FC7D4, false);
            }
        }

        if (powers.isEmpty()) {
            String message = filter == 3 ? "КОМПЛЕКТЫ ЕЩЁ НЕ ПОЛУЧЕНЫ"
                    : filter == 1 ? "АКТИВНЫЕ СИЛЫ ЕЩЁ НЕ ПОЛУЧЕНЫ"
                    : filter == 2 ? "ПАССИВНЫЕ СИЛЫ ЕЩЁ НЕ ПОЛУЧЕНЫ"
                    : "СЫВОРОТКА ЕЩЁ НЕ ВЫБРАНА";
            graphics.drawCenteredString(font, Component.literal(message),
                    width / 2, height / 2, 0xFF94A8B5);
        }

        String pageText = powers.isEmpty() ? "НЕТ СИЛ В ЭТОЙ КАТЕГОРИИ"
                : "СТРАНИЦА " + (page + 1) + " / " + pageCount() + "  •  " + powers.size() + " СИЛ";
        graphics.drawCenteredString(font, Component.literal(pageText),
                width / 2, bottom - 25, 0xFF91A9B8);

        updateNavigation();
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        page = Math.max(0, Math.min(pageCount() - 1, page - (int) Math.signum(delta)));
        updateNavigation();
        return true;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
