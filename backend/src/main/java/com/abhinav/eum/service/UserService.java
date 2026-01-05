package com.abhinav.eum.service;

import com.abhinav.eum.domain.Role;
import com.abhinav.eum.domain.RoleName;
import com.abhinav.eum.domain.UserAccount;
import com.abhinav.eum.exception.ApiException;
import com.abhinav.eum.repo.RoleRepository;
import com.abhinav.eum.repo.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class UserService {

  private final UserRepository users;
  private final RoleRepository roles;
  private final PasswordEncoder encoder;

  public UserService(UserRepository users, RoleRepository roles, PasswordEncoder encoder) {
    this.users = users;
    this.roles = roles;
    this.encoder = encoder;
  }

  public UserAccount requireByEmail(String email) {
    return users.findByEmailIgnoreCase(email)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
  }

  public UserAccount createUser(String email, String fullName, String rawPassword, Set<RoleName> roleNames, Boolean enabled) {
    if (users.existsByEmailIgnoreCase(email)) {
      throw new ApiException(HttpStatus.CONFLICT, "Email already exists");
    }
    Set<Role> rs = resolveRoles(roleNames == null || roleNames.isEmpty() ? Set.of(RoleName.USER) : roleNames);
    UserAccount u = UserAccount.builder()
        .email(email.toLowerCase())
        .fullName(fullName)
        .passwordHash(encoder.encode(rawPassword))
        .enabled(enabled == null ? true : enabled)
        .roles(rs)
        .build();
    return users.save(u);
  }

  public UserAccount updateUser(Long id, String fullName, Set<RoleName> roleNames) {
    UserAccount u = users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    u.setFullName(fullName);
    if (roleNames != null && !roleNames.isEmpty()) {
      u.setRoles(resolveRoles(roleNames));
    }
    return users.save(u);
  }

  public UserAccount setStatus(Long id, boolean enabled) {
    UserAccount u = users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    u.setEnabled(enabled);
    return users.save(u);
  }

  public UserAccount resetPassword(Long id, String newPassword) {
    UserAccount u = users.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    u.setPasswordHash(encoder.encode(newPassword));
    return users.save(u);
  }

  private Set<Role> resolveRoles(Set<RoleName> roleNames) {
    Set<Role> rs = new HashSet<>();
    for (RoleName rn : roleNames) {
      Role r = roles.findByName(rn).orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Role missing: " + rn));
      rs.add(r);
    }
    return rs;
  }
}
