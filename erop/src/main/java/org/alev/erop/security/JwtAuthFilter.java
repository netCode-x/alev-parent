package org.alev.erop.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.alev.erop.entity.AdminUserEntity;
import org.alev.erop.repository.AdminUserRepository;
import org.alev.erop.utils.JwtUtil;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final AdminUserRepository adminUserRepository;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest req,
                                    @NonNull HttpServletResponse resp,
                                    @NonNull FilterChain chain)
            throws ServletException, IOException {

        String header = req.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            try {
                Claims claims = jwtUtil.parse(token);
                Long uid = jwtUtil.getUserId(claims);
                if (uid != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    AdminUserEntity user = adminUserRepository.findById(uid).orElse(null);
                    if (user != null && Boolean.TRUE.equals(user.getEnabled())) {
                        var principal = new LoginUser(user.getId(), user.getUsername(), user.getRole());
                        var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole()));
                        var auth = new UsernamePasswordAuthenticationToken(principal, null, authorities);
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    }
                }
            } catch (JwtException | IllegalArgumentException e) {
                // token 无效：不设置认证，由 EntryPoint 返回 401（针对受保护接口）
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(req, resp);
    }
}