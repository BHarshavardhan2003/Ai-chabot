package com.example.aichatbot.Repository;

import com.example.aichatbot.Entity.Message;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByConversation_IdOrderByTimestampAsc(Long conversationId);
    List<Message> findTop6ByConversationIdOrderByTimestampDesc(Long conversationId);
    @Query("""
    SELECT m FROM Message m
    WHERE m.conversation.id = :conversationId
    ORDER BY m.timestamp DESC
    """)
    List<Message> findLastMessages(
            @Param("conversationId") Long conversationId,
            Pageable pageable
    );
}
