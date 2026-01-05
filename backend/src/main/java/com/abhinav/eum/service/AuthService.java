package com.abhinav.eum.service;

import com.abhinav.eum.api.dto.AuthDtos;
import com.abhinav.eum.domain.AuditAction;
import com.abhinav.eum.domain.RefreshToken;
import com.abhinav.eum.domain.RoleName;
import com.abhinav.eum.domain.UserAccount;
import com.abhinav.eum.exception.ApiException;
import com.abhinav.eum.repo.RefreshTokenRepository;
import com.abhinav.eum.repo.UserRepository;
import com.abhinav.eum.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.Set;
import java.util.UUID;

@Service
public class AuthService {

  private final UserRepository users;
  private final RefreshTokenRepository refreshTokens;
  private final PasswordEncoder encoder;
  private final JwtService jwt;
  private final AuditService audit;
  private final long refreshDays;

  public AuthService(
      UserRepository users,
      RefreshTokenRepository refreshTokens,
      PasswordEncoder encoder,
      JwtService jwt,
      AuditService audit,
      @Value("${app.jwt.refreshDays}") long refreshDays
  ) {
    this.users = users;
    this.refreshTokens = refreshTokens;
    this.encoder = encoder;
    this.jwt = jwt;
    this.audit = audit;
    this.refreshDays = refreshDays;
  }

  public AuthDtos.TokenResponse register(AuthDtos.RegisterRequest req, String ip, String ua) {
    if (users.existsByEmailIgnoreCase(req.email())) {
      throw new ApiException(HttpStatus.CONFLICT, "Email already exists");
    }
    // New users get USER role by default (seeded roles are required)
    UserAccount u = UserAccount.builder()
        .email(req.email().toLowerCase())
        .fullName(req.fullName())
        .passwordHash(encoder.encode(req.password()))
        .enabled(true)
        .roles(Set.of()) // roles added by bootstrap or admin; keep empty here
        .build();
    u = users.save(u);
    audit.log(AuditAction.REGISTER, u.getEmail(), u.getEmail(), "User registered", ip, ua);

    // If no roles, treat as USER in token for usability
    Set<RoleName> tokenRoles = u.getRoles().isEmpty() ? Set.of(RoleName.USER) : u.getRoles().stream().map(r -> r.getName()).collect(java.util.stream.Collectors.toSet());
    return issueTokens(u, tokenRoles, ip, ua);
  }

  public AuthDtos.TokenResponse login(AuthDtos.LoginRequest req, String ip, String ua) {
    var u = users.findByEmailIgnoreCase(req.email())
        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

    if (!u.isEnabled()) {
      audit.log(AuditAction.LOGIN_FAILURE, u.getEmail(), u.getEmail(), "Login blocked: disabled", ip, ua);
      throw new ApiException(HttpStatus.FORBIDDEN, "Account disabled");
    }

    if (!encoder.matches(req.password(), u.getPasswordHash())) {
      audit.log(AuditAction.LOGIN_FAILURE, u.getEmail(), u.getEmail(), "Invalid credentials", ip, ua);
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
    }

    Set<RoleName> roles = u.getRoles().isEmpty() ? Set.of(RoleName.USER) : u.getRoles().stream().map(r -> r.getName()).collect(java.util.stream.Collectors.toSet());
    audit.log(AuditAction.LOGIN_SUCCESS, u.getEmail(), u.getEmail(), "Login success", ip, ua);
    return issueTokens(u, roles, ip, ua);
  }

  public AuthDtos.TokenResponse refresh(AuthDtos.RefreshRequest req, String ip, String ua) {
    String hash = sha256(req.refreshToken());
    RefreshToken rt = refreshTokens.findByTokenHash(hash)
        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));

    if (rt.isRevoked() || rt.getExpiresAt().isBefore(Instant.now())) {
      throw new ApiException(HttpStatus.UNAUTHORIZED, "Refresh token expired/revoked");
    }

    // Rotate refresh token: revoke old, issue new
    rt.setRevoked(true);
    refreshTokens.save(rt);

    UserAccount u = rt.getUser();
    if (!u.isEnabled()) throw new ApiException(HttpStatus.FORBIDDEN, "Account disabled");

    Set<RoleName> roles = u.getRoles().isEmpty() ? Set.of(RoleName.USER) : u.getRoles().stream().map(r -> r.getName()).collect(java.util.stream.Collectors.toSet());
    audit.log(AuditAction.TOKEN_REFRESH, u.getEmail(), u.getEmail(), "Token refreshed", ip, ua);
    return issueTokens(u, roles, ip, ua);
  }

  public void logout(AuthDtos.LogoutRequest req, String ip, String ua, String actorEmail) {
    String hash = sha256(req.refreshToken());
    refreshTokens.findByTokenHash(hash).ifPresent(rt -> {
      rt.setRevoked(true);
      refreshTokens.save(rt);
    });
    audit.log(AuditAction.LOGOUT, actorEmail, actorEmail, "Logged out", ip, ua);
  }

  private AuthDtos.TokenResponse issueTokens(UserAccount u, Set<RoleName> roles, String ip, String ua) {
    String access = jwt.createAccessToken(u.getEmail(), u.getFullName(), roles);

    String refreshRaw = UUID.randomUUID().toString() + "." + UUID.randomUUID();
    String refreshHash = sha256(refreshRaw);

    RefreshToken rt = RefreshToken.builder()
        .user(u)
        .tokenHash(refreshHash)
        .issuedAt(Instant.now())
        .expiresAt(Instant.now().plusSeconds(refreshDays * 24L * 3600L))
        .revoked(false)
        .ip(ip)
        .userAgent(ua)
        .build();
    refreshTokens.save(rt);

    return new AuthDtos.TokenResponse(access, refreshRaw, "Bearer", jwt.accessExpiresInSeconds());
  }

  private static String sha256(String input) {
    try {
      MessageDigest md = MessageDigest.getInstance("SHA-256");
      byte[] digest = md.digest(input.getBytes(java.nio.charset.StandardCharsets.UTF_8));
      return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }
}
