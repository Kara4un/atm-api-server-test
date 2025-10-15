package com.example.atm.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public GroupedOpenApi coreApi() {
        return GroupedOpenApi.builder()
            .group("core")
            .pathsToMatch("/api/v1/core/**")
            .build();
    }

    @Bean
    public GroupedOpenApi deterministicApi() {
        return GroupedOpenApi.builder()
            .group("det")
            .pathsToMatch("/api/v1/det/**")
            .build();
    }

    @Bean
    public OpenAPI atmMockOpenApi() {
        return new OpenAPI()
            .info(new Info()
                .title("ATM Device Registry API Mock")
                .version("1.0.1")
                .description("Mock-сервер ATM Device Registry API версии 1.0.1"));
    }
}
