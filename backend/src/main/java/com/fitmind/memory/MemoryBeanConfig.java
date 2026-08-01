package com.fitmind.memory;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.UUID;

@Configuration
@EnableConfigurationProperties
public class MemoryBeanConfig {

    /**
     * Provides the default user ID used in this demo deployment.
     * In production, this would be resolved from authentication context.
     */
    @Bean
    public UUID defaultUserId() {
        return UUID.fromString("00000000-0000-0000-0000-000000000001");
    }
}
