package com.exemaddons.alertmod;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class AlertData {

    public static final List<AlertEntry> ALERTS = new ArrayList<>();
    private static final Gson GSON = new Gson();
    private static final Type LIST_TYPE = new TypeToken<List<AlertEntry>>() {}.getType();

    private static File getFile() {
        Path configDir = FabricLoader.getInstance().getConfigDir();
        return configDir.resolve("exemaddons.json").toFile();
    }

    public static void load() {
        try {
            File file = getFile();
            if (!file.exists()) return;

            FileReader reader = new FileReader(file);
            List<AlertEntry> list = GSON.fromJson(reader, LIST_TYPE);
            reader.close();

            if (list != null) {
                ALERTS.clear();
                ALERTS.addAll(list);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void save() {
        try {
            FileWriter writer = new FileWriter(getFile());
            GSON.toJson(ALERTS, writer);
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}