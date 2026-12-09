package com.makarkondrayenkosalym.voughtpowers.data;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;

public final class PowerCapabilities {
    public static final Capability<PowerData> PLAYER_POWER =
            CapabilityManager.get(new CapabilityToken<>() {});

    private PowerCapabilities() {}

    public static void register(RegisterCapabilitiesEvent event) {
        event.register(PowerData.class);
    }
}
