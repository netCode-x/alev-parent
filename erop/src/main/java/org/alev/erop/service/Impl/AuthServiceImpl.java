package org.alev.erop.service.Impl;

import lombok.RequiredArgsConstructor;
import org.alev.erop.dto.LoginRequest;
import org.alev.erop.dto.LoginResponse;
import org.alev.erop.dto.RegisterRequest;
import org.alev.erop.entity.AdminUserEntity;
import org.alev.erop.repository.AdminUserRepository;
import org.alev.erop.service.AuthService;
import org.alev.erop.utils.BusinessException;
import org.alev.erop.utils.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public LoginResponse login(LoginRequest req) {
        AdminUserEntity user = adminUserRepository
                .findByUsernameAndEnabledTrue(req.getUsername())
                .orElseThrow(() -> new BusinessException(401, "用户名或密码错误"));
        if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        return issue(user);
    }

    @Override
    @Transactional
    public LoginResponse register(RegisterRequest req) {
        if (adminUserRepository.existsByUsername(req.getUsername())) {
            throw new BusinessException(400, "用户名已存在");
        }
        AdminUserEntity user = new AdminUserEntity();
        user.setUsername(req.getUsername());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setNickname(req.getNickname() == null || req.getNickname().isBlank()
                ? req.getUsername() : req.getNickname());
        user.setEmail(req.getEmail());
        user.setRole("USER");           // 新注册用户默认普通作者
        user.setEnabled(true);
        adminUserRepository.save(user);
        return issue(user);
    }

    private LoginResponse issue(AdminUserEntity user) {
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        return new LoginResponse(
                token,
                "Bearer",
                jwtUtil.getExpirationMs() / 1000,
                new LoginResponse.UserInfo(
                        user.getId(), user.getUsername(), user.getNickname(), user.getRole())
        );
    }
}