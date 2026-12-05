package com.gamehub;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class CitoConfig {
    @Bean
    RestClient citoClient(@Value("${cito.base-url:https://api.citoapi.com}") String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).build();
    }
}
