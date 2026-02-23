package com.exemaddons;

import com.exemaddons.alertmod.NotificationScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MainMenuScreen extends Screen {

    public MainMenuScreen() {
        super(Component.literal("ExemAddons"));
    }

    @Override
    protected void init() {

        int centerX = this.width / 2;
        int startY = this.height / 4 + 20;
        int buttonWidth = 200;
        int buttonHeight = 20;
        int spacing = 24;

        this.addRenderableWidget(
                Button.builder(Component.literal("Notifications"), btn -> {
                            this.minecraft.setScreen(new NotificationScreen());
                        })
                        .bounds(centerX - buttonWidth / 2, startY, buttonWidth, buttonHeight)
                        .build()
        );

        // Hier können später weitere Buttons kommen:
        /*
        this.addRenderableWidget(
                Button.builder(Component.literal("Another Menu"), btn -> {
                    this.minecraft.setScreen(new AnotherScreen());
                })
                .bounds(centerX - buttonWidth / 2, startY + spacing, buttonWidth, buttonHeight)
                .build()
        );
        */
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        String title = "Exem Addons";
        context.pose().pushMatrix();

        float scale = 3.0f;
        context.pose().scale(scale, scale);

        context.drawCenteredString(
                this.font,
                title,
                (int)((this.width / 2) / scale),
                (int)(20 / scale),
                0xFFFFFFFF

        );

        context.pose().popMatrix();
    }
}