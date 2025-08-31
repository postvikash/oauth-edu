package com.eduplatform.service;

import com.eduplatform.model.RefreshToken;
import com.eduplatform.model.User;
import com.eduplatform.repository.RefreshTokenRepository;
import com.eduplatform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
  private final UserRepository users;
  private final RefreshTokenRepository refreshTokens;
  private final long refreshTtlDays;

  public UserService(UserRepository users,
                     RefreshTokenRepository refreshTokens,
                     @Value("${app.jwt.refresh-token-ttl-days}") long refreshTtlDays) {
    this.users = users;
    this.refreshTokens = refreshTokens;
    this.refreshTtlDays = refreshTtlDays;
  }

  public User upsertGoogleUser(String googleSub, String email, String name, String picture) {
    Optional<User> existing = users.findByGoogleId(googleSub);
    User u = existing.orElseGet(User::new);
    u.setGoogleId(googleSub);
    u.setEmail(email);
    u.setName(name == null ? email : name);
    u.setProfilePicture(picture);
    u.setLastLoginAt(OffsetDateTime.now());
    u.setUpdatedAt(OffsetDateTime.now());
    return users.save(u);
  }

  public RefreshToken issueRefreshToken(User user, UUID sessionId, String rawToken) {
    RefreshToken rt = new RefreshToken();
    rt.setUser(user);
    rt.setSessionId(sessionId);
    rt.setTokenHash(TokenHashUtil.sha256B64(rawToken));
    rt.setCreatedAt(OffsetDateTime.now());
    rt.setExpiresAt(OffsetDateTime.now().plusDays(refreshTtlDays));
    return refreshTokens.save(rt);
  }
}