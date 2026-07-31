package com.fitmind.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS configuration for cloud deployment.
 *
 * Default allowed origins include Vercel preview/domains and Render,
 * plus localhost for local development. Override via the
 * `CORS_ALLOWED_ORIGINS` environment variable (comma-separated patterns).
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String[] allowedOrigins;

    public WebConfig(@Value("${fitmind.cors.allowed-origins:"
            + "http://localhost:*,http://127.0.0.1:*,"
            + "https://*.vercel.app,https://*.onrender.com}") String allowedOrigins) {
        this.allowedOrigins = allowedOrigins.split(",");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                .allowedHeaders("*");
    }
}
