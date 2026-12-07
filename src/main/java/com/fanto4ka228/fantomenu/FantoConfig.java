package com.fanto4ka228.fantomenu;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FantoConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("fantomenu.txt");

    public static boolean swapEnabled = false;

    private FantoConfig() {
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                swapEnabled = Boolean.parseBoolean(Files.readString(FILE).trim());
            }
        } catch (IOException e) {
            System.err.println("[FantoMenu] Не удалось прочитать конфиг: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, Boolean.toString(swapEnabled));
        } catch (IOException e) {
            System.err.println("[FantoMenu] Не удалось сохранить конфиг: " + e.getMessage());
        }
    }
}
