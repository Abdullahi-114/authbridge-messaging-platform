package org.ac.cst8277.abdullahi.mohamed.messageservice.controllers;

import org.ac.cst8277.abdullahi.mohamed.messageservice.dtos.Message;
import org.ac.cst8277.abdullahi.mohamed.messageservice.dtos.TokenValidationResponse;
import org.ac.cst8277.abdullahi.mohamed.messageservice.dao.MessageRepository;
import org.ac.cst8277.abdullahi.mohamed.messageservice.services.UmsConnector;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/messages")
public class MessageController {

    private static final String BEARER_PREFIX = "Bearer ";

    private final MessageRepository messageRepository;
    private final UmsConnector umsConnector;

    public MessageController(MessageRepository messageRepository, UmsConnector umsConnector) {
        this.messageRepository = messageRepository;
        this.umsConnector = umsConnector;
    }

    @GetMapping
    public Mono<ResponseEntity<List<Message>>> getAllMessages(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader) {
        return authorize(authorizationHeader)
                .map(validation -> isValid(validation)
                        ? ResponseEntity.ok(messageRepository.findAllMessages())
                        : unauthorized());
    }

    @GetMapping("/producer/{producerId}")
    public Mono<ResponseEntity<List<Message>>> getMessagesByProducer(
            @PathVariable String producerId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader) {
        return authorize(authorizationHeader)
                .map(validation -> isValid(validation) && hasAnyRole(validation, "PRODUCER", "ADMIN")
                        ? ResponseEntity.ok(messageRepository.findMessagesByProducer(producerId))
                        : unauthorized());
    }

    @GetMapping("/subscriber/{subscriberId}")
    public Mono<ResponseEntity<List<Message>>> getMessagesBySubscriber(
            @PathVariable String subscriberId,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader) {
        return authorize(authorizationHeader)
                .map(validation -> isValid(validation) && hasAnyRole(validation, "SUBSCRIBER", "ADMIN")
                        ? ResponseEntity.ok(messageRepository.findMessagesBySubscriber(subscriberId))
                        : unauthorized());
    }

    private Mono<TokenValidationResponse> authorize(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) {
            return Mono.just(new TokenValidationResponse(false, null, null));
        }

        String token = authorizationHeader.substring(BEARER_PREFIX.length()).trim();
        if (token.isEmpty()) {
            return Mono.just(new TokenValidationResponse(false, null, null));
        }

        return umsConnector.validateToken(token)
                .map(response -> response == null ? new TokenValidationResponse(false, null, null) : response)
                .onErrorReturn(new TokenValidationResponse(false, null, null));
    }

    private boolean isValid(TokenValidationResponse response) {
        return response != null && response.isValid();
    }

    private boolean hasAnyRole(TokenValidationResponse response, String... expectedRoles) {
        if (!isValid(response) || response.getRole() == null) {
            return false;
        }
        String actualRole = response.getRole().toUpperCase(Locale.ROOT);
        return Arrays.stream(expectedRoles)
                .map(role -> role.toUpperCase(Locale.ROOT))
                .anyMatch(actualRole::equals);
    }

    private ResponseEntity<List<Message>> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
