package com.makarkondrayenkosalym.voughtpowers.client;

import com.makarkondrayenkosalym.voughtpowers.VoughtPowersMod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = VoughtPowersMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    private ClientModEvents() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(VoughtKeys.PROFILE);
        event.register(VoughtKeys.NEXT_POWER);
        event.register(VoughtKeys.ACTIVATE);
        event.register(VoughtKeys.ACTIVATE_SLOT_ONE);
        event.register(VoughtKeys.ACTIVATE_SLOT_TWO);
    }
}
