package com.fitmind;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@EnableScheduling
@SpringBootApplication
public class FitMindApplication {

    public static void main(String[] args) {
        SpringApplication.run(FitMindApplication.class, args);
    }

    @Component
    public static class AiProviderLogger {

        private static final Logger log = LoggerFactory.getLogger(AiProviderLogger.class);

        private final String provider;
        private final boolean hasDeepSeekKey;

        public AiProviderLogger(
                @Value("${fitmind.ai.provider:mock}") String provider,
                @Value("${DEEPSEEK_API_KEY:}") String deepSeekApiKey) {
            this.provider = provider;
            this.hasDeepSeekKey = deepSeekApiKey != null && !deepSeekApiKey.isBlank()
                    && !"sk-prod-placeholder".equals(deepSeekApiKey);
        }

        @PostConstruct
        public void logProvider() {
            log.info("AI Provider = {}", provider);
            log.info("DeepSeek API key configured = {}", hasDeepSeekKey);
        }
    }
}
