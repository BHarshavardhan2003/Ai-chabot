package com.example.aichatbot.Controller;

import com.example.aichatbot.DTO.MessageRequest;
import com.example.aichatbot.DTO.MessageResponse;
import com.example.aichatbot.Entity.Conversation;
import com.example.aichatbot.Entity.Message;
import com.example.aichatbot.Repository.ConversationRepository;
import com.example.aichatbot.Repository.MessageRepository;
import com.example.aichatbot.Service.AiService;
import com.example.aichatbot.Service.RateLimiter;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;

@Controller
public class MessageController {

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final AiService aiService;
    private final RateLimiter rateLimiter;

    public MessageController(
            MessageRepository messageRepository,
            ConversationRepository conversationRepository,
            SimpMessagingTemplate messagingTemplate,
            AiService aiService,
            RateLimiter rateLimiter
    ) {
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
        this.messagingTemplate = messagingTemplate;
        this.aiService = aiService;
        this.rateLimiter = rateLimiter;
    }

    @MessageMapping("/chat.send")
    public void send(@Payload MessageRequest dto) {

        // 🔐 Rate limit (use conversationId as key or userId later)
        rateLimiter.check(dto.getConversationId().toString());

        // 1️⃣ Validate conversation
        Conversation conversation = conversationRepository
                .findById(dto.getConversationId())
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        // 2️⃣ Save USER message (never trust sender from client)
        Message userMessage = new Message();
        userMessage.setConversation(conversation);
        userMessage.setSender("USER");
        userMessage.setContent(truncate(dto.getContent(), 2000));
        userMessage.setTimestamp(LocalDateTime.now());

        Message savedUserMsg = messageRepository.save(userMessage);

        // 3️⃣ Broadcast USER message
        messagingTemplate.convertAndSend(
                "/topic/chat/" + conversation.getId(),
                toResponse(savedUserMsg)
        );

        // 4️⃣ Generate AI response WITH CONTEXT ✅
        String aiReplyText = aiService.generateResponse(
                conversation.getId(),
                dto.getContent()
        );

        // 5️⃣ Save AI message
        Message aiMessage = new Message();
        aiMessage.setConversation(conversation);
        aiMessage.setSender("AI");
        aiMessage.setContent(truncate(aiReplyText, 4000));
        aiMessage.setTimestamp(LocalDateTime.now());

        Message savedAiMsg = messageRepository.save(aiMessage);

        // 6️⃣ Broadcast AI message
        messagingTemplate.convertAndSend(
                "/topic/chat/" + conversation.getId(),
                toResponse(savedAiMsg)
        );
    }

    // 🔹 Entity → DTO
    private MessageResponse toResponse(Message message) {
        MessageResponse dto = new MessageResponse();
        dto.setId(message.getId());
        dto.setConversationId(message.getConversation().getId());
        dto.setSender(message.getSender());
        dto.setContent(message.getContent());
        dto.setTimestamp(message.getTimestamp());
        return dto;
    }

    // 🔹 Safety guard
    private String truncate(String text, int max) {
        if (text == null) return "";
        return text.length() <= max ? text : text.substring(0, max);
    }
}
