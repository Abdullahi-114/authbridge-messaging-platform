package org.ac.cst8277.abdullahi.mohamed.messageservice.dtos;

public class TokenValidationResponse {

    private boolean valid;
    private String role;
    private String userId;

    public TokenValidationResponse() {
    }

    public TokenValidationResponse(boolean valid, String role, String userId) {
        this.valid = valid;
        this.role = role;
        this.userId = userId;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
}
