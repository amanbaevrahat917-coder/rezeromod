package com.rezeromod;

import net.minecraftforge.common.config.Configuration;
import java.io.File;

public class ModConfig {
    private static Configuration config;

    public static boolean aiEnabled = true;
    public static String apiUrl = "https://openrouter.ai/api/v1/chat/completions";
    public static String apiKey = "";
    public static String aiModel = "deepseek/deepseek-v4.1-flash-1017";
    public static float chatRadius = 16.0F;
    public static boolean kissCameraZoom = true;

    public static void init(File configFile) {
        config = new Configuration(configFile);
        try {
            config.load();
            aiEnabled = config.getBoolean(
                "aiEnabled", "ai", true,
                "Включить ответы Рем через OpenRouter в чате"
            );
            apiUrl = config.getString(
                "apiUrl", "ai", "https://openrouter.ai/api/v1/chat/completions",
                "URL OpenAI-совместимого API (по умолчанию OpenRouter)"
            );
            apiKey = config.getString(
                "apiKey", "ai", "",
                "Твой ключ OpenRouter (sk-or-v1-...)"
            );
            aiModel = config.getString(
                "aiModel", "ai", "deepseek/deepseek-v4.1-flash-1017",
                "ID модели на OpenRouter"
            );
            chatRadius = config.getFloat(
                "chatRadius", "ai", 16.0F, 3.0F, 64.0F,
                "Радиус в блоках, в котором Рем слышит твой чат"
            );
            kissCameraZoom = config.getBoolean(
                "kissCameraZoom", "client", true,
                "Плавное приближение и наводка камеры при поцелуе"
            );
        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }

    public static void setApiKey(String newKey) {
        apiKey = newKey;
        if (config != null) {
            config.get("ai", "apiKey", "").set(newKey);
            config.save();
        }
    }

    public static void setAiModel(String newModel) {
        aiModel = newModel;
        if (config != null) {
            config.get("ai", "aiModel", "deepseek/deepseek-v4.1-flash-1017").set(newModel);
            config.save();
        }
    }
}
