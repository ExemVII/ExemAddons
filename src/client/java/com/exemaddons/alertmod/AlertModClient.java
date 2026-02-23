package com.exemaddons.alertmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;

public class AlertModClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {

        AlertRenderer.DISPLAY_TICKS = 40;
        AlertRenderer.CHROMA_SPEED = 5;
        AlertData.load();

        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> {
            checkTriggers(message.getString());
        });

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            checkTriggers(message.getString());
        });

        HudRenderCallback.EVENT.register((context, tickDelta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (AlertRenderer.hasAlert()) {
                AlertRenderer.render(context, mc.font, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight(), tickDelta.getRealtimeDeltaTicks());
            }
        });

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            AlertData.save();
        });
    }

    private void checkTriggers(String chatMessage) {

        for (AlertEntry entry : AlertData.ALERTS) {

            String chatLower = chatMessage.toLowerCase();
            String triggerLower = entry.getTrigger().toLowerCase();

            if (chatLower.contains(triggerLower)) {
                AlertRenderer.showAlert(entry);
                break;
            }
        }
    }
}