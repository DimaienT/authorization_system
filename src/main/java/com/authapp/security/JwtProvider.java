package com.authapp.security;

import com.authapp.entity.User;
import com.authapp.exception.AuthenticationException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtProvider {
    private static final String ISSUER = "auth-system";
    private static final String ACCESS = "access";
    private static final String REFRESH = "refresh";
    @Value("${app.jwt.secret}") private String jwtSecret;
    @Value("${app.jwt.access-token-expiration-ms}") private long accessExpirationMs;
    @Value("${app.jwt.refresh-token-expiration-ms}") private long refreshExpirationMs;

    public String generateAccessToken(User user) {
        return Jwts.builder().subject(user.getId().toString()).issuer(ISSUER)
                .claim("role", user.getRole().name()).claim("type", ACCESS)
                .issuedAt(new Date()).expiration(Date.from(Instant.now().plusMillis(accessExpirationMs)))
                .signWith(key(), Jwts.SIG.HS256).compact();
    }
    public String generateRefreshToken(User user) {
        return Jwts.builder().subject(user.getId().toString()).issuer(ISSUER)
                .claim("type", REFRESH).issuedAt(new Date())
                .expiration(Date.from(Instant.now().plusMillis(refreshExpirationMs)))
                .signWith(key(), Jwts.SIG.HS256).compact();
    }
    public Long getUserIdFromAccessToken(String token) { return userId(token, ACCESS); }
    public Long getUserIdFromRefreshToken(String token) { return userId(token, REFRESH); }
    private Long userId(String token, String expectedType) {
        try {
            Claims claims = Jwts.parser().verifyWith(key()).build().parseSignedClaims(token).getPayload();
            if (!ISSUER.equals(claims.getIssuer()) || !expectedType.equals(claims.get("type", String.class))) {
                throw new AuthenticationException("Недействительный токен");
            }
            return Long.valueOf(claims.getSubject());
        } catch (AuthenticationException e) { throw e; }
        catch (Exception e) { throw new AuthenticationException("Недействительный или просроченный токен"); }
    }
    private SecretKey key() { return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8)); }
}
