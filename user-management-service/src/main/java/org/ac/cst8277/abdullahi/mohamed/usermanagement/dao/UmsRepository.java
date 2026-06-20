package org.ac.cst8277.abdullahi.mohamed.usermanagement.dao;

import org.ac.cst8277.abdullahi.mohamed.usermanagement.dtos.Role;
import org.ac.cst8277.abdullahi.mohamed.usermanagement.dtos.TokenValidationResponse;
import org.ac.cst8277.abdullahi.mohamed.usermanagement.dtos.User;

import java.util.List;
import java.util.Map;

public interface UmsRepository {
    List<User> findAllUsers();
    List<Role> findAllRoles();
    String createUser(User user);
    String createLoginToken(String email, String password);
    User findOrCreateGithubUser(String githubLogin, String email, String displayName);
    String createOAuthTokenForUser(String userId, String roleName);
    TokenValidationResponse validateToken(String tokenId);
    Map<String, Object> findTokenDetails(String tokenId);
}
