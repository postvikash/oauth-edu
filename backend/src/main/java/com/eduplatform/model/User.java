package com.eduplatform.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {
  @Id @Column(name="user_id")
  private UUID userId = UUID.randomUUID();

  @Column(name="google_id", unique = true, nullable = false)
  private String googleId;

  @Column(unique = true, nullable = false)
  private String email;

  @Column(nullable = false)
  private String name;

  @Column(name="profile_picture")
  private String profilePicture;

  @Column(name="auth_provider")
  private String authProvider = "GOOGLE";

  @Column(name="user_role")
  private String userRole = "STUDENT";

  @Column(name="profile_completed")
  private boolean profileCompleted = false;

  @Column(name="onboarding_status")
  private String onboardingStatus = "EMAIL_VERIFIED";

  @Column(name="is_active")
  private boolean isActive = true;

  @Column(name="email_verified")
  private boolean emailVerified = true;

  @Column(name="created_at")
  private OffsetDateTime createdAt = OffsetDateTime.now();

  @Column(name="last_login_at")
  private OffsetDateTime lastLoginAt = OffsetDateTime.now();

  @Column(name="updated_at")
  private OffsetDateTime updatedAt = OffsetDateTime.now();

  // Getters/setters omitted for brevity. Implement as needed.
}