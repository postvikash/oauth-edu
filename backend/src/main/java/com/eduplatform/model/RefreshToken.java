package com.eduplatform.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name="refresh_tokens")
public class RefreshToken {
  @Id
  private UUID id = UUID.randomUUID();

  @ManyToOne(optional=false)
  @JoinColumn(name="user_id")
  private User user;

  @Column(name="session_id", nullable=false)
  private UUID sessionId;

  @Column(name="token_hash", nullable=false, length=512)
  private String tokenHash;

  @Column(name="created_at")
  private OffsetDateTime createdAt = OffsetDateTime.now();

  @Column(name="expires_at")
  private OffsetDateTime expiresAt;

  @Column(name="replaced_by")
  private UUID replacedBy;

  @Column(name="revoked_at")
  private OffsetDateTime revokedAt;

  // getters & setters
  public UUID getId() { return id; }
  public void setId(UUID id) { this.id = id; }
  public User getUser() { return user; }
  public void setUser(User user) { this.user = user; }
  public UUID getSessionId() { return sessionId; }
  public void setSessionId(UUID sessionId) { this.sessionId = sessionId; }
  public String getTokenHash() { return tokenHash; }
  public void setTokenHash(String tokenHash) { this.tokenHash = tokenHash; }
  public OffsetDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
  public OffsetDateTime getExpiresAt() { return expiresAt; }
  public void setExpiresAt(OffsetDateTime expiresAt) { this.expiresAt = expiresAt; }
  public UUID getReplacedBy() { return replacedBy; }
  public void setReplacedBy(UUID replacedBy) { this.replacedBy = replacedBy; }
  public OffsetDateTime getRevokedAt() { return revokedAt; }
  public void setRevokedAt(OffsetDateTime revokedAt) { this.revokedAt = revokedAt; }
}
