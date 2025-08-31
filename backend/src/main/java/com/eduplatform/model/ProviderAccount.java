package com.eduplatform.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Entity
@Data
@Table(name = "provider_accounts", uniqueConstraints = @UniqueConstraint(columnNames = {"provider","provider_subject"}))
public class ProviderAccount {
  @Id
  private UUID id = UUID.randomUUID();

  @ManyToOne(optional = false)
  @JoinColumn(name="user_id")
  private User user;

  private String provider;

  @Column(name="provider_subject", nullable = false)
  private String providerSubject;

  private String email;

  private OffsetDateTime createdAt = OffsetDateTime.now();
  // Getters/setters omitted for brevity.
}