package com.recipe.recipe_backend.service;

import com.google.gson.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class GeminiService {

    @Value("${ai.gemini.api-key}")
    private String apiKey;

    // 官方示例使用的 URL（v1beta + gemini-2.5-flash）
    private static final String API_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent";

    private final Gson gson = new Gson();

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build();

    /**
     * 调用 Gemini：分析食谱并返回 AI 输出文本（JSON 字符串）
     */
    public String analyzeRecipe(String recipeTitle, String ingredients) {

        log.info(">>> 调用 Gemini 开始: {}", recipeTitle);

        // 构造 Prompt
        String promptText = String.format(
                "分析菜谱: \"%s\"。食材: %s。请返回 JSON: " +
                        "{calories(int), protein(str), fat(str), carbs(str), healthTips(str), suitableFor(str)}",
                recipeTitle, ingredients
        );

        // ==========================
        // 官方文档格式：contents → parts → text
        // ==========================

        JsonObject userPart = new JsonObject();
        userPart.addProperty("text", promptText);

        JsonArray parts = new JsonArray();
        parts.add(userPart);

        JsonObject content = new JsonObject();
        content.add("parts", parts);

        JsonArray contents = new JsonArray();
        contents.add(content);

        // 请求根对象
        JsonObject requestRoot = new JsonObject();
        requestRoot.add("contents", contents);

        // 转为 JSON 字符串
        String jsonBody = gson.toJson(requestRoot);

        // ==========================
        // 构造 HTTP 请求
        // ==========================
        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("x-goog-api-key", apiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(
                        jsonBody,
                        MediaType.get("application/json")
                ))
                .build();

        try {
            long startTime = System.currentTimeMillis();

            try (Response response = client.newCall(request).execute()) {

                long endTime = System.currentTimeMillis();
                log.info("<<< Gemini 响应时间: {} ms", (endTime - startTime));

                if (!response.isSuccessful()) {
                    String err = response.body() != null ? response.body().string() : "";
                    log.error("Gemini API 错误: {} - {}", response.code(), err);
                    throw new RuntimeException("Gemini API 调用失败: " + err);
                }

                String body = response.body().string();
                log.debug("Gemini 原始响应: {}", body);

                return extractContent(body);
            }
        } catch (IOException e) {
            log.error("Gemini 调用网络错误: {}", e.getMessage());
            throw new RuntimeException("Gemini 网络错误", e);
        }
    }

    /**
     * 从 Gemini JSON 响应中提取 text 内容
     */
    private String extractContent(String jsonResponse) {
        JsonObject root = JsonParser.parseString(jsonResponse).getAsJsonObject();

        JsonArray candidates = root.getAsJsonArray("candidates");
        if (candidates == null || candidates.size() == 0) {
            throw new RuntimeException("Gemini 返回空 candidates");
        }

        JsonObject content = candidates
                .get(0).getAsJsonObject()
                .getAsJsonObject("content");

        JsonArray parts = content.getAsJsonArray("parts");
        if (parts == null || parts.size() == 0) {
            throw new RuntimeException("Gemini 返回空 parts");
        }

        return parts
                .get(0).getAsJsonObject()
                .get("text").getAsString();
    }
}
