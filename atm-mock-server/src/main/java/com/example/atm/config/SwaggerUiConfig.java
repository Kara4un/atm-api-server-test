package com.example.atm.config;

import org.springdoc.core.customizers.SwaggerUiConfigParametersCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerUiConfig {

    @Bean
    public SwaggerUiConfigParametersCustomizer swaggerUiConfigParametersCustomizer() {
        return config -> {
            config.setFilter(true);
            config.setDisplayRequestDuration(true);
        };
    }
}
