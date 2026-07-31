package com.fitmind.common;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.HashMap;
import java.util.Map;

/**
 * Production hardening: if spring.ai.openai.api-key is missing or blank
 * (e.g. DEEPSEEK_API_KEY set to empty string in Render/Vercel env),
 * substitute a non-blank placeholder so the OpenAI starter can create its
 * beans and the application starts. Real keys pass through untouched.
 */
public class OpenAiKeyDefaults implements EnvironmentPostProcessor {

    private static final String PLACEHOLDER = "sk-prod-placeholder";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String key = environment.getProperty("spring.ai.openai.api-key");
        if (key == null || key.isBlank()) {
            Map<String, Object> props = new HashMap<>();
            props.put("spring.ai.openai.api-key", PLACEHOLDER);
            environment.getPropertySources()
                    .addFirst(new MapPropertySource("openAiKeyDefaults", props));
        }
    }
}
