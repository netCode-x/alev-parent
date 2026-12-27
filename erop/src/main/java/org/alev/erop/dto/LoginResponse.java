package org.alev.erop.dto;

public record LoginResponse(
        String token,
        String tokenType,
        long expiresIn,
        UserInfo user
) {
    public record UserInfo(Long id, String username, String nickname, String avatarUrl) {}
}