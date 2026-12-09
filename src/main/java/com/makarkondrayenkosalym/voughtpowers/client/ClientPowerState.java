package com.makarkondrayenkosalym.voughtpowers.client;

import com.makarkondrayenkosalym.voughtpowers.data.PowerSelection;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public final class ClientPowerState {
    private static CompoundTag synced = new CompoundTag();

    private ClientPowerState() {}

    public static synchronized void set(CompoundTag data) {
        synced = data.copy();
    }

    public static synchronized List<PowerSelection> selections() {
        List<PowerSelection> result = new ArrayList<>();
        ListTag list = synced.getList("Selections", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) result.add(PowerSelection.load(list.getCompound(i)));
        return result;
    }

    public static synchronized int timerTicks() {
        return synced.getInt("TimerTicks");
    }
}
