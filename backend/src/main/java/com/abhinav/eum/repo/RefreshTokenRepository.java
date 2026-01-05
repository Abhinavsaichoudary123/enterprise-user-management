package com.abhinav.eum.repo;

import com.abhinav.eum.domain.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
  Optional<RefreshToken> findByTokenHash(String tokenHash);
  List<RefreshToken> findByUser_IdAndRevokedFalse(Long userId);
  long deleteByExpiresAtBefore(Instant now);
}
