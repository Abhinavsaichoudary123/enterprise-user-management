package com.abhinav.eum.api;

import com.abhinav.eum.api.dto.AdminDtos;
import com.abhinav.eum.api.dto.AuditDto;
import com.abhinav.eum.domain.AuditAction;
import com.abhinav.eum.domain.RoleName;
import com.abhinav.eum.service.AuditService;
import com.abhinav.eum.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

  private final UserService users;
  private final AuditService audit;

  public AdminController(UserService users, AuditService audit) {
    this.users = users;
    this.audit = audit;
  }

  @GetMapping("/users")
  public Page<AdminDtos.UserResponse> listUsers(@RequestParam(name = "q", required = false) String q,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "10") int size) {
    var pageable = PageRequest.of(page, Math.min(size, 50));
    var p = (q == null || q.isBlank())
        ? usersPageAll(pageable)
        : usersPageSearch(q, pageable);
    return p.map(u -> new AdminDtos.UserResponse(
        u.getId(),
        u.getEmail(),
        u.getFullName(),
        u.isEnabled(),
        u.getRoles().isEmpty()
            ? Set.of(RoleName.USER)
            : u.getRoles().stream().map(r -> r.getName()).collect(java.util.stream.Collectors.toSet())
    ));
  }

  @PostMapping("/users")
  public AdminDtos.UserResponse createUser(@Valid @RequestBody AdminDtos.CreateUserRequest req,
                                          Authentication auth,
                                          HttpServletRequest http) {
    var u = users.createUser(req.email(), req.fullName(), req.tempPassword(), req.roles(), req.enabled());
    audit.log(AuditAction.USER_CREATED, auth.getName(), u.getEmail(), "Admin created user", ip(http), ua(http));
    return new AdminDtos.UserResponse(u.getId(), u.getEmail(), u.getFullName(), u.isEnabled(),
        u.getRoles().isEmpty()? Set.of(RoleName.USER) : u.getRoles().stream().map(r -> r.getName()).collect(java.util.stream.Collectors.toSet()));
  }

  @PutMapping("/users/{id}")
  public AdminDtos.UserResponse updateUser(@PathVariable Long id,
                                          @Valid @RequestBody AdminDtos.UpdateUserRequest req,
                                          Authentication auth,
                                          HttpServletRequest http) {
    var u = users.updateUser(id, req.fullName(), req.roles());
    audit.log(AuditAction.USER_UPDATED, auth.getName(), u.getEmail(), "Admin updated user", ip(http), ua(http));
    return new AdminDtos.UserResponse(u.getId(), u.getEmail(), u.getFullName(), u.isEnabled(),
        u.getRoles().isEmpty()? Set.of(RoleName.USER) : u.getRoles().stream().map(r -> r.getName()).collect(java.util.stream.Collectors.toSet()));
  }

  @PutMapping("/users/{id}/status")
  public AdminDtos.UserResponse status(@PathVariable Long id,
                                      @Valid @RequestBody AdminDtos.UpdateStatusRequest req,
                                      Authentication auth,
                                      HttpServletRequest http) {
    boolean enabled = req.enabled() == null || req.enabled();
    var u = users.setStatus(id, enabled);
    audit.log(AuditAction.USER_STATUS_CHANGED, auth.getName(), u.getEmail(), "Admin changed status to " + enabled, ip(http), ua(http));
    return new AdminDtos.UserResponse(u.getId(), u.getEmail(), u.getFullName(), u.isEnabled(),
        u.getRoles().isEmpty()? Set.of(RoleName.USER) : u.getRoles().stream().map(r -> r.getName()).collect(java.util.stream.Collectors.toSet()));
  }

  @PostMapping("/users/{id}/reset-password")
  public void reset(@PathVariable Long id,
                    @Valid @RequestBody AdminDtos.ResetPasswordRequest req,
                    Authentication auth,
                    HttpServletRequest http) {
    var u = users.resetPassword(id, req.newPassword());
    audit.log(AuditAction.PASSWORD_RESET, auth.getName(), u.getEmail(), "Admin reset password", ip(http), ua(http));
  }

  @GetMapping("/audit")
  public Page<AuditDto> audit(@RequestParam(name = "q", required = false) String q,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size) {
    var pageable = PageRequest.of(page, Math.min(size, 50));
    return audit.search(q, pageable).map(a -> new AuditDto(a.getId(), a.getAction(), a.getActorEmail(), a.getTargetEmail(), a.getMessage(), a.getCreatedAt()));
  }

  // Small helpers
  private org.springframework.data.domain.Page<com.abhinav.eum.domain.UserAccount> usersPageAll(org.springframework.data.domain.Pageable pageable) {
    return usersAllRepo().findAll(pageable);
  }

  private org.springframework.data.domain.Page<com.abhinav.eum.domain.UserAccount> usersPageSearch(String q, org.springframework.data.domain.Pageable pageable) {
    return usersAllRepo().findByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(q, q, pageable);
  }

  private com.abhinav.eum.repo.UserRepository usersAllRepo() {
    // hack-free in real app; kept simple for portfolio: service exposes repository via method would be cleaner.
    return (com.abhinav.eum.repo.UserRepository) org.springframework.web.context.ContextLoader.getCurrentWebApplicationContext().getBean(com.abhinav.eum.repo.UserRepository.class);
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
