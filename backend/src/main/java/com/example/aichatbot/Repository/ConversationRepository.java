package com.example.aichatbot.Repository;

import com.example.aichatbot.Entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    // Finds all conversations where a user participates
    List<Conversation> findByParticipants_Id(Long userId);
}
