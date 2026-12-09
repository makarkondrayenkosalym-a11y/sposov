package com.makarkondrayenkosalym.voughtpowers;

import com.makarkondrayenkosalym.voughtpowers.command.PowerCommands;
import com.makarkondrayenkosalym.voughtpowers.config.VoughtConfig;
import com.makarkondrayenkosalym.voughtpowers.data.PowerCapabilities;
import com.makarkondrayenkosalym.voughtpowers.event.PowerEvents;
import com.makarkondrayenkosalym.voughtpowers.network.ModNetwork;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(VoughtPowersMod.MOD_ID)
public final class VoughtPowersMod {
    public static final String MOD_ID = "voughtpowers";

    public VoughtPowersMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(PowerCapabilities::register);
        modBus.addListener(this::commonSetup);
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, VoughtConfig.SERVER_SPEC);
        MinecraftForge.EVENT_BUS.register(new PowerEvents());
        MinecraftForge.EVENT_BUS.register(new PowerCommands());
    }

    private void commonSetup(final net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }
}
