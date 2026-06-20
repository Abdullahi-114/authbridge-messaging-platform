package org.ac.cst8277.abdullahi.mohamed.messageservice.services;

import org.ac.cst8277.abdullahi.mohamed.messageservice.dtos.TokenValidationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class UmsConnector {

    private final WebClient webClient;

    public UmsConnector(
            WebClient.Builder webClientBuilder,
            @Value("${app.ums.base-url:http://localhost:8080}") String umsBaseUrl) {
        this.webClient = webClientBuilder
                .baseUrl(umsBaseUrl)
                .build();
    }

    public Mono<TokenValidationResponse> validateToken(String token) {
        return webClient.get()
                .uri("/auth/validate/{token}", token)
                .retrieve()
                .bodyToMono(TokenValidationResponse.class);
    }
}
