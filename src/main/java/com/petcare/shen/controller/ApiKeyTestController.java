package com.petcare.shen.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
public class ApiKeyTestController {

    @Value("${gemini.api.key:}")
    private String geminiKey;

    @Value("${huggingface.api.token:}")
    private String hfToken;

    @GetMapping("/test-gemini")
    public String testGemini() {
        return "Gemini Test Skipped (Focused on HuggingFace)";
    }

    @GetMapping("/test-hf")
    public String testHuggingFace() {
        if (hfToken == null || hfToken.isEmpty()) {
            return "❌ Chưa cấu hình Hugging Face Token!";
        }

        StringBuilder result = new StringBuilder();
        result.append("🔍 <strong>Kiểm tra kết nối Hugging Face (Updated)</strong><br>");
        result.append("Token: ").append(hfToken.substring(0, 5)).append("...<br><br>");

        RestTemplate rest = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(hfToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Test 1: Model Text simple (gpt2) via Router
        String urlText = "https://router.huggingface.co/models/gpt2";
        try {
            String payload = "{\"inputs\": \"Hello world\"}";
            ResponseEntity<String> response = rest.postForEntity(urlText, new HttpEntity<>(payload, headers),
                    String.class);
            result.append("✅ <strong>Endpoint chuẩn (router) + GPT2:</strong> OK!<br>");
            result.append("Status: ").append(response.getStatusCode()).append("<br>");
        } catch (Exception e) {
            result.append("❌ <strong>Endpoint chuẩn (router) + GPT2:</strong> LỖI<br>");
            result.append("Error: ").append(e.getMessage()).append("<br>");
        }

        result.append("<hr>");

        // Test 2: Model Vision (ViT-GPT2) - Model mới
        String urlBlip = "https://router.huggingface.co/models/nlpconnect/vit-gpt2-image-captioning";
        try {
            // Send simple text input just to check endpoint reachability (will fail 400/500
            // but not 404/410 if alive)
            String payload = "{\"inputs\": \"test\"}";
            rest.postForEntity(urlBlip, new HttpEntity<>(payload, headers), String.class);
            result.append("⚠️ <strong>nlpconnect/vit-gpt2-image-captioning:</strong> Kết nối được (Model sống).<br>");
        } catch (Exception e) {
            result.append("❌ <strong>nlpconnect/vit-gpt2-image-captioning:</strong> LỖI<br>");
            result.append("Error: ").append(e.getMessage()).append("<br>");
        }

        return result.toString();
    }
}
