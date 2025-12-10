package com.chatbot.service;

import com.chatbot.model.FAQ;
import com.chatbot.repository.FAQRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class FAQService {

    private final FAQRepository faqRepository;

    /**
     * Get all FAQs.
     *
     * @return list of all FAQs
     */
    public List<FAQ> getAllFAQs() {
        log.info("Fetching all FAQs");
        return faqRepository.findAll();
    }

    /**
     * Get FAQ by ID.
     *
     * @param id the FAQ ID
     * @return optional FAQ
     */
    public Optional<FAQ> getFAQById(String id) {
        log.info("Fetching FAQ with ID: {}", id);
        return faqRepository.findById(id);
    }

    /**
     * Create a new FAQ.
     *
     * @param faq the FAQ to create
     * @return created FAQ
     */
    public FAQ createFAQ(FAQ faq) {
        log.info("Creating new FAQ: {}", faq.getQuestion());
        return faqRepository.save(faq);
    }

    /**
     * Update an existing FAQ.
     *
     * @param id the FAQ ID
     * @param updatedFAQ the updated FAQ data
     * @return updated FAQ
     */
    public FAQ updateFAQ(String id, FAQ updatedFAQ) {
        log.info("Updating FAQ with ID: {}", id);
        return faqRepository.findById(id)
                .map(faq -> {
                    faq.setQuestion(updatedFAQ.getQuestion());
                    faq.setAnswer(updatedFAQ.getAnswer());
                    faq.setCategory(updatedFAQ.getCategory());
                    return faqRepository.save(faq);
                })
                .orElseThrow(() -> new RuntimeException("FAQ not found with ID: " + id));
    }

    /**
     * Delete a FAQ.
     *
     * @param id the FAQ ID
     */
    public void deleteFAQ(String id) {
        log.info("Deleting FAQ with ID: {}", id);
        faqRepository.deleteById(id);
    }

    /**
     * Search FAQs by keyword.
     *
     * @param keyword the search keyword
     * @return list of matching FAQs
     */
    public List<FAQ> searchFAQs(String keyword) {
        log.info("Searching FAQs with keyword: {}", keyword);
        return faqRepository.searchByKeyword(keyword);
    }

    /**
     * Get FAQs by category.
     *
     * @param category the category
     * @return list of FAQs in the category
     */
    public List<FAQ> getFAQsByCategory(String category) {
        log.info("Fetching FAQs for category: {}", category);
        return faqRepository.findByCategory(category);
    }

    /**
     * Initialize sample FAQs for testing.
     */
    public void initializeSampleFAQs() {
        if (faqRepository.count() == 0) {
            log.info("Initializing sample FAQs");

            FAQ faq1 = new FAQ("What are your hours of operation?",
                    "We are open Monday to Friday from 9 AM to 6 PM, and Saturday from 10 AM to 4 PM. We are closed on Sundays.",
                    "General");

            FAQ faq2 = new FAQ("How do I reset my password?",
                    "To reset your password, click on the 'Forgot Password' link on the login page. Enter your email address and follow the instructions sent to your inbox.",
                    "Account");

            FAQ faq3 = new FAQ("What payment methods do you accept?",
                    "We accept all major credit cards (Visa, MasterCard, American Express), PayPal, and bank transfers.",
                    "Payments");

            FAQ faq4 = new FAQ("How can I track my order?",
                    "Once your order is shipped, you'll receive an email with a tracking number. You can use this number to track your package on our website.",
                    "Orders");

            FAQ faq5 = new FAQ("What is your return policy?",
                    "We offer a 30-day money-back guarantee on all products. Items must be unused and in original packaging.",
                    "Returns");

            FAQ faq6 = new FAQ("How do I contact customer support?",
                    "You can reach our support team via email at support@company.com, phone at 1-800-123-4567, or through the live chat on our website.",
                    "Support");

            faqRepository.saveAll(List.of(faq1, faq2, faq3, faq4, faq5, faq6));
            log.info("Sample FAQs initialized");
        }
    }
}
