package org.ac.cst8277.abdullahi.mohamed.usermanagement.config;

import org.ac.cst8277.abdullahi.mohamed.usermanagement.dao.UmsRepository;
import org.ac.cst8277.abdullahi.mohamed.usermanagement.dtos.User;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationSuccessHandler githubSuccessHandler) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/auth", "/auth/login", "/auth/login/github", "/auth/validate/**").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2Login(oauth -> oauth.successHandler(githubSuccessHandler))
                .logout(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public AuthenticationSuccessHandler githubSuccessHandler(UmsRepository umsRepository) {
        return (request, response, authentication) -> {
            Object principal = authentication.getPrincipal();
            if (!(principal instanceof org.springframework.security.oauth2.core.user.OAuth2User oauthUser)) {
                response.sendError(HttpStatus.UNAUTHORIZED.value(), "GitHub authentication failed.");
                return;
            }

            String login = value(oauthUser, "login", "github-user");
            String email = value(oauthUser, "email", login + "@users.noreply.github.com");
            String name = value(oauthUser, "name", login);

            User user = umsRepository.findOrCreateGithubUser(login, email, name);
            String token = umsRepository.createOAuthTokenForUser(user.getId(), user.getRole());

            response.setStatus(HttpStatus.FOUND.value());
            response.setHeader(HttpHeaders.LOCATION, "/auth/success?token=" + token);
        };
    }

    private String value(org.springframework.security.oauth2.core.user.OAuth2User user, String key, String fallback) {
        Object value = user.getAttributes().get(key);
        if (value == null) {
            return fallback;
        }
        String stringValue = value.toString();
        return stringValue.isBlank() ? fallback : stringValue;
    }
}
