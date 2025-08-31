package com.eduplatform.repository;

import com.eduplatform.model.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
  Optional<RefreshToken> findById(UUID id);
  void deleteByExpiresAtBefore(OffsetDateTime now);
}