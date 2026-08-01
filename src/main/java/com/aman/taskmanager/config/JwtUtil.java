package com.aman.taskmanager.config;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    // Secret key token sign/verify karne ke liye (production me isko environment variable me rakhte hain)
    private final SecretKey secretKey = Keys.hmacShaKeyFor(
            "ThisIsAVerySecretKeyForJWTTokenGenerationPleaseChangeIt".getBytes()
    );

    private final long EXPIRATION_TIME = 1000 * 60 * 60 * 24; // 24 hours

    // Token generate karo (user ki email aur id token ke andar store karenge)
    public String generateToken(Long userId, String email) {
        return Jwts.builder()
                .setSubject(email)
                .claim("userId", userId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(secretKey)
                .compact();
    }

    // Token se email nikalo
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }

    // Token se userId nikalo
    public Long extractUserId(String token) {
        Object userId = extractAllClaims(token).get("userId");
        return Long.valueOf(userId.toString());
    }

    // check valid tokens
    public boolean isTokenValid(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

}