package com.chatbot.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "faqs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FAQ {

    @Id
    private String id;

    private String question;

    private String answer;

    private String category;

    private Integer relevanceScore;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public FAQ(String question, String answer, String category) {
        this.question = question;
        this.answer = answer;
        this.category = category;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
}
