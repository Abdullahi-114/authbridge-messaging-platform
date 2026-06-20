package org.ac.cst8277.abdullahi.mohamed.usermanagement.controllers;

import org.ac.cst8277.abdullahi.mohamed.usermanagement.dao.UmsRepository;
import org.ac.cst8277.abdullahi.mohamed.usermanagement.dtos.LoginRequest;
import org.ac.cst8277.abdullahi.mohamed.usermanagement.dtos.TokenValidationResponse;
import org.ac.cst8277.abdullahi.mohamed.usermanagement.dtos.User;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UmsRepository umsRepository;

    public AuthController(UmsRepository umsRepository) {
        this.umsRepository = umsRepository;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> authHome() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", "Start the AuthBridge GitHub OAuth2 flow.");
        body.put("loginUrl", "/oauth2/authorization/github");
        body.put("callbackUrl", "http://localhost:8080/login/oauth2/code/github");
        body.put("validateUrlTemplate", "/auth/validate/{token}");
        return ResponseEntity.ok(body);
    }

    @GetMapping("/login/github")
    public ResponseEntity<Void> startGithubLogin() {
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, "/oauth2/authorization/github")
                .build();
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        String token = umsRepository.createLoginToken(request.getEmail(), request.getPassword());
        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid email or password"));
        }

        Map<String, Object> tokenDetails = umsRepository.findTokenDetails(token);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", "Login successful");
        body.put("issuedAt", Instant.now().getEpochSecond());
        body.put("token", token);
        body.put("userId", tokenDetails.get("user_id"));
        body.put("role", tokenDetails.get("role_name"));
        body.put("expiresAt", tokenDetails.get("expires_at"));
        body.put("messageServiceExample", "curl -H \"Authorization: Bearer " + token + "\" http://localhost:9001/messages");
        return ResponseEntity.ok(body);
    }

    @GetMapping("/success")
    public ResponseEntity<String> success(
            @AuthenticationPrincipal OAuth2User principal,
            @RequestParam String token) {
        Map<String, Object> tokenDetails = umsRepository.findTokenDetails(token);
        if (principal == null || tokenDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .contentType(MediaType.TEXT_PLAIN)
                    .body("GitHub login session or generated token was not found.");
        }

        StringBuilder html = new StringBuilder();
        html.append("<html><body style=\"font-family: Arial, sans-serif; margin: 2rem;\">");
        html.append("<h1>GitHub OAuth Login Successful</h1>");
        html.append("<p>You are signed in as <strong>").append(value(principal, "login")).append("</strong>.</p>");
        html.append("<p>Name: ").append(value(principal, "name")).append("<br/>");
        html.append("Email: ").append(value(principal, "email")).append("</p>");
        html.append("<h2>Application Token</h2>");
        html.append("<p>Use this bearer token when calling the protected message-service endpoints.</p>");
        html.append("<pre style=\"padding: 1rem; background: #f4f4f4; border: 1px solid #ddd;\">")
                .append(token)
                .append("</pre>");
        html.append("<p>Expires at epoch seconds: ").append(tokenDetails.get("expires_at")).append("</p>");
        html.append("<p>Validation endpoint: <code>GET /auth/validate/{token}</code></p>");
        html.append("<p>Example: <code>curl -H \"Authorization: Bearer ")
                .append(token)
                .append("\" http://localhost:9001/messages</code></p>");
        html.append("</body></html>");

        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .body(html.toString());
    }

    @GetMapping("/token")
    public ResponseEntity<Map<String, Object>> issueToken(
            @AuthenticationPrincipal OAuth2User principal,
            OAuth2AuthenticationToken authenticationToken) {
        if (principal == null || authenticationToken == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Sign in with GitHub first at /oauth2/authorization/github"));
        }

        User user = umsRepository.findOrCreateGithubUser(
                principal.getAttribute("login"),
                resolveEmail(principal),
                resolveDisplayName(principal)
        );
        String token = umsRepository.createOAuthTokenForUser(user.getId(), user.getRole());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", "OAuth login successful");
        body.put("provider", authenticationToken.getAuthorizedClientRegistrationId());
        body.put("issuedAt", Instant.now().getEpochSecond());
        body.put("token", token);
        body.put("role", user.getRole());
        body.put("userId", user.getId());
        body.put("githubLogin", user.getGithubLogin());
        body.put("messageServiceExample", "curl -H \"Authorization: Bearer " + token + "\" http://localhost:9001/messages");
        return ResponseEntity.ok(body);
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> me(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Sign in with GitHub first."));
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("login", principal.getAttribute("login"));
        body.put("name", principal.getAttribute("name"));
        body.put("email", resolveEmail(principal));
        body.put("profileUrl", principal.getAttribute("html_url"));
        return ResponseEntity.ok(body);
    }

    @GetMapping("/validate/{token}")
    public ResponseEntity<TokenValidationResponse> validate(@PathVariable String token) {
        TokenValidationResponse result = umsRepository.validateToken(token);

        if (!result.isValid()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(result);
        }

        return ResponseEntity.ok(result);
    }

    private String resolveDisplayName(OAuth2User principal) {
        String displayName = principal.getAttribute("name");
        if (displayName == null || displayName.isBlank()) {
            displayName = principal.getAttribute("login");
        }
        return displayName == null ? "GitHub User" : displayName;
    }

    private String resolveEmail(OAuth2User principal) {
        String email = principal.getAttribute("email");
        if (email == null || email.isBlank()) {
            String login = principal.getAttribute("login");
            email = (login == null || login.isBlank())
                    ? "github-user@users.noreply.github.com"
                    : login + "@users.noreply.github.com";
        }
        return email;
    }

    private String value(OAuth2User principal, String attributeName) {
        Object value = principal.getAttribute(attributeName);
        return value == null ? "Unavailable" : value.toString();
    }
}
