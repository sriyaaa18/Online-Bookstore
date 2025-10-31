package com.bookstore.openai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Component
public class OpenAIClient {

    @Value("${openai.api.url:https://api.openai.com/v1}")
    private String openaiUrl;

    @Value("${openai.api.key:}")
    private String apiKey;

    private final RestTemplate rest = new RestTemplate();

    public String chatCompletionPlainText(List<Map<String,String>> messages, String model, int maxTokens) {
        String url = openaiUrl + "/chat/completions";
        Map<String,Object> body = new HashMap<>();
        body.put("model", model);
        body.put("messages", messages);
        body.put("max_tokens", maxTokens);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        HttpEntity<Map<String,Object>> request = new HttpEntity<>(body, headers);
        ResponseEntity<Map> resp = rest.postForEntity(url, request, Map.class);
        try {
            Map choice0 = (Map)((List)resp.getBody().get("choices")).get(0);
            Map message = (Map)choice0.get("message");
            return (String) message.get("content");
        } catch (Exception e) {
            return "OpenAI error: " + e.getMessage();
        }
    }
}
