package com.example.aichatbot.DTO;

import java.time.LocalDateTime;

public class ConversationResponse {

    private Long id;
    private LocalDateTime createdAt;

    // GETTERS & SETTERS

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
