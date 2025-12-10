package com.chatbot.controller;

import com.chatbot.dto.ChatRequest;
import com.chatbot.dto.ChatResponse;
import com.chatbot.model.FAQ;
import com.chatbot.service.FAQService;
import com.chatbot.service.LLMService;
import com.chatbot.service.RAGService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class ChatController {

    private final RAGService ragService;
    private final LLMService llmService;
    private final FAQService faqService;

    /**
     * Main endpoint to process user queries using RAG pipeline.
     *
     * @param chatRequest the user's query and metadata
     * @return the chatbot's response with retrieved context
     */
    @PostMapping("/query")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest chatRequest) {
        log.info("Processing chat request: {}", chatRequest.getUserQuery());

        try {
            String userQuery = chatRequest.getUserQuery();
            String userId = chatRequest.getUserId() != null ? chatRequest.getUserId() : "anonymous";

            // Step 1: Retrieve relevant FAQs (Retrieval)
            List<FAQ> retrievedFAQs = ragService.retrieveRelevantFAQs(userQuery, 3);
            log.info("Retrieved {} relevant FAQs", retrievedFAQs.size());

            // Step 2: Format context from retrieved FAQs (Augmentation)
            String context = ragService.formatContextFromFAQs(retrievedFAQs);
            String augmentedPrompt = ragService.constructAugmentedPrompt(context, userQuery);

            // Step 3: Call LLM with augmented prompt (Generation)
            String botResponse = llmService.generateResponse(augmentedPrompt);
            log.info("Generated response from LLM");

            // Step 4: Save conversation for persistence
            llmService.saveConversation(userId, userQuery, botResponse, context);

            // Build response
            ChatResponse response = new ChatResponse(
                    botResponse,
                    retrievedFAQs.stream()
                            .map(FAQ::getQuestion)
                            .collect(Collectors.toList()),
                    java.util.UUID.randomUUID().toString(),
                    "success",
                    System.currentTimeMillis()
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error processing chat request: {}", e.getMessage(), e);
            ChatResponse errorResponse = new ChatResponse(
                    "I apologize, but an error occurred while processing your request. Please try again.",
                    null,
                    null,
                    "error",
                    System.currentTimeMillis()
            );
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * Health check endpoint.
     *
     * @return status message
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Chatbot service is running");
    }
}
