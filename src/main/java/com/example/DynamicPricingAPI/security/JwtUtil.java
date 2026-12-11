package com.example.DynamicPricingAPI.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

/**
 * Issues and validates signed JWTs (HS256).
 * The signing key comes from the JWT_SECRET environment variable (base64, at least 256 bits),
 * so no secret is stored in source control.
 */
@Component
public class JwtUtil {

    private static final long EXPIRATION_MS = 1000L * 60 * 60 * 10; // 10 hours

    private final SecretKey signingKey;

    public JwtUtil(@Value("${jwt.secret}") String base64Secret) {
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
    }

    public String generateToken(String email, String role) {
        Date now = new Date();
        return Jwts.builder()
                .subject(email)
                .claim("role", role)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + EXPIRATION_MS))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    /**
     * Returns true only if the token has a valid signature, has not expired and carries a role.
     * Parsing throws on a bad signature, a malformed token or an expired token.
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = getClaims(token);
            return claims.getSubject() != null && claims.get("role", String.class) != null;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /** Builds a Spring Security authentication whose single authority is the user's role (ADMIN or USER). */
    public Authentication getAuthentication(String token) {
        Claims claims = getClaims(token);
        var authorities = List.of(new SimpleGrantedAuthority(claims.get("role", String.class)));
        return new UsernamePasswordAuthenticationToken(claims.getSubject(), null, authorities);
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
