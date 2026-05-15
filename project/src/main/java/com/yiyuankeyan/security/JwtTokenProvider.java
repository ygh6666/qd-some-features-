package com.yiyuankeyan.security;

import com.yiyuankeyan.domain.entity.SysUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类：负责密钥初始化、令牌签发与载荷解析。
 */
@Component
public class JwtTokenProvider {

    @Value("${security.jwt.secret}")
    private String secret;

    @Value("${security.jwt.expire-seconds}")
    private long expireSeconds;

    private SecretKey secretKey;

    @PostConstruct
    public void init() {
        byte[] keyBytes;
        // 兼容 Base64 密钥和明文密钥两种配置方式，便于本地与线上统一。
        if (secret.matches("^[A-Za-z0-9+/=]+$") && secret.length() % 4 == 0) {
            try {
                keyBytes = Decoders.BASE64.decode(secret);
            } catch (Exception ignore) {
                keyBytes = secret.getBytes(StandardCharsets.UTF_8);
            }
        } else {
            keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        }
        // HS256 需要足够长度的密钥，启动阶段直接拦截弱密钥配置。
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT secret is too short, at least 32 bytes required");
        }
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(SysUser user, String tokenId) {
        Instant now = Instant.now();
        Map<String, Object> claims = new HashMap<>();
        // 仅写入鉴权必需字段，控制 Token 体积并降低冗余信息暴露。
        claims.put("uid", user.getId());
        claims.put("username", user.getUsername());
        claims.put("role", user.getRole());
        claims.put("tokenId", tokenId);

        return Jwts.builder()
                .claims(claims)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(expireSeconds)))
                .signWith(secretKey)
                .compact();
    }

    public Claims parseClaims(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String getTokenId(String token) {
        Claims claims = parseClaims(token);
        return claims.get("tokenId", String.class);
    }

    public Long getUserId(String token) {
        Claims claims = parseClaims(token);
        Object uid = claims.get("uid");
        if (uid instanceof Integer i) {
            return i.longValue();
        }
        if (uid instanceof Long l) {
            return l;
        }
        if (uid instanceof String s && StringUtils.hasText(s)) {
            return Long.parseLong(s);
        }
        return null;
    }
}
