package com.example.aichatbot.Service;


import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimiter {

    private final Map<String, Long> lastRequest = new ConcurrentHashMap<>();
    private static final long COOLDOWN_MS = 2000;

    public void check(String userId) {
        long now = System.currentTimeMillis();
        long last = lastRequest.getOrDefault(userId, 0L);

        if (now - last < COOLDOWN_MS) {
            throw new RuntimeException("Too many requests");
        }

        lastRequest.put(userId, now);
    }
}
