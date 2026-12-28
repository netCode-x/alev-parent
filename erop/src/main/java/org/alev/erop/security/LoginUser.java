package org.alev.erop.security;

public record LoginUser(Long userId, String username, String role) {
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}