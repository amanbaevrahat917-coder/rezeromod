package com.rezeromod;

import net.minecraftforge.common.config.Configuration;
import java.io.File;

public class ModConfig {
    public static boolean aiEnabled = true;
    public static String apiUrl = "https://api.groq.com/openai/v1/chat/completions";
    public static String apiKey = "";
    public static String aiModel = "llama-3.3-70b-versatile";
    public static float chatRadius = 16.0F;
    public static boolean kissCameraZoom = true;

    public static void init(File configFile) {
        Configuration config = new Configuration(configFile);
        try {
            config.load();
            aiEnabled = config.getBoolean(
                "aiEnabled", "ai", true,
                "Включить ответы Рем через нейросеть в чате"
            );
            apiUrl = config.getString(
                "apiUrl", "ai", "https://api.groq.com/openai/v1/chat/completions",
                "URL OpenAI-совместимого API (Groq, OpenRouter, OpenAI и т.д.)"
            );
            apiKey = config.getString(
                "apiKey", "ai", "",
                "Твой API-ключ (вставь локально в config/rezeromod.cfg, не заливай на GitHub)"
            );
            aiModel = config.getString(
                "aiModel", "ai", "llama-3.3-70b-versatile",
                "Название модели (например llama-3.3-70b-versatile для Groq)"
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
}
