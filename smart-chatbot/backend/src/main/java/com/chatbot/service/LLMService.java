package com.chatbot.service;

import com.chatbot.model.Conversation;
import com.chatbot.repository.ConversationRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class LLMService {

    private final WebClient.Builder webClientBuilder;
    private final ConversationRepository conversationRepository;
    private final ObjectMapper objectMapper;

    @Value("${llm.openrouter.api-key}")
    private String apiKey;

    @Value("${llm.openrouter.base-url}")
    private String baseUrl;

    @Value("${llm.openrouter.model}")
    private String model;

    @Value("${llm.openrouter.timeout}")
    private long timeout;

    /**
     * Call OpenRouter API to generate a response based on the augmented prompt.
     *
     * @param augmentedPrompt the complete prompt including context and query
     * @return the LLM's response
     */
    public String generateResponse(String augmentedPrompt) {
        log.info("Generating response using LLM");

        try {
            Map<String, Object> requestBody = buildRequestBody(augmentedPrompt);

            Mono<String> response = webClientBuilder.build()
                    .post()
                    .uri(baseUrl + "/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .header("HTTP-Referer", "https://chatbot.example.com")
                    .header("X-Title", "Smart Customer Support Chatbot")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class);

            String result = response.block();
            String extractedResponse = extractResponseText(result);

            log.info("Successfully generated response from LLM");
            return extractedResponse;

        } catch (Exception e) {
            log.error("Error calling LLM: {}", e.getMessage());
            return "I apologize, but I encountered an error while processing your request. Please try again.";
        }
    }

    /**
     * Build the request body for the OpenRouter API call.
     *
     * @param prompt the augmented prompt
     * @return request body as a map
     */
    private Map<String, Object> buildRequestBody(String prompt) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("temperature", 0.7);
        body.put("max_tokens", 1500);

        Map<String, String> message = new HashMap<>();
        message.put("role", "user");
        message.put("content", prompt);

        body.put("messages", new Map[]{message});

        return body;
    }

    /**
     * Extract the response text from the OpenRouter API response.
     *
     * @param responseJson the JSON response from the API
     * @return extracted response text
     */
    private String extractResponseText(String responseJson) {
        try {
            JsonNode root = objectMapper.readTree(responseJson);
            return root.path("choices")
                    .get(0)
                    .path("message")
                    .path("content")
                    .asText();
        } catch (Exception e) {
            log.error("Error parsing LLM response: {}", e.getMessage());
            return "Unable to process the response. Please try again.";
        }
    }

    /**
     * Save conversation to MongoDB for persistence.
     *
     * @param userId the user ID
     * @param userMessage the user's message
     * @param botResponse the bot's response
     * @param retrievedContext the retrieved FAQ context
     */
    public void saveConversation(String userId, String userMessage, String botResponse, String retrievedContext) {
        try {
            Conversation conversation = new Conversation(userId, userMessage, botResponse, retrievedContext);
            conversationRepository.save(conversation);
            log.info("Conversation saved for user: {}", userId);
        } catch (Exception e) {
            log.error("Error saving conversation: {}", e.getMessage());
        }
    }
}
