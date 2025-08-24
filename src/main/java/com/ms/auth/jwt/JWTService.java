package com.ms.auth.jwt;

import com.ms.auth.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.function.Function;

@Service
@Slf4j
public class JWTService {

    @Value("${jwt.secret-key}")
    private String secretKey;
    @Value("${register.secret-key}")
    private String registerSecretKey;
    @Value("${market.issuer.key}")
    private String issuerKey;

    public String generateToken(User user, Long expirationTime) {
        return Jwts.builder()
                .subject(user.getPhoneNumber())
                .claim("userId", user.getId())
                .claim("userName", user.getName() + " " + user.getSurname())
                .issuedAt(new Date())
                .expiration((Date.from(Instant.now().plusSeconds(expirationTime))))
                .signWith(getSignKey())
                .issuer(issuerKey)
                .compact();
    }

    public String generateRegisterToken(User user, Long expirationTime) {
        return Jwts.builder()
                .claim("userId", user.getId())
                .claim("type", "REGISTER")
                .subject("user-registration")
                .issuedAt(new Date())
                .expiration((Date.from(Instant.now().plusSeconds(expirationTime))))
                .signWith(getRegisterSignKey())
                .compact();

    }

    public Long extractUserId(String token) {
        return extractClaim(token, claims -> claims.get("userId", Long.class));
    }


    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }


    public boolean isTokenValid(String token) {
        return !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }


    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = Jwts.parser()
                .verifyWith(getSignKey())
                .build().parseSignedClaims(token).getPayload();
        return claimsResolver.apply(claims);
    }

    public Long extractUserIdFromRegisterToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(registerSecretKey.getBytes(StandardCharsets.UTF_8));

        JwtParser parser = Jwts.parser()
                .verifyWith(key)
                .build();

        Claims claims = parser.parseSignedClaims(token).getPayload();

        return claims.get("userId", Long.class);
    }

    public boolean isRegisterTokenExpired(String token) {
        try {
            SecretKey key = getRegisterSignKey();
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            Date expiration = claims.getExpiration();
            return expiration.before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        } catch (Exception e) {
            log.error("JWT doğrulama xətası:", e);
            throw new RuntimeException("Token yoxlanışı zamanı xəta baş verdi");
        }
    }


    private SecretKey getSignKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }

    private SecretKey getRegisterSignKey() {
        return Keys.hmacShaKeyFor(registerSecretKey.getBytes());
    }


}


