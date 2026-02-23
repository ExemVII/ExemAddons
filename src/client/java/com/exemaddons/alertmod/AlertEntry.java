package com.exemaddons.alertmod;

public class AlertEntry {

    private String trigger;
    private String alert;

    private float volume;
    private float pitch;
    private String soundId;

    public AlertEntry() {}

    public AlertEntry(String trigger, String alert) {
        this(trigger, alert, 1.0f, 1.0f, "minecraft:block.note_block.pling");
    }

    public AlertEntry(String trigger, String alert, float volume, float pitch, String soundId) {
        this.trigger = trigger;
        this.alert = alert;
        this.volume = volume;
        this.pitch = pitch;
        this.soundId = soundId;
    }

    public String getTrigger() {
        return trigger;
    }

    public String getAlert() {
        return alert;
    }

    public float getVolume() {
        return volume;
    }

    public float getPitch() {
        return pitch;
    }

    public String getSoundId() {
        return soundId;
    }

    public void setTrigger(String trigger) {
        this.trigger = trigger;
    }

    public void setAlert(String alert) {
        this.alert = alert;
    }

    public void setVolume(float volume) {
        this.volume = volume;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public void setSoundId(String soundId) {
        this.soundId = soundId;
    }

    @Override
    public String toString() {
        return trigger + " -> " + alert;
    }
}
