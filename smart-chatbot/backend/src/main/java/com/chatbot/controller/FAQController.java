package com.chatbot.controller;

import com.chatbot.dto.FAQDto;
import com.chatbot.model.FAQ;
import com.chatbot.service.FAQService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/faqs")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:3000"})
public class FAQController {

    private final FAQService faqService;

    /**
     * Get all FAQs.
     *
     * @return list of all FAQs
     */
    @GetMapping
    public ResponseEntity<List<FAQDto>> getAllFAQs() {
        log.info("Fetching all FAQs");
        List<FAQDto> faqs = faqService.getAllFAQs().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(faqs);
    }

    /**
     * Get FAQ by ID.
     *
     * @param id the FAQ ID
     * @return the FAQ
     */
    @GetMapping("/{id}")
    public ResponseEntity<FAQDto> getFAQById(@PathVariable String id) {
        log.info("Fetching FAQ with ID: {}", id);
        return faqService.getFAQById(id)
                .map(faq -> ResponseEntity.ok(convertToDTO(faq)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Create a new FAQ.
     *
     * @param faq the FAQ to create
     * @return the created FAQ
     */
    @PostMapping
    public ResponseEntity<FAQDto> createFAQ(@RequestBody FAQ faq) {
        log.info("Creating new FAQ: {}", faq.getQuestion());
        FAQ createdFAQ = faqService.createFAQ(faq);
        return ResponseEntity.status(201).body(convertToDTO(createdFAQ));
    }

    /**
     * Update an existing FAQ.
     *
     * @param id the FAQ ID
     * @param faq the updated FAQ data
     * @return the updated FAQ
     */
    @PutMapping("/{id}")
    public ResponseEntity<FAQDto> updateFAQ(@PathVariable String id, @RequestBody FAQ faq) {
        log.info("Updating FAQ with ID: {}", id);
        try {
            FAQ updatedFAQ = faqService.updateFAQ(id, faq);
            return ResponseEntity.ok(convertToDTO(updatedFAQ));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Delete a FAQ.
     *
     * @param id the FAQ ID
     * @return no content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFAQ(@PathVariable String id) {
        log.info("Deleting FAQ with ID: {}", id);
        faqService.deleteFAQ(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Search FAQs by keyword.
     *
     * @param keyword the search keyword
     * @return list of matching FAQs
     */
    @GetMapping("/search")
    public ResponseEntity<List<FAQDto>> searchFAQs(@RequestParam String keyword) {
        log.info("Searching FAQs with keyword: {}", keyword);
        List<FAQDto> faqs = faqService.searchFAQs(keyword).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(faqs);
    }

    /**
     * Get FAQs by category.
     *
     * @param category the category
     * @return list of FAQs in the category
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<FAQDto>> getFAQsByCategory(@PathVariable String category) {
        log.info("Fetching FAQs for category: {}", category);
        List<FAQDto> faqs = faqService.getFAQsByCategory(category).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(faqs);
    }

    /**
     * Initialize sample FAQs.
     *
     * @return success message
     */
    @PostMapping("/init-samples")
    public ResponseEntity<String> initializeSampleFAQs() {
        log.info("Initializing sample FAQs");
        faqService.initializeSampleFAQs();
        return ResponseEntity.ok("Sample FAQs initialized successfully");
    }

    /**
     * Convert FAQ entity to DTO.
     *
     * @param faq the FAQ entity
     * @return the FAQ DTO
     */
    private FAQDto convertToDTO(FAQ faq) {
        return new FAQDto(faq.getId(), faq.getQuestion(), faq.getAnswer(), faq.getCategory());
    }
}
