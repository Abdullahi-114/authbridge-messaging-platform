package org.ac.cst8277.abdullahi.mohamed.usermanagement.dtos;

public class AuthToken {
    private String tokenId;
    private String userId;
    private String roleName;
    private long issuedAt;
    private long expiresAt;

    public AuthToken() {
    }

    public AuthToken(String tokenId, String userId, String roleName, long issuedAt, long expiresAt) {
        this.tokenId = tokenId;
        this.userId = userId;
        this.roleName = roleName;
        this.issuedAt = issuedAt;
        this.expiresAt = expiresAt;
    }

    public String getTokenId() {
        return tokenId;
    }

    public void setTokenId(String tokenId) {
        this.tokenId = tokenId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public long getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(long issuedAt) {
        this.issuedAt = issuedAt;
    }

    public long getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(long expiresAt) {
        this.expiresAt = expiresAt;
    }
}