package com.eduplatform.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {
  @Id
  private UUID id = UUID.randomUUID();

  @ManyToOne(optional = false)
  @JoinColumn(name="user_id")
  private User user;

  @Column(name="session_id", nullable = false)
  private UUID sessionId;

  @Column(name="token_hash", nullable = false, length=512)
  private String tokenHash;

  @Column(name="created_at")
  private OffsetDateTime createdAt = OffsetDateTime.now();

  @Column(name="expires_at")
  private OffsetDateTime expiresAt;

  @Column(name="replaced_by")
  private UUID replacedBy;

  @Column(name="revoked_at")
  private OffsetDateTime revokedAt;
  // Getters/setters omitted for brevity.
}