package com.abhinav.eum.api.dto;

import com.abhinav.eum.domain.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

public class AdminDtos {

  public record CreateUserRequest(
      @Email @NotBlank String email,
      @NotBlank @Size(min = 2, max = 120) String fullName,
      @NotBlank @Size(min = 8, max = 72) String tempPassword,
      Set<RoleName> roles,
      Boolean enabled
  ) {}

  public record UpdateUserRequest(
      @NotBlank @Size(min = 2, max = 120) String fullName,
      Set<RoleName> roles
  ) {}

  public record UpdateStatusRequest(Boolean enabled) {}

  public record ResetPasswordRequest(@NotBlank @Size(min = 8, max = 72) String newPassword) {}

  public record UserResponse(
      Long id,
      String email,
      String fullName,
      boolean enabled,
      Set<RoleName> roles
  ) {}
}
