package com.chatbot.service;

import com.chatbot.model.FAQ;
import com.chatbot.repository.FAQRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
public class RAGService {

    private final FAQRepository faqRepository;

    /**
     * Retrieve relevant FAQ entries based on the user's query.
     * Uses keyword matching to simulate vector similarity search.
     *
     * @param query the user's query string
     * @param maxResults maximum number of FAQ entries to return
     * @return list of relevant FAQ entries
     */
    public List<FAQ> retrieveRelevantFAQs(String query, int maxResults) {
        log.info("Retrieving relevant FAQs for query: {}", query);

        try {
            // Split query into keywords
            String[] keywords = query.toLowerCase().split("\\s+");

            // Search for FAQs matching any keyword
            List<FAQ> results = Stream.of(keywords)
                    .flatMap(keyword -> faqRepository.searchByKeyword(keyword).stream())
                    .distinct()
                    .limit(maxResults)
                    .collect(Collectors.toList());

            // If no results, return a broader search
            if (results.isEmpty()) {
                results = faqRepository.findAll().stream()
                        .limit(maxResults)
                        .collect(Collectors.toList());
            }

            log.info("Found {} relevant FAQs", results.size());
            return results;
        } catch (Exception e) {
            log.error("Error retrieving FAQs: {}", e.getMessage());
            return faqRepository.findAll().stream()
                    .limit(maxResults)
                    .collect(Collectors.toList());
        }
    }

    /**
     * Format retrieved FAQs into a context string for the LLM prompt.
     *
     * @param faqs list of FAQ entries
     * @return formatted context string
     */
    public String formatContextFromFAQs(List<FAQ> faqs) {
        StringBuilder context = new StringBuilder();
        context.append("CONTEXT:\n");
        context.append("---\n");

        for (int i = 0; i < faqs.size(); i++) {
            FAQ faq = faqs.get(i);
            context.append(String.format("FAQ %d:\n", i + 1));
            context.append(String.format("Q: %s\n", faq.getQuestion()));
            context.append(String.format("A: %s\n", faq.getAnswer()));
            context.append("---\n");
        }

        return context.toString();
    }

    /**
     * Construct the augmented prompt for the LLM by combining context and query.
     *
     * @param context the retrieved context from FAQs
     * @param userQuery the user's query
     * @return augmented prompt
     */
    public String constructAugmentedPrompt(String context, String userQuery) {
        return String.format(
                "You are a helpful customer support chatbot. Your answers MUST be based ONLY on the provided context. " +
                "If the context does not contain the answer, state clearly that you cannot find the relevant information.\n\n" +
                "%s\n\n" +
                "CUSTOMER QUERY: %s\n\n" +
                "Please provide a helpful and accurate response based on the context above.",
                context,
                userQuery
        );
    }
}
