package com.example.aichatbot.Util;


import com.example.aichatbot.Constants.PromptConstants;
import com.example.aichatbot.Entity.Message;
import com.example.aichatbot.Repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;


import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
public class PromptBuilder {

    @Autowired
    private MessageRepository messageRepository;

    public List<Map<String, String>> build(
            Long conversationId,
            String userInput
    ) {

        List<Map<String, String>> messages = new ArrayList<>();

        // System prompt
        messages.add(Map.of(
                "role", "system",
                "content", PromptConstants.SYSTEM_PROMPT
        ));

        Pageable limit = PageRequest.of(0, 6);
        List<Message> history =
                messageRepository.findLastMessages(conversationId, limit);

        Collections.reverse(history);

        for (Message m : history) {
            messages.add(Map.of(
                    "role", m.getSender().equals("USER") ? "user" : "assistant",
                    "content", truncate(m.getContent(), 1000)
            ));
        }

        messages.add(Map.of(
                "role", "user",
                "content", truncate(userInput, 1000)
        ));

        return messages;
    }

    private String truncate(String text, int max) {
        return text == null ? "" :
                text.length() <= max ? text : text.substring(0, max);
    }
}
