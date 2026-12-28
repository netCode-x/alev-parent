package org.alev.erop.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;   // 关键：补这个 import
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Slf4j
@Component
public class JwtUtil {

    private static final String CLAIM_UID = "uid";
    private final SecretKey key;
    private final long expirationMs;

    public JwtUtil(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-minutes:1440}") long expirationMinutes
    ) {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException("app.jwt.secret 长度至少 32 字节");
        }else if (keyBytes.length > 64) {
            throw new IllegalStateException("app.jwt.secret 长度不能超过 64 字节（HS256）");
        }if (expirationMinutes <= 0) {
            throw new IllegalStateException("app.jwt.expiration-minutes 必须大于 0");
        }
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMs = expirationMinutes * 60_000L;
    }

    public String generateToken(Long userId, String username) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);
        return Jwts.builder()
                .setSubject(username)
                .claim(CLAIM_UID, userId)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean validateToken(String token) {
        try {
            parse(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("Token 已过期: {}", e.getMessage());
        } catch (SignatureException e) {
            log.warn("Token 签名验证失败: {}", e.getMessage());
        } catch (MalformedJwtException | UnsupportedJwtException | IllegalArgumentException e) {
            log.warn("Token 无效: {}", e.getMessage());
        } catch (JwtException e) {
            log.warn("Token 校验失败: {}", e.getMessage());
        }
        return false;
    }

    public Long getUserId(Claims claims) {
        // 防止 JSON 反序列化成 Integer 导致 Long.class 转换失败
        Number n = claims.get(CLAIM_UID, Number.class);
        return n == null ? null : n.longValue();
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    public long getExpirationRemaining(String token) {
        Date expiration = parse(token).getExpiration();
        return expiration.getTime() - System.currentTimeMillis();
    }
}