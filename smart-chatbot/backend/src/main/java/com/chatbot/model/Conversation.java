package com.chatbot.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "conversations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Conversation {

    @Id
    private String id;

    private String userId;

    private String userMessage;

    private String botResponse;

    private String retrievedContext;

    private LocalDateTime timestamp;

    public Conversation(String userId, String userMessage, String botResponse, String retrievedContext) {
        this.userId = userId;
        this.userMessage = userMessage;
        this.botResponse = botResponse;
        this.retrievedContext = retrievedContext;
        this.timestamp = LocalDateTime.now();
    }
}
