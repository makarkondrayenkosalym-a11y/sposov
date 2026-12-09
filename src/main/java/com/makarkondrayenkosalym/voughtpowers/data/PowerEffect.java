package com.makarkondrayenkosalym.voughtpowers.data;

import net.minecraft.nbt.CompoundTag;

public final class PowerEffect {
    private final String abilityId;
    private final String drawbackId;

    public PowerEffect(String abilityId, String drawbackId) {
        this.abilityId = abilityId;
        this.drawbackId = drawbackId;
    }

    public String abilityId() { return abilityId; }
    public String drawbackId() { return drawbackId; }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Ability", abilityId);
        tag.putString("Drawback", drawbackId);
        return tag;
    }

    public static PowerEffect load(CompoundTag tag) {
        return new PowerEffect(tag.getString("Ability"), tag.getString("Drawback"));
    }
}
