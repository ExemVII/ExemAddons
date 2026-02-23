package com.exemaddons.alertmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

public class AlertRenderer {

    private static String currentAlert = null;
    private static float ticksRemaining = 0f;

    public static float DISPLAY_TICKS = 420f;
    public static float CHROMA_SPEED = 2f;
    public static float chromaTick = 0f;

    public static void showAlert(AlertEntry entry) {
        Minecraft mc = Minecraft.getInstance();

        mc.execute(() -> {
            currentAlert = entry.getAlert();
            ticksRemaining = DISPLAY_TICKS;
            chromaTick = 0;
            try {
                ResourceLocation id = ResourceLocation.tryParse(entry.getSoundId());
                if (id != null && BuiltInRegistries.SOUND_EVENT.containsKey(id)) {
                    mc.getSoundManager().play(
                            new SimpleSoundInstance(
                                    id,
                                    SoundSource.UI,
                                    entry.getVolume(),
                                    entry.getPitch(),
                                    RandomSource.create(),
                                    false,
                                    0,
                                    net.minecraft.client.resources.sounds.SoundInstance.Attenuation.NONE,
                                    0.0,
                                    0.0,
                                    0.0,
                                    false
                            )
                    );
                }
            } catch (Exception ignored) {
            }
        });
    }

    public static boolean hasAlert() {
        return currentAlert != null && ticksRemaining > 0;
    }

    public static void render(GuiGraphics context, Font font, int width, int height, float tickDelta) {
        if (currentAlert == null || ticksRemaining <= 0) return;

        float alpha;
        float fadeTicks = 10f;
        float livedTicks = DISPLAY_TICKS - ticksRemaining;

        if (livedTicks < fadeTicks) {
            // Fade-In
            float progress = livedTicks / fadeTicks;
            alpha = 1f - (1f - progress) * (1f - progress);
        } else if (ticksRemaining < fadeTicks) {
            // Fade-Out
            float progress = ticksRemaining / fadeTicks;
            alpha = progress * progress;
        } else {
            alpha = 1f;
        }
        alpha = Math.max(0f, Math.min(1f, alpha));
        // 🔹 Chroma-Farbe
        int color = getChromaColor((int)(chromaTick));

        // 🔹 RGB + Alpha kombinieren
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        int rgba = ((int)(alpha * 255) << 24) | (r << 16) | (g << 8) | b;

        int x = width / 2;
        int y = height / 2 - 100;
        float scale = 4.5f;

        context.pose().pushMatrix();
        context.pose().scale(scale, scale);
        context.drawCenteredString(font, currentAlert,(int)(x / scale), (int)(y / scale), rgba);
        context.pose().popMatrix();

        ticksRemaining -= tickDelta;
        chromaTick += CHROMA_SPEED * tickDelta;
        if (ticksRemaining <= 0) currentAlert = null;
    }

    private static int getChromaColor(int tick) {
        float hue = (tick % 360) / 360f;
        int rgb = java.awt.Color.HSBtoRGB(hue, 1f, 1f);
        return rgb & 0xFFFFFFFF;
    }
}