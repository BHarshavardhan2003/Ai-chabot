package com.example.aichatbot.Service;

import com.example.aichatbot.Util.PromptBuilder;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class AiService {

    @Autowired
    private PromptBuilder promptBuilder;

    private final RestTemplate restTemplate = new RestTemplate();
    private final String OLLAMA_URL = "http://localhost:11434/api/chat";


    @Async
    public CompletableFuture<String> generateResponse(
            Long conversationId,
            String userInput
    ) {
        List<Map<String, String>> prompt =
                promptBuilder.build(conversationId, userInput);

        String result = callWithRetry(prompt);
        return CompletableFuture.completedFuture(result);
    }



    private String callWithRetry(List<Map<String, String>> messages) {

        int retries = 3;
        long delay = 1000;

        for (int i = 1; i <= retries; i++) {
            try {
                return callOllama(messages);
            } catch (Exception e) {
                if (i == retries) throw e;
                try { Thread.sleep(delay); } catch (Exception ignored) {}
                delay *= 2;
            }
        }
        return "AI unavailable.";
    }

    private String callOllama(List<Map<String, String>> messages) {

        Map<String, Object> body = Map.of(
                "model", "qwen2.5:1.5b",
                "messages", messages,
                "stream", false
        );

        ResponseEntity<JsonNode> response =
                restTemplate.postForEntity(
                        OLLAMA_URL,
                        body,
                        JsonNode.class
                );

        return response.getBody()
                .get("message")
                .get("content")
                .asText();
    }
}

