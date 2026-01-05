package com.abhinav.eum.repo;

import com.abhinav.eum.domain.Role;
import com.abhinav.eum.domain.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
  Optional<Role> findByName(RoleName name);
}
