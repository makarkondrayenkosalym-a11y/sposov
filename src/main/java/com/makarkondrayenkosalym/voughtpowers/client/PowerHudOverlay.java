package com.makarkondrayenkosalym.voughtpowers.client;

import com.makarkondrayenkosalym.voughtpowers.VoughtPowersMod;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = VoughtPowersMod.MOD_ID, value = Dist.CLIENT)
public final class PowerHudOverlay {
    private PowerHudOverlay() {}

    @SubscribeEvent
    public static void render(RenderGuiOverlayEvent.Post event) {
        if (event.getOverlay() != VanillaGuiOverlay.HOTBAR.type()) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) return;

        int screenWidth = minecraft.getWindow().getGuiScaledWidth();
        int panelWidth = Math.max(96, Math.min(156, screenWidth - 12));
        int x = Math.max(6, screenWidth - panelWidth - 6);
        int y = 8;
        int textWidth = Math.max(72, panelWidth - 16);
        var graphics = event.getGuiGraphics();

        graphics.fill(x, y, x + panelWidth, y + 70, 0xA90B141D);
        graphics.fill(x, y, x + panelWidth, y + 2, 0xFF42A9C6);
        graphics.fill(x, y + 2, x + 1, y + 48, 0xFF42A9C6);

        String header = panelWidth < 142 ? "VOUGHT" : "VOUGHT  /  SUBJECT";
        graphics.drawString(minecraft.font, Component.literal(header),
                x + 8, y + 7, 0xFFB8E9F4, false);

        int seconds = Math.max(0, ClientPowerState.timerTicks() / 20);
        String timer = seconds == 0 ? "ГОТОВО"
                : String.format(java.util.Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60);
        String timerLabel = panelWidth < 142 ? "Сыворотка: " + timer : "Следующий выбор: " + timer;
        graphics.drawString(minecraft.font,
                Component.literal(minecraft.font.plainSubstrByWidth(timerLabel, textWidth)),
                x + 8, y + 20, seconds == 0 ? 0xFFFFC46B : 0xFFE5EDF2, false);

        String ability = ClientPowerState.activeAbilityName();
        graphics.drawString(minecraft.font,
                Component.literal(minecraft.font.plainSubstrByWidth("Сила: " + ability, textWidth)),
                x + 8, y + 33, 0xFF9BD3E2, false);
        graphics.drawString(minecraft.font,
                Component.literal(minecraft.font.plainSubstrByWidth("Z: " + ClientPowerState.quickAbilityName(0), textWidth)),
                x + 8, y + 46, 0xFFB4E5F0, false);
        graphics.drawString(minecraft.font,
                Component.literal(minecraft.font.plainSubstrByWidth("X: " + ClientPowerState.quickAbilityName(1), textWidth)),
                x + 8, y + 58, 0xFFB4E5F0, false);
    }
}
