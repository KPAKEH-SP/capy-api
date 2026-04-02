package ru.ani.kapi.authservice.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecurityException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.ani.kapi.authservice.dto.JwtAuthenticationDto;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Slf4j
@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.accessExpirationInMinutes}")
    private int accessExpirationInMinutes;

    @Value("${jwt.refreshExpirationInDays}")
    private int refreshExpirationInDays;

    public JwtAuthenticationDto generateAuthenticationToken(String userTag, UUID userId) {
        JwtAuthenticationDto jwtAuthenticationDto = new JwtAuthenticationDto();
        jwtAuthenticationDto.setAccessToken(generateAccessToken(userTag, userId));
        jwtAuthenticationDto.setRefreshToken(generateRefreshToken(userTag));
        return jwtAuthenticationDto;
    }

    public JwtAuthenticationDto refreshAccessToken(String userTag, UUID userId, String refreshToken) {
        JwtAuthenticationDto jwtAuthenticationDto = new JwtAuthenticationDto();
        jwtAuthenticationDto.setAccessToken(generateAccessToken(userTag, userId));
        jwtAuthenticationDto.setRefreshToken(refreshToken);
        return jwtAuthenticationDto;
    }

    public String getUserTag(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return claims.getSubject();
    }

    public boolean validateToken(String token) {
        Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return true;
    }

    private String generateAccessToken(String userTag, UUID userId) {
        Date date = Date
                .from(Instant
                        .now()
                        .plus(accessExpirationInMinutes, ChronoUnit.MINUTES)
                );

        return Jwts.builder()
                .subject(userTag)
                .claim("userId", userId.toString())
                .expiration(date)
                .signWith(getSignInKey())
                .compact();
    }

    private String generateRefreshToken(String userTag) {
        Date date = Date
                .from(Instant
                        .now()
                        .plus(refreshExpirationInDays, ChronoUnit.DAYS)
                );

        return Jwts.builder()
                .subject(userTag)
                .expiration(date)
                .signWith(getSignInKey())
                .compact();
    }

    private SecretKey getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
