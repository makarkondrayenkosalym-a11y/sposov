package com.makarkondrayenkosalym.voughtpowers.data;

import com.makarkondrayenkosalym.voughtpowers.config.VoughtConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public final class PowerData {
    private final List<PowerSelection> selections = new ArrayList<>();
    private int timerTicks = VoughtConfig.INTERVAL_SECONDS.get() * 20;
    private long worldTicks;
    private int choicesMade;
    private int activeAbilityIndex;

    public List<PowerSelection> selections() { return List.copyOf(selections); }
    public int timerTicks() { return timerTicks; }
    public long worldTicks() { return worldTicks; }
    public int choicesMade() { return choicesMade; }
    public int activeAbilityIndex() { return activeAbilityIndex; }
    public void setActiveAbilityIndex(int index) { activeAbilityIndex = Math.max(0, index); }

    public void tick() {
        worldTicks++;
        if (timerTicks > 0) timerTicks--;
    }

    public void setTimerTicks(int ticks) { timerTicks = ticks; }
    public void resetTimer() { timerTicks = VoughtConfig.INTERVAL_SECONDS.get() * 20; }

    public void add(PowerSelection selection) {
        selections.add(selection);
        choicesMade++;
        activeAbilityIndex = 0;
        while (selections.size() > VoughtConfig.MAX_SELECTIONS.get()) selections.remove(0);
    }

    public void clear() {
        selections.clear();
        choicesMade = 0;
        worldTicks = 0;
        activeAbilityIndex = 0;
        resetTimer();
    }

    public boolean hasAbility(String id) {
        return selections.stream().flatMap(s -> s.effects().stream()).anyMatch(e -> e.abilityId().equals(id));
    }

    public boolean hasDrawback(String id) {
        return selections.stream().flatMap(s -> s.effects().stream()).anyMatch(e -> e.drawbackId().equals(id));
    }

    public boolean hasSelection(String id) {
        return selections.stream().anyMatch(s -> s.id().equals(id));
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (PowerSelection selection : selections) list.add(selection.save());
        tag.put("Selections", list);
        tag.putInt("TimerTicks", timerTicks);
        tag.putLong("WorldTicks", worldTicks);
        tag.putInt("ChoicesMade", choicesMade);
        tag.putInt("ActiveAbilityIndex", activeAbilityIndex);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        selections.clear();
        ListTag list = tag.getList("Selections", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) selections.add(PowerSelection.load(list.getCompound(i)));
        while (selections.size() > VoughtConfig.MAX_SELECTIONS.get()) selections.remove(0);
        timerTicks = tag.contains("TimerTicks") ? tag.getInt("TimerTicks") : VoughtConfig.INTERVAL_SECONDS.get() * 20;
        worldTicks = tag.getLong("WorldTicks");
        choicesMade = tag.getInt("ChoicesMade");
        activeAbilityIndex = Math.max(0, tag.getInt("ActiveAbilityIndex"));
    }
}
