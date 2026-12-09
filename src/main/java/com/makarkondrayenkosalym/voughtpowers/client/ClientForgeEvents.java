package com.makarkondrayenkosalym.voughtpowers.client;

import com.makarkondrayenkosalym.voughtpowers.VoughtPowersMod;
import com.makarkondrayenkosalym.voughtpowers.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = VoughtPowersMod.MOD_ID, value = Dist.CLIENT)
public final class ClientForgeEvents {
    private ClientForgeEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;

        while (VoughtKeys.PROFILE.consumeClick()) {
            if (!(minecraft.screen instanceof PowerChoiceScreen))
                minecraft.setScreen(new PowerProfileScreen());
        }
        while (VoughtKeys.NEXT_POWER.consumeClick()) {
            if (minecraft.screen == null) ModNetwork.cyclePower();
        }
        while (VoughtKeys.ACTIVATE.consumeClick()) {
            if (minecraft.screen == null) ModNetwork.activateCurrent();
        }
        while (VoughtKeys.ACTIVATE_SLOT_ONE.consumeClick()) {
            if (minecraft.screen == null) ModNetwork.activateSlot(0);
        }
        while (VoughtKeys.ACTIVATE_SLOT_TWO.consumeClick()) {
            if (minecraft.screen == null) ModNetwork.activateSlot(1);
        }
    }
}
