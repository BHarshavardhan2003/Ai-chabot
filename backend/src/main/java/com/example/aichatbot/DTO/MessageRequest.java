package com.example.aichatbot.DTO;

public class MessageRequest {
    private Long conversationId;
    private String content;
    private String sender;

    // getters & setters
    public Long getConversationId() { return conversationId; }
    public void setConversationId(Long conversationId) { this.conversationId = conversationId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public void setSender(String sender){
        this.sender=sender;
    }
    public String getSender(){
        return sender;
    }
}
