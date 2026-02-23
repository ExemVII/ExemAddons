package com.exemaddons.alertmod;

import com.exemaddons.MainMenuScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class NotificationScreen extends Screen {

    private EditBox triggerBox;
    private EditBox alertBox;
    private final List<Button> entryButtons = new ArrayList<>();
    private AlertEntry selectedEntry = null;

    private SliderButton volumeSlider;
    private SliderButton pitchSlider;
    private EditBox soundField;

    public NotificationScreen() {
        super(Component.literal("Notifications"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int leftX = centerX - 150;
        int rightX = centerX + 20;

        // 🔹 Trigger
        triggerBox = new EditBox(this.font, leftX, 70, 140, 20, Component.literal("Trigger"));
        triggerBox.setHint(Component.literal("Trigger text"));
        triggerBox.setBordered(false);
        triggerBox.setMaxLength(Integer.MAX_VALUE);
        this.addRenderableWidget(triggerBox);

        // 🔹 Alert
        alertBox = new EditBox(this.font, leftX, 100, 140, 20, Component.literal("Alert"));
        alertBox.setHint(Component.literal("Alert text"));
        alertBox.setBordered(false);
        alertBox.setMaxLength(Integer.MAX_VALUE);
        this.addRenderableWidget(alertBox);

        // 🔹 Volume Slider
        volumeSlider = new SliderButton(rightX, 70, 140, 20, Component.literal("Volume: 1.0"), 0.5) {
            @Override
            protected void updateMessage() {
                float vol = (float)(this.getSliderValue() * 2.0);
                this.setMessage(Component.literal(String.format("Volume: %.2f", vol)));
            }

            @Override
            protected void applyValue() {}
        };
        this.addRenderableWidget(volumeSlider);

        // 🔹 Pitch Slider
        pitchSlider = new SliderButton(rightX, 100, 140, 20, Component.literal("Pitch: 1.0"), 0.0) {
            @Override
            protected void updateMessage() {
                float pitch = 1f + (float)this.getSliderValue();
                this.setMessage(Component.literal(String.format("Pitch: %.2f", pitch)));
            }

            @Override
            protected void applyValue() {}
        };
        this.addRenderableWidget(pitchSlider);

        // 🔹 Sound ID Textfeld
        soundField = new EditBox(this.font, rightX, 130, 140, 20, Component.literal("Sound ID"));
        soundField.setHint(Component.literal("Sound ID"));
        soundField.setValue("block.note_block.pling");
        this.addRenderableWidget(soundField);

        // 🔹 Save / Update Button
        this.addRenderableWidget(
                Button.builder(Component.literal("Save"), btn -> saveEntry())
                        .bounds(centerX - 100, this.height - 60, 200, 20)
                        .build()
        );

        // 🔹 Back Button
        this.addRenderableWidget(
                Button.builder(Component.literal("Back"), btn -> this.minecraft.setScreen(new MainMenuScreen()))
                        .bounds(centerX - 100, this.height - 30, 200, 20)
                        .build()
        );

        refreshEntryButtons();
    }

    private void saveEntry() {
        String trigger = triggerBox.getValue();
        String alert = alertBox.getValue();
        float volume = (float)(volumeSlider.getSliderValue() * 2.0);
        float pitch = 1f + (float)pitchSlider.getSliderValue();
        String sound = soundField.getValue();

        if (trigger.isEmpty() || alert.isEmpty()) return;

        if (selectedEntry != null) {
            selectedEntry.setTrigger(trigger);
            selectedEntry.setAlert(alert);
            selectedEntry.setVolume(volume);
            selectedEntry.setPitch(pitch);
            selectedEntry.setSoundId(sound);
            selectedEntry = null;
        } else {
            AlertEntry entry = new AlertEntry(trigger, alert);
            entry.setVolume(volume);
            entry.setPitch(pitch);
            entry.setSoundId(sound);
            AlertData.ALERTS.add(entry);
        }

        triggerBox.setValue("");
        alertBox.setValue("");
        volumeSlider.setSliderValue(0.5);
        pitchSlider.setSliderValue(0.0);
        soundField.setValue("block.note_block.pling");

        refreshEntryButtons();

        this.minecraft.getToastManager().addToast(
                SystemToast.multiline(this.minecraft,
                        SystemToast.SystemToastId.NARRATOR_TOGGLE,
                        Component.literal("Saved Notification!"),
                        Component.literal(trigger + " -> " + alert))
        );

        AlertData.save();
    }

    private void refreshEntryButtons() {
        entryButtons.forEach(this::removeWidget);
        entryButtons.clear();

        int startY = 170;
        int centerX = this.width / 2;

        for (AlertEntry entry : AlertData.ALERTS) {
            Button btn = Button.builder(Component.literal(entry.getTrigger() + " -> " + entry.getAlert()), b -> {
                selectedEntry = entry;
                triggerBox.setValue(entry.getTrigger());
                alertBox.setValue(entry.getAlert());
                volumeSlider.setSliderValue(entry.getVolume() / 2f);
                pitchSlider.setSliderValue(entry.getPitch() - 1f);
                soundField.setValue(entry.getSoundId());
            }).bounds(centerX - 100, startY, 200, 20).build();

            Button deleteBtn = Button.builder(Component.literal("X"), b -> {
                AlertData.ALERTS.remove(entry);
                selectedEntry = null;
                triggerBox.setValue("");
                alertBox.setValue("");
                volumeSlider.setSliderValue(0.5);
                pitchSlider.setSliderValue(0.0);
                soundField.setValue("block.note_block.pling");
                refreshEntryButtons();

                this.minecraft.getToastManager().addToast(
                        SystemToast.multiline(this.minecraft,
                                SystemToast.SystemToastId.NARRATOR_TOGGLE,
                                Component.literal("Deleted Notification!"),
                                Component.literal(entry.getTrigger() + " -> " + entry.getAlert()))
                );
                AlertData.save();
            }).bounds(centerX + 130, startY, 30, 20).build();
            deleteBtn.setTooltip(Tooltip.create(Component.literal("Delete this entry")));

            entryButtons.add(btn);
            entryButtons.add(deleteBtn);

            this.addRenderableWidget(btn);
            this.addRenderableWidget(deleteBtn);

            startY += 25;
        }
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        String title = "Notifications";
        context.pose().pushMatrix();
        float scale = 3.0f;
        context.pose().scale(scale, scale);
        context.drawCenteredString(this.font, title, (int)(this.width / 2 / scale), (int)(20 / scale), 0xFFFFFFFF);
        context.pose().popMatrix();
    }

    // 🔹 Hilfsklasse für Slider
    private abstract static class SliderButton extends AbstractSliderButton {

        public SliderButton(int x, int y, int width, int height, Component message, double value) {
            super(x, y, width, height, message, value);
        }

        public double getSliderValue() {
            return this.value;
        }

        public void setSliderValue(double value) {
            this.value = value;
            this.updateMessage();
        }
    }
}