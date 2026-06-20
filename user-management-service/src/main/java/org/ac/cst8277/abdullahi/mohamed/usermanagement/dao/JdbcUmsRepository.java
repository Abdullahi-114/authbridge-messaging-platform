package org.ac.cst8277.abdullahi.mohamed.usermanagement.dao;

import org.ac.cst8277.abdullahi.mohamed.usermanagement.dtos.Role;
import org.ac.cst8277.abdullahi.mohamed.usermanagement.dtos.TokenValidationResponse;
import org.ac.cst8277.abdullahi.mohamed.usermanagement.dtos.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class JdbcUmsRepository implements UmsRepository {

    private final JdbcTemplate jdbcTemplate;
    private final long tokenTtlSeconds;

    public JdbcUmsRepository(
            JdbcTemplate jdbcTemplate,
            @Value("${app.auth.token-ttl-seconds:900}") long tokenTtlSeconds) {
        this.jdbcTemplate = jdbcTemplate;
        this.tokenTtlSeconds = tokenTtlSeconds;
    }

    @Override
    public List<User> findAllUsers() {
        String sql = """
                SELECT u.id, u.name, u.email, u.password, r.name AS role_name
                FROM users u
                LEFT JOIN user_roles ur ON u.id = ur.user_id
                LEFT JOIN roles r ON ur.role_id = r.id
                ORDER BY u.name
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new User(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("role_name")
                )
        );
    }

    @Override
    public List<Role> findAllRoles() {
        String sql = "SELECT id, name FROM roles ORDER BY id";
        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Role(rs.getInt("id"), rs.getString("name"))
        );
    }

    @Override
    public String createUser(User user) {
        String userId = UUID.randomUUID().toString();
        long createdAt = Instant.now().getEpochSecond();

        String insertUser = "INSERT INTO users (id, name, email, password, github_login, created_at) VALUES (?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(insertUser, userId, user.getName(), user.getEmail(), user.getPassword(), null, createdAt);

        String roleIdSql = "SELECT id FROM roles WHERE name = ?";
        Integer roleId = jdbcTemplate.queryForObject(roleIdSql, Integer.class, user.getRole());

        String insertUserRole = "INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)";
        jdbcTemplate.update(insertUserRole, userId, roleId);

        return userId;
    }

    @Override
    public String createLoginToken(String email, String password) {
        String sql = """
                SELECT u.id, r.name AS role_name
                FROM users u
                JOIN user_roles ur ON u.id = ur.user_id
                JOIN roles r ON ur.role_id = r.id
                WHERE u.email = ? AND u.password = ?
                LIMIT 1
                """;

        List<TokenValidationResponse> matches = jdbcTemplate.query(sql, (rs, rowNum) ->
                new TokenValidationResponse(true, rs.getString("role_name"), rs.getString("id")), email, password);

        if (matches.isEmpty()) {
            return null;
        }

        TokenValidationResponse user = matches.get(0);
        String token = UUID.randomUUID().toString();
        long issuedAt = Instant.now().getEpochSecond();
        long expiresAt = issuedAt + tokenTtlSeconds;

        String insertToken = """
                INSERT INTO auth_tokens (token_id, user_id, role_name, issued_at, expires_at)
                VALUES (?, ?, ?, ?, ?)
                """;
        jdbcTemplate.update(insertToken, token, user.getUserId(), user.getRole(), issuedAt, expiresAt);

        return token;
    }

    @Override
    public User findOrCreateGithubUser(String githubLogin, String email, String displayName) {
        String existingSql = """
                SELECT u.id, u.name, u.email, u.password, u.github_login, r.name AS role_name
                FROM users u
                LEFT JOIN user_roles ur ON u.id = ur.user_id
                LEFT JOIN roles r ON ur.role_id = r.id
                WHERE u.github_login = ? OR u.email = ?
                LIMIT 1
                """;

        List<User> matches = jdbcTemplate.query(existingSql, (rs, rowNum) ->
                new User(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("role_name"),
                        rs.getString("github_login")
                ), githubLogin, email);

        if (!matches.isEmpty()) {
            User existingUser = matches.get(0);
            jdbcTemplate.update(
                    "UPDATE users SET name = ?, email = ?, github_login = ? WHERE id = ?",
                    displayName,
                    email,
                    githubLogin,
                    existingUser.getId()
            );
            existingUser.setName(displayName);
            existingUser.setEmail(email);
            existingUser.setGithubLogin(githubLogin);
            if (existingUser.getRole() == null) {
                ensureUserRole(existingUser.getId(), "SUBSCRIBER");
                existingUser.setRole("SUBSCRIBER");
            }
            return existingUser;
        }

        String userId = UUID.randomUUID().toString();
        long createdAt = Instant.now().getEpochSecond();
        jdbcTemplate.update(
                "INSERT INTO users (id, name, email, password, github_login, created_at) VALUES (?, ?, ?, ?, ?, ?)",
                userId,
                displayName,
                email,
                "OAUTH2_GITHUB",
                githubLogin,
                createdAt
        );
        ensureUserRole(userId, "SUBSCRIBER");
        return new User(userId, displayName, email, "OAUTH2_GITHUB", "SUBSCRIBER", githubLogin);
    }

    @Override
    public String createOAuthTokenForUser(String userId, String roleName) {
        String token = UUID.randomUUID().toString();
        long issuedAt = Instant.now().getEpochSecond();
        long expiresAt = issuedAt + tokenTtlSeconds;

        jdbcTemplate.update(
                """
                INSERT INTO auth_tokens (token_id, user_id, role_name, issued_at, expires_at)
                VALUES (?, ?, ?, ?, ?)
                """,
                token,
                userId,
                roleName,
                issuedAt,
                expiresAt
        );

        return token;
    }

    @Override
    public TokenValidationResponse validateToken(String tokenId) {
        String sql = """
                SELECT token_id, user_id, role_name, issued_at, expires_at
                FROM auth_tokens
                WHERE token_id = ?
                """;

        List<TokenValidationResponse> matches = jdbcTemplate.query(sql, (rs, rowNum) -> {
            long expiresAt = rs.getLong("expires_at");
            boolean valid = expiresAt > Instant.now().getEpochSecond();
            return new TokenValidationResponse(valid, rs.getString("role_name"), rs.getString("user_id"));
        }, tokenId);

        if (matches.isEmpty()) {
            return new TokenValidationResponse(false, null, null);
        }

        return matches.get(0);
    }

    @Override
    public Map<String, Object> findTokenDetails(String tokenId) {
        String sql = """
                SELECT token_id, user_id, role_name, issued_at, expires_at
                FROM auth_tokens
                WHERE token_id = ?
                """;

        List<Map<String, Object>> matches = jdbcTemplate.queryForList(sql, tokenId);
        return matches.isEmpty() ? null : matches.get(0);
    }

    private void ensureUserRole(String userId, String roleName) {
        Integer roleId = jdbcTemplate.queryForObject(
                "SELECT id FROM roles WHERE name = ?",
                Integer.class,
                roleName
        );
        Integer existing = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM user_roles WHERE user_id = ? AND role_id = ?",
                Integer.class,
                userId,
                roleId
        );
        if (existing == null || existing == 0) {
            jdbcTemplate.update("INSERT INTO user_roles (user_id, role_id) VALUES (?, ?)", userId, roleId);
        }
    }
}
