package com.abhinav.eum.bootstrap;

import com.abhinav.eum.domain.Role;
import com.abhinav.eum.domain.RoleName;
import com.abhinav.eum.domain.UserAccount;
import com.abhinav.eum.repo.RoleRepository;
import com.abhinav.eum.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DataSeeder implements CommandLineRunner {

  private final RoleRepository roles;
  private final UserRepository users;
  private final PasswordEncoder encoder;

  public DataSeeder(RoleRepository roles, UserRepository users, PasswordEncoder encoder) {
    this.roles = roles;
    this.users = users;
    this.encoder = encoder;
  }

  @Override
  public void run(String... args) {
    seedRoles();
    seedAdmin();
  }

  private void seedRoles() {
    for (RoleName rn : RoleName.values()) {
      roles.findByName(rn).orElseGet(() -> roles.save(Role.builder().name(rn).build()));
    }
  }

  private void seedAdmin() {
    String email = "admin@local.test";
    if (users.existsByEmailIgnoreCase(email)) return;

    Role adminRole = roles.findByName(RoleName.ADMIN).orElseThrow();
    Role managerRole = roles.findByName(RoleName.MANAGER).orElseThrow();
    Role userRole = roles.findByName(RoleName.USER).orElseThrow();

    UserAccount admin = UserAccount.builder()
        .email(email)
        .fullName("Local Admin")
        .passwordHash(encoder.encode("Admin@12345"))
        .enabled(true)
        .roles(Set.of(adminRole, managerRole, userRole))
        .build();

    users.save(admin);
  }
}
