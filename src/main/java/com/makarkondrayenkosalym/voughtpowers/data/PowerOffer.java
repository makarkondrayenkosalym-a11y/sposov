package com.makarkondrayenkosalym.voughtpowers.data;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public final class PowerOffer {
    private final String id;
    private final String title;
    private final String description;
    private final PowerRarity rarity;
    private final boolean bundle;
    private final List<PowerEffect> effects;

    public PowerOffer(String id, String title, String description, PowerRarity rarity,
                      boolean bundle, List<PowerEffect> effects) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.rarity = rarity;
        this.bundle = bundle;
        this.effects = List.copyOf(effects);
    }

    public String id() { return id; }
    public String title() { return title; }
    public String description() { return description; }
    public PowerRarity rarity() { return rarity; }
    public boolean bundle() { return bundle; }
    public List<PowerEffect> effects() { return effects; }

    public PowerSelection toSelection() {
        return new PowerSelection(id, title, description, rarity, bundle, effects);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Id", id);
        tag.putString("Title", title);
        tag.putString("Description", description);
        tag.putString("Rarity", rarity.name());
        tag.putBoolean("Bundle", bundle);
        ListTag list = new ListTag();
        for (PowerEffect effect : effects) list.add(effect.save());
        tag.put("Effects", list);
        return tag;
    }

    public static PowerOffer load(CompoundTag tag) {
        List<PowerEffect> effects = new ArrayList<>();
        ListTag list = tag.getList("Effects", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) effects.add(PowerEffect.load(list.getCompound(i)));
        return new PowerOffer(tag.getString("Id"), tag.getString("Title"), tag.getString("Description"),
                PowerRarity.byName(tag.getString("Rarity")), tag.getBoolean("Bundle"), effects);
    }
}
