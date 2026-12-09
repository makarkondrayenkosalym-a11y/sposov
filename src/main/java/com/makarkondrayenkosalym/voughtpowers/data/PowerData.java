package com.makarkondrayenkosalym.voughtpowers.data;

import com.makarkondrayenkosalym.voughtpowers.config.VoughtConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * Persistent, per-player Vought profile. Pending drafts are saved too, so a
 * server restart cannot silently replace a choice already shown to the player.
 */
public final class PowerData {
    private static final int MAX_PENDING_OFFERS = 3;
    private static final int MAX_TIMER_TICKS = 20 * 60 * 60;
    private static final int CHOICE_WINDOW_TICKS = 10 * 20;

    private final List<PowerSelection> selections = new ArrayList<>();
    private final List<PowerOffer> pendingOffers = new ArrayList<>();
    private int timerTicks = VoughtConfig.INTERVAL_SECONDS.get() * 20;
    private int appliedIntervalSeconds = VoughtConfig.INTERVAL_SECONDS.get();
    private int choiceTimerTicks;
    private long worldTicks;
    private int choicesMade;
    private int activeAbilityIndex;

    public List<PowerSelection> selections() { return List.copyOf(selections); }
    public List<PowerOffer> pendingOffers() { return List.copyOf(pendingOffers); }
    public int timerTicks() { return timerTicks; }
    public int choiceTimerTicks() { return choiceTimerTicks; }
    public long worldTicks() { return worldTicks; }
    public int choicesMade() { return choicesMade; }
    public int activeAbilityIndex() { return activeAbilityIndex; }

    public void setActiveAbilityIndex(int index) {
        activeAbilityIndex = Math.max(0, index);
    }

    public void tick() {
        if (worldTicks < Long.MAX_VALUE) worldTicks++;
        if (!pendingOffers.isEmpty()) {
            if (choiceTimerTicks > 0) choiceTimerTicks--;
        } else if (timerTicks > 0) {
            timerTicks--;
        }
    }

    public void setTimerTicks(int ticks) {
        timerTicks = Math.max(0, Math.min(MAX_TIMER_TICKS, ticks));
    }

    public void resetTimer() {
        appliedIntervalSeconds = Math.max(10, VoughtConfig.INTERVAL_SECONDS.get());
        timerTicks = appliedIntervalSeconds * 20;
    }

    public void applyConfiguredInterval() {
        int configured = Math.max(10, VoughtConfig.INTERVAL_SECONDS.get());
        if (configured != appliedIntervalSeconds) {
            appliedIntervalSeconds = configured;
            timerTicks = configured * 20;
        }
    }

    public void setChoiceTimerTicks(int ticks) {
        choiceTimerTicks = Math.max(0, Math.min(CHOICE_WINDOW_TICKS, ticks));
    }

    public void setPendingOffers(List<PowerOffer> offers) {
        pendingOffers.clear();
        if (offers == null) {
            choiceTimerTicks = 0;
            return;
        }
        for (PowerOffer offer : offers) {
            if (offer == null || pendingOffers.size() >= MAX_PENDING_OFFERS) break;
            pendingOffers.add(offer);
        }
        choiceTimerTicks = pendingOffers.isEmpty() ? 0 : CHOICE_WINDOW_TICKS;
    }

    public void clearPendingOffers() {
        pendingOffers.clear();
        choiceTimerTicks = 0;
    }

    public void add(PowerSelection selection) {
        if (selection == null) return;
        selections.add(selection);
        choicesMade++;
        activeAbilityIndex = 0;
        trimToConfiguredLimit();
    }

    public void clear() {
        selections.clear();
        pendingOffers.clear();
        choiceTimerTicks = 0;
        choicesMade = 0;
        worldTicks = 0L;
        activeAbilityIndex = 0;
        resetTimer();
    }

