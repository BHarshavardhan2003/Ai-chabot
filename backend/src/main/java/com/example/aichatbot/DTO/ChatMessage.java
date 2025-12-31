package com.example.aichatbot.DTO;

import lombok.Getter;

public class ChatMessage {

    private Long conversationId;
    private String sender;
    private String content;

    public Long getConversationId(){
        return conversationId;
    }
    public String getSender(){
        return sender;
    }
    public String getContent(){
        return content;
    }

    public void setConversationId(Long conversationId){
        this.conversationId=conversationId;

    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public void setContent(String content) {
        this.content = content;
    }

}
