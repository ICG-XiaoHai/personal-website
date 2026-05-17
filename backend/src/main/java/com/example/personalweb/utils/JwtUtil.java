package com.example.personalweb.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT工具类
 * 提供Token生成、解析、验证等功能
 * 使用HMAC-SHA算法对Token签名，支持配置密钥和过期时间
 */
@Slf4j
@Component
public class JwtUtil {

    private final SecretKey key;
    private final long expiration;

    public JwtUtil(@Value("${app.jwt.secret:default-secret-key}") String secret,
                   @Value("${app.jwt.expiration:86400}") long expiration) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    /**
     * 生成JWT Token
     * 根据用户名创建包含签发时间和过期时间的Token
     *
     * @param username 用户名
     * @return JWT Token字符串
     */
    public String generateToken(String username) {
        log.info("生成JWT Token: username={}", username);
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expiration * 1000);
        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(key)
                .compact();
    }

    /**
     * 验证Token并获取用户名
     * 解析JWT Token，验证签名和有效期，返回用户名
     *
     * @param token JWT Token字符串
     * @return 用户名
     * @throws io.jsonwebtoken.JwtException Token无效或已过期
     */
    public String validateAndGetUsername(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claims.getSubject();
    }

    /**
     * 获取Token过期时间
     *
     * @return 过期时间（秒）
     */
    public long getExpiration() {
        return expiration;
    }
}
