package com.example.DynamicPricingAPI.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private static final String SECRET = "dGVzdC1vbmx5LXNlY3JldC1rZXktZm9yLXVuaXQtdGVzdHMtMTIzNDU2Nzg5MA==";
    private static final String OTHER_SECRET = "YW5vdGhlci10ZXN0LW9ubHktc2VjcmV0LWtleS1mb3ItdW5pdC10ZXN0cy05OTk=";

    private final JwtUtil jwtUtil = new JwtUtil(SECRET);

    @Test
    void generatedTokenIsValidAndCarriesEmailAndRole() {
        String token = jwtUtil.generateToken("user@test.local", "USER");

        assertTrue(jwtUtil.validateToken(token));
        assertEquals("user@test.local", jwtUtil.extractUsername(token));
        assertEquals("USER", jwtUtil.extractRole(token));
    }

    @Test
    void authenticationUsesRoleAsAuthority() {
        String token = jwtUtil.generateToken("admin@test.local", "ADMIN");

        Authentication auth = jwtUtil.getAuthentication(token);

        assertEquals("admin@test.local", auth.getPrincipal());
        assertEquals("ADMIN", auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).findFirst().orElseThrow());
    }

    @Test
    void tokenSignedWithDifferentKeyIsRejected() {
        String foreignToken = new JwtUtil(OTHER_SECRET).generateToken("user@test.local", "ADMIN");

        assertFalse(jwtUtil.validateToken(foreignToken));
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = jwtUtil.generateToken("user@test.local", "USER");
        String tampered = token.substring(0, token.length() - 2) + (token.endsWith("A") ? "BB" : "AA");

        assertFalse(jwtUtil.validateToken(tampered));
    }

    @Test
    void expiredTokenIsRejected() {
        String expired = Jwts.builder()
                .subject("user@test.local")
                .claim("role", "USER")
                .issuedAt(new Date(System.currentTimeMillis() - 20_000))
                .expiration(new Date(System.currentTimeMillis() - 10_000))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET)), Jwts.SIG.HS256)
                .compact();

        assertFalse(jwtUtil.validateToken(expired));
    }

    @Test
    void garbageIsRejected() {
        assertFalse(jwtUtil.validateToken("not-a-jwt"));
        assertFalse(jwtUtil.validateToken(""));
    }
}
