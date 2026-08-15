package br.com.henrique.campusbooking.security;

import br.com.henrique.campusbooking.config.JwtProperties;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UserDetails;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.Date;

@Service
public class JwtService {
    private final JwtProperties properties;
    private final SecretKey key;
    public JwtService(JwtProperties properties) { this.properties = properties; this.key = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8)); }
    public String generate(UserPrincipal principal) {
        Instant now = Instant.now();
        return Jwts.builder().subject(principal.username()).claim("uid", principal.id()).claim("role", principal.role().name()).issuedAt(Date.from(now)).expiration(Date.from(now.plus(Duration.ofMinutes(properties.expirationMinutes())))).signWith(key).compact();
    }
    public String subject(String token) { return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject(); }
    public boolean valid(String token, UserDetails user) { try { Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload(); return claims.getSubject().equals(user.getUsername()) && claims.getExpiration().after(new Date()); } catch (JwtException | IllegalArgumentException ex) { return false; } }
    public long expiresInSeconds() { return properties.expirationMinutes() * 60; }
}
