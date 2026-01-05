package com.abhinav.eum.api;

import com.abhinav.eum.api.dto.AuthDtos;
import com.abhinav.eum.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final AuthService auth;

  public AuthController(AuthService auth) {
    this.auth = auth;
  }

  @PostMapping("/register")
  public AuthDtos.TokenResponse register(@Valid @RequestBody AuthDtos.RegisterRequest req, HttpServletRequest http) {
    return auth.register(req, ip(http), ua(http));
  }

  @PostMapping("/login")
  public AuthDtos.TokenResponse login(@Valid @RequestBody AuthDtos.LoginRequest req, HttpServletRequest http) {
    return auth.login(req, ip(http), ua(http));
  }

  @PostMapping("/refresh")
  public AuthDtos.TokenResponse refresh(@Valid @RequestBody AuthDtos.RefreshRequest req, HttpServletRequest http) {
    return auth.refresh(req, ip(http), ua(http));
  }

  @PostMapping("/logout")
  public void logout(@Valid @RequestBody AuthDtos.LogoutRequest req, HttpServletRequest http,
                     @RequestHeader(name = "X-Actor-Email", required = false) String actorEmail) {
    auth.logout(req, ip(http), ua(http), actorEmail == null ? "unknown" : actorEmail);
  }

  private String ip(HttpServletRequest r) {
    String xf = r.getHeader("X-Forwarded-For");
    if (xf != null && !xf.isBlank()) return xf.split(",")[0].trim();
    return r.getRemoteAddr();
  }

  private String ua(HttpServletRequest r) {
    return r.getHeader("User-Agent");
  }
}
