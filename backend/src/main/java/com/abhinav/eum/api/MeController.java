package com.abhinav.eum.api;

import com.abhinav.eum.api.dto.MeDto;
import com.abhinav.eum.domain.RoleName;
import com.abhinav.eum.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
public class MeController {

  private final UserService users;

  public MeController(UserService users) {
    this.users = users;
  }

  @GetMapping("/api/me")
  public MeDto me(Authentication auth) {
    String email = auth.getName();
    var u = users.requireByEmail(email);
    Set<RoleName> roles = u.getRoles().isEmpty()
        ? Set.of(RoleName.USER)
        : u.getRoles().stream().map(r -> r.getName()).collect(java.util.stream.Collectors.toSet());
    return new MeDto(u.getEmail(), u.getFullName(), roles);
  }
}
