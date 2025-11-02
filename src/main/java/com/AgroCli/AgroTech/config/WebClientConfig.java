package com.AgroCli.AgroTech.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient pythonServiceClient() {
        return WebClient.builder()
                .baseUrl("http://localhost:8000") // The address of your Python service
                .build();
    }
}
