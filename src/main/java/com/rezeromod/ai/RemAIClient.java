package com.rezeromod.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.rezeromod.ModConfig;
import com.rezeromod.entity.EntityRem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentString;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class RemAIClient {

    public static void askRemAsync(final EntityPlayerMP player, final EntityRem rem, final String playerMessage) {
        final String apiKey = ModConfig.apiKey.trim();
        if (apiKey.isEmpty()) {
            // Оффлайн-фолбэк, если ключ ещё не вставлен, но игрок обратился к Рем
            String lower = playerMessage.toLowerCase();
            if (lower.contains("рем") || lower.contains("rem")) {
                player.sendMessage(new TextComponentString("§b[Рем]§f Да, Рем внимательно слушает вас! §7(Чтобы включить ИИ, добавь apiKey в config/rezeromod.cfg)"));
            }
            return;
        }

        final int affection = rem.getAffection();
        final boolean oni = rem.isOniMode();
        final int lastAction = rem.getLastAction();
        final List<String[]> historyCopy;
        synchronized (rem.chatMemory) {
            historyCopy = new ArrayList<String[]>(rem.chatMemory);
        }

        CompletableFuture.runAsync(() -> {
            try {
                String actionContext = "";
                if (lastAction == EntityRem.ACTION_KISS) {
                    actionContext = " Игрок совсем недавно поцеловал тебя в губы, ты всё ещё очень смущена и счастлива.";
                } else if (lastAction == EntityRem.ACTION_PAT) {
                    actionContext = " Игрок недавно нежно погладил тебя по голове.";
                }

                String systemPrompt = "Ты Рем из аниме Re:Zero. Говори на русском языке, коротко (1-2 предложения), "
                    + "тепло, преданно и вежливо, иногда называя себя в третьем лице 'Рем'. "
                    + "Текущая привязанность к игроку: " + affection + "/100. "
                    + (oni ? "Сейчас ты в боевом режиме Они с рогом на лбу и защищаешь игрока." : "Сейчас спокойная обстановка, ты ходишь рядом с игроком.")
                    + actionContext
                    + " Если реплика игрока смущает тебя или это комплимент, начни ответ с тега [BLUSH]. "
                    + "Если реплика тебя очень радует, начни ответ с тега [HAPPY].";

                JsonArray messages = new JsonArray();

                JsonObject sysMsg = new JsonObject();
                sysMsg.addProperty("role", "system");
                sysMsg.addProperty("content", systemPrompt);
                messages.add(sysMsg);

                for (String[] pair : historyCopy) {
                    JsonObject histMsg = new JsonObject();
                    histMsg.addProperty("role", pair[0]);
                    histMsg.addProperty("content", pair[1]);
                    messages.add(histMsg);
                }

                JsonObject userMsg = new JsonObject();
                userMsg.addProperty("role", "user");
                userMsg.addProperty("content", playerMessage);
                messages.add(userMsg);

                JsonObject payload = new JsonObject();
                payload.addProperty("model", ModConfig.aiModel);
                payload.add("messages", messages);
                payload.addProperty("max_tokens", 140);
                payload.addProperty("temperature", 0.85);

                HttpURLConnection conn = (HttpURLConnection) new URL(ModConfig.apiUrl).openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Authorization", "Bearer " + apiKey);
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoOutput(true);
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(12000);

                byte[] bodyBytes = payload.toString().getBytes(StandardCharsets.UTF_8);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(bodyBytes);
                }

                int code = conn.getResponseCode();
                InputStream stream = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();
                String responseText = readAll(stream);
                if (code < 200 || code >= 300) {
                    return;
                }

                JsonObject root = new JsonParser().parse(responseText).getAsJsonObject();
                String rawReply = root.getAsJsonArray("choices")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsString().trim();

                final boolean shouldBlush = rawReply.contains("[BLUSH]");
                final boolean shouldHappy = rawReply.contains("[HAPPY]");
                final String cleanReply = rawReply
                    .replace("[BLUSH]", "")
                    .replace("[HAPPY]", "")
                    .trim();

                if (cleanReply.isEmpty() || player.getServer() == null) return;

                player.getServer().addScheduledTask(() -> {
                    if (!rem.isEntityAlive()) return;
                    rem.addMemory("user", playerMessage);
                    rem.addMemory("assistant", cleanReply);

                    if (shouldBlush) {
                        rem.setShyTimer(85);
                        rem.setShySide(rem.getRNG().nextBoolean() ? 1 : -1);
                    }
                    if (shouldHappy) {
                        rem.world.setEntityState(rem, (byte) 7);
                    }
                    player.sendMessage(new TextComponentString("§b[Рем]§f " + cleanReply));
                });

            } catch (Exception ignored) {
            }
        });
    }

    private static String readAll(InputStream stream) throws Exception {
        if (stream == null) return "";
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return sb.toString();
    }
}
