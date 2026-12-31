/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.jsonwebtoken.Claims
 *  io.jsonwebtoken.Jwts
 *  io.jsonwebtoken.security.Keys
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.SecretKey;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);
    @Value(value="${jwt.secret:xianyu-assistant-jwt-secret-key-2026-04-22-very-long-secret}")
    private String secret;
    @Value(value="${jwt.expiration:2592000000}")
    private long expiration;

    public String generateToken(Long userId, String username) {
        HashMap<String, Object> claims = new HashMap<String, Object>();
        claims.put("userId", userId);
        claims.put("username", username);
        return this.createToken(claims, username);
    }

    private String createToken(Map<String, Object> claims, String subject) {
        Date now = new Date();
        Date expireDate = new Date(now.getTime() + this.expiration);
        return Jwts.builder().claims(claims).subject(subject).issuedAt(now).expiration(expireDate).signWith((Key)this.getSecretKey()).compact();
    }

    public Claims parseToken(String token) {
        try {
            return (Claims)Jwts.parser().verifyWith(this.getSecretKey()).build().parseSignedClaims((CharSequence)token).getPayload();
        }
        catch (Exception e) {
            log.warn("\u89e3\u6790Token\u5931\u8d25: {}", (Object)e.getMessage());
            return null;
        }
    }

    public Long getUserIdFromToken(String token) {
        Claims claims = this.parseToken(token);
        if (claims == null) {
            return null;
        }
        Object userId = claims.get((Object)"userId");
        if (userId instanceof Integer) {
            return ((Integer)userId).longValue();
        }
        if (userId instanceof Long) {
            return (Long)userId;
        }
        return null;
    }

    public String getUsernameFromToken(String token) {
        Claims claims = this.parseToken(token);
        if (claims == null) {
            return null;
        }
        return claims.getSubject();
    }

    public boolean validateToken(String token) {
        Claims claims = this.parseToken(token);
        if (claims == null) {
            return false;
        }
        Date expiration = claims.getExpiration();
        return expiration != null && !expiration.before(new Date());
    }

    public long getExpiration() {
        return this.expiration;
    }

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor((byte[])this.secret.getBytes(StandardCharsets.UTF_8));
    }
}