    /** Keeps newest selections when the configured cap is lowered; 0 means unlimited. */
    public void trimToConfiguredLimit() {
        int limit = VoughtConfig.MAX_SELECTIONS.get();
        if (limit <= 0) return;
        while (selections.size() > limit) selections.remove(0);
        activeAbilityIndex = Math.max(0, activeAbilityIndex);
    }

    public boolean hasAbility(String id) {
        return selections.stream().flatMap(s -> s.effects().stream())
                .anyMatch(effect -> effect.abilityId().equals(id));
    }

    public boolean hasDrawback(String id) {
        if (!VoughtConfig.DEBUFFS_ENABLED.get()) return false;
        return selections.stream().flatMap(s -> s.effects().stream())
                .anyMatch(effect -> effect.drawbackId().equals(id));
    }

    public boolean hasSelection(String id) {
        return selections.stream().anyMatch(selection -> selection.id().equals(id));
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        ListTag selectionList = new ListTag();
        for (PowerSelection selection : selections) selectionList.add(selection.save());
        tag.put("Selections", selectionList);

        ListTag pendingList = new ListTag();
        for (PowerOffer offer : pendingOffers) pendingList.add(offer.save());
        tag.put("PendingOffers", pendingList);

        tag.putInt("TimerTicks", timerTicks);
        tag.putInt("AppliedIntervalSeconds", appliedIntervalSeconds);
        tag.putInt("ChoiceTimerTicks", choiceTimerTicks);
        tag.putLong("WorldTicks", worldTicks);
        tag.putInt("ChoicesMade", choicesMade);
        tag.putInt("ActiveAbilityIndex", activeAbilityIndex);
        tag.putBoolean("DebuffsEnabled", VoughtConfig.DEBUFFS_ENABLED.get());
        tag.putInt("MaxSelections", VoughtConfig.MAX_SELECTIONS.get());
        tag.putInt("DataVersion", 4);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        selections.clear();
        pendingOffers.clear();

        ListTag selectionList = tag.getList("Selections", Tag.TAG_COMPOUND);
        for (int i = 0; i < selectionList.size(); i++) {
            selections.add(PowerSelection.load(selectionList.getCompound(i)));
            trimToConfiguredLimit();
        }

        ListTag pendingList = tag.getList("PendingOffers", Tag.TAG_COMPOUND);
        for (int i = 0; i < pendingList.size() && pendingOffers.size() < MAX_PENDING_OFFERS; i++) {
            pendingOffers.add(PowerOffer.load(pendingList.getCompound(i)));
        }

        int defaultTimer = Math.max(1, VoughtConfig.INTERVAL_SECONDS.get()) * 20;
        appliedIntervalSeconds = Math.max(10, tag.contains("AppliedIntervalSeconds", Tag.TAG_INT)
                ? tag.getInt("AppliedIntervalSeconds") : VoughtConfig.INTERVAL_SECONDS.get());
        timerTicks = Math.max(0, Math.min(MAX_TIMER_TICKS,
                tag.contains("TimerTicks", Tag.TAG_INT) ? tag.getInt("TimerTicks") : defaultTimer));
        if (appliedIntervalSeconds != VoughtConfig.INTERVAL_SECONDS.get()) {
            appliedIntervalSeconds = VoughtConfig.INTERVAL_SECONDS.get();
            if (pendingOffers.isEmpty()) timerTicks = defaultTimer;
        }
        choiceTimerTicks = pendingOffers.isEmpty() ? 0 : Math.max(0, Math.min(CHOICE_WINDOW_TICKS,
                tag.contains("ChoiceTimerTicks", Tag.TAG_INT) ? tag.getInt("ChoiceTimerTicks") : CHOICE_WINDOW_TICKS));
        worldTicks = Math.max(0L, tag.getLong("WorldTicks"));
        choicesMade = Math.max(0, tag.getInt("ChoicesMade"));
        activeAbilityIndex = Math.max(0, tag.getInt("ActiveAbilityIndex"));
    }
}
