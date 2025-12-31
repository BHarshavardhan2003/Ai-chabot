package com.example.aichatbot.Controller;

import com.example.aichatbot.Entity.Conversation;
import com.example.aichatbot.Entity.User;
import com.example.aichatbot.Repository.ConversationRepository;
import com.example.aichatbot.Repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Set;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;

    public ConversationController(ConversationRepository conversationRepository,
                                  UserRepository userRepository) {
        this.conversationRepository = conversationRepository;
        this.userRepository = userRepository;
    }

    // Create new conversation
    @PostMapping
    public ResponseEntity<Conversation> createConversation(
            @RequestBody Set<Long> participantIds,
            Authentication authentication) {

        if (participantIds == null || participantIds.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        Set<User> participants = new HashSet<>();
        for (Long id : participantIds) {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("User not found: " + id));
            participants.add(user);
        }

        Conversation conversation = new Conversation();
        conversation.setParticipants(participants);
        conversationRepository.save(conversation);

        return ResponseEntity.ok(conversation);
    }
}
