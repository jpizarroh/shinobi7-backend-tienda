
package com.shinobi7.backendtienda.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Value("${app.pos.base-url}")
    private String posBaseUrl;

    @Bean
    public RestClient posRestClient() {
        return RestClient.builder()
                .baseUrl(posBaseUrl)
                .build();
    }
}
