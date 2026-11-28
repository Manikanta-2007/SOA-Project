package com.elibrary.borrow.client;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class BookClient {

    @Bean
    @LoadBalanced
    public RestClient bookRestClient() {
        return RestClient.builder()
                .baseUrl("http://BOOK-SERVICE")
                .build();
    }
}