package com.eduplatform.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name="users")
public class User {
  @Id
  @Column(name="user_id")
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

  // getters & setters
  public UUID getUserId() { return userId; }
  public void setUserId(UUID userId) { this.userId = userId; }
  public String getGoogleId() { return googleId; }
  public void setGoogleId(String googleId) { this.googleId = googleId; }
  public String getEmail() { return email; }
  public void setEmail(String email) { this.email = email; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getProfilePicture() { return profilePicture; }
  public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }
  public String getAuthProvider() { return authProvider; }
  public void setAuthProvider(String authProvider) { this.authProvider = authProvider; }
  public String getUserRole() { return userRole; }
  public void setUserRole(String userRole) { this.userRole = userRole; }
  public boolean isProfileCompleted() { return profileCompleted; }
  public void setProfileCompleted(boolean profileCompleted) { this.profileCompleted = profileCompleted; }
  public String getOnboardingStatus() { return onboardingStatus; }
  public void setOnboardingStatus(String onboardingStatus) { this.onboardingStatus = onboardingStatus; }
  public boolean isActive() { return isActive; }
  public void setActive(boolean active) { isActive = active; }
  public boolean isEmailVerified() { return emailVerified; }
  public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; }
  public OffsetDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }
  public OffsetDateTime getLastLoginAt() { return lastLoginAt; }
  public void setLastLoginAt(OffsetDateTime lastLoginAt) { this.lastLoginAt = lastLoginAt; }
  public OffsetDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }
}
