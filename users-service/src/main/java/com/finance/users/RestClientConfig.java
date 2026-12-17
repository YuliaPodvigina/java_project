package com.finance.users;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient operationsRestClient(@Value("${operations.service.url}") String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).build();
    }

    @Bean
    public RestClient analyticsRestClient(@Value("${analytics.service.url}") String baseUrl) {
        return RestClient.builder().baseUrl(baseUrl).build();
    }
}
