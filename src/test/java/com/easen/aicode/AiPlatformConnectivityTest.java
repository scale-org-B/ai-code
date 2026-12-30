package com.easen.aicode;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AiPlatformConnectivityTest {

    private static final String LIVE_TEST_FLAG = "AI_LIVE_TEST";

    @Test
    void configuredChatModelCanReachAiPlatform() throws Exception {
        Assumptions.assumeTrue(isLiveTestEnabled(),
                "Set AI_LIVE_TEST=true or -DAI_LIVE_TEST=true to run this paid live connectivity check.");

        Properties properties = loadApplicationProperties();
        String baseUrl = requiredProperty(properties, "langchain4j.open-ai.chat-model.base-url");
        String apiKey = requiredProperty(properties, "langchain4j.open-ai.chat-model.api-key");
        String modelName = requiredProperty(properties, "langchain4j.open-ai.chat-model.model-name");

        assertTrue(!apiKey.equalsIgnoreCase("YOUR_API_KEY"), "AI api-key is still a placeholder.");

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        String requestBody = """
                {
                  "model": "%s",
                  "messages": [
                    {"role": "user", "content": "Reply with exactly: pong"}
                  ],
                  "max_tokens": 16,
                  "temperature": 0
                }
                """.formatted(escapeJson(modelName));

        List<String> errors = new ArrayList<>();
        for (String chatUrl : candidateChatCompletionUrls(baseUrl)) {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(chatUrl))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200 && response.body().contains("\"choices\"")) {
                return;
            }
            errors.add(chatUrl + " -> HTTP " + response.statusCode() + ": " + abbreviate(response.body()));
        }

        throw new AssertionError("Configured AI platform did not return a valid chat completion. "
                + "Tried endpoints: " + String.join(" | ", errors));
    }

    private static Properties loadApplicationProperties() {
        YamlPropertiesFactoryBean factoryBean = new YamlPropertiesFactoryBean();
        factoryBean.setResources(new ClassPathResource("application.yml"));
        Properties properties = factoryBean.getObject();
        if (properties == null) {
            throw new IllegalStateException("Cannot load application.yml");
        }
        return properties;
    }

    private static boolean isLiveTestEnabled() {
        return "true".equalsIgnoreCase(System.getenv(LIVE_TEST_FLAG))
                || "true".equalsIgnoreCase(System.getProperty(LIVE_TEST_FLAG));
    }

    private static String requiredProperty(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required AI property: " + key);
        }
        return value.trim();
    }

    private static List<String> candidateChatCompletionUrls(String baseUrl) {
        String normalized = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        if (normalized.endsWith("/chat/completions")) {
            return List.of(normalized);
        }
        if (normalized.endsWith("/v1")) {
            return List.of(normalized + "/chat/completions");
        }
        return List.of(normalized + "/chat/completions", normalized + "/v1/chat/completions");
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private static String abbreviate(String body) {
        if (body == null) {
            return "";
        }
        String singleLine = body.replaceAll("\\s+", " ").trim();
        return singleLine.length() <= 300 ? singleLine : singleLine.substring(0, 300) + "...";
    }
}
