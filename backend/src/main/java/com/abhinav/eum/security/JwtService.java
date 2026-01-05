package com.abhinav.eum.security;

import com.abhinav.eum.domain.RoleName;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Set;

@Service
public class JwtService {

  private final SecretKey key;
  private final String issuer;
  private final long accessMinutes;

  public JwtService(
      @Value("${app.jwt.secret}") String secret,
      @Value("${app.jwt.issuer}") String issuer,
      @Value("${app.jwt.accessMinutes}") long accessMinutes
  ) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    this.issuer = issuer;
    this.accessMinutes = accessMinutes;
  }

  public long accessExpiresInSeconds() {
    return accessMinutes * 60L;
  }

  public String createAccessToken(String email, String fullName, Set<RoleName> roles) {
    Instant now = Instant.now();
    Instant exp = now.plusSeconds(accessExpiresInSeconds());
    return Jwts.builder()
        .issuer(issuer)
        .subject(email)
        .claim("name", fullName)
        .claim("roles", roles.stream().map(Enum::name).toList())
        .issuedAt(Date.from(now))
        .expiration(Date.from(exp))
        .signWith(key)
        .compact();
  }

  public JwtClaims parse(String token) {
    var jws = Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
    var claims = jws.getPayload();
    String email = claims.getSubject();
    String name = claims.get("name", String.class);
    var rolesRaw = claims.get("roles", java.util.List.class);
    java.util.Set<RoleName> roles = new java.util.HashSet<>();
    if (rolesRaw != null) {
      for (Object r : rolesRaw) roles.add(RoleName.valueOf(String.valueOf(r)));
    }
    return new JwtClaims(email, name, roles);
  }

  public record JwtClaims(String email, String fullName, Set<RoleName> roles) {}
}
