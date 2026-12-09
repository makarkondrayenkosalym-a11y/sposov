package com.makarkondrayenkosalym.voughtpowers.data;

import com.makarkondrayenkosalym.voughtpowers.VoughtPowersMod;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;

public final class PowerDataProvider implements ICapabilitySerializable<CompoundTag> {
    public static final ResourceLocation KEY = new ResourceLocation(VoughtPowersMod.MOD_ID, "player_powers");
    private final PowerData data = new PowerData();
    private final LazyOptional<PowerData> optional = LazyOptional.of(() -> data);

    @Override
    public <T> LazyOptional<T> getCapability(net.minecraftforge.common.capabilities.Capability<T> cap, Direction side) {
        return PowerCapabilities.PLAYER_POWER.orEmpty(cap, optional);
    }

    @Override
    public CompoundTag serializeNBT() { return data.serializeNBT(); }

    @Override
    public void deserializeNBT(CompoundTag nbt) { data.deserializeNBT(nbt); }

    public void invalidate() { optional.invalidate(); }
}
