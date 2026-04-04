package ru.ani.kapi.authservice.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.accessExpirationInMinutes}")
    private int accessExpirationInMinutes;

    @Value("${jwt.refreshExpirationInDays}")
    private int refreshExpirationInDays;

    public UUID getUserId(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return UUID.fromString(claims.getSubject());
    }

    public boolean validateToken(String token) {
        Jwts.parser()
                .verifyWith(getSignInKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return true;
    }

    public String generateAccessToken(UUID userId) {
        Date date = Date
                .from(Instant
                        .now()
                        .plus(accessExpirationInMinutes, ChronoUnit.MINUTES)
                );

        return Jwts.builder()
                .subject(userId.toString())
                .expiration(date)
                .signWith(getSignInKey())
                .compact();
    }

    public String generateRefreshToken(UUID userId) {
        Date date = Date
                .from(Instant
                        .now()
                        .plus(refreshExpirationInDays, ChronoUnit.DAYS)
                );

        return Jwts.builder()
                .subject(userId.toString())
                .expiration(date)
                .signWith(getSignInKey())
                .compact();
    }

    private SecretKey getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
