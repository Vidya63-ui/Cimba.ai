package com.chatbot.config;

import com.chatbot.service.FAQService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializationConfig {

    private final FAQService faqService;

    @Bean
    public CommandLineRunner initializeData() {
        return args -> {
            log.info("Initializing application data");
            faqService.initializeSampleFAQs();
            log.info("Data initialization completed");
        };
    }
}
