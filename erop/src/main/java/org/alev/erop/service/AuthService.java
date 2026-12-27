package org.alev.erop.service;

import lombok.RequiredArgsConstructor;
import org.alev.erop.dto.LoginRequest;
import org.alev.erop.dto.LoginResponse;
import org.alev.erop.entity.AdminUserEntity;
import org.alev.erop.repository.AdminUserRepository;
import org.alev.erop.utils.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtService;

    public LoginResponse login(LoginRequest req) {
        AdminUserEntity user = adminUserRepository.findByUsername(req.username())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "用户名或密码错误"
                ));

        if (!Boolean.TRUE.equals(user.getEnabled())
                || !passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }

        String token = jwtService.generateToken(user.getId(), user.getUsername());
        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getExpirationMs() / 1000,
                new LoginResponse.UserInfo(
                        user.getId(),
                        user.getUsername(),
                        user.getNickname(),
                        user.getAvatarUrl()
                )
        );
    }
}