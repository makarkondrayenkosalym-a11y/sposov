package com.makarkondrayenkosalym.voughtpowers.client;

import com.makarkondrayenkosalym.voughtpowers.data.PowerOffer;
import java.util.List;
import net.minecraft.client.Minecraft;

public final class ClientScreens {
    private ClientScreens() {}

    public static void openChoices(List<PowerOffer> offers) {
        Minecraft.getInstance().setScreen(new PowerChoiceScreen(offers));
    }
}
