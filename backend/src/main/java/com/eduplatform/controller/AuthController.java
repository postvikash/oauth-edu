package com.eduplatform.controller;

import com.eduplatform.model.RefreshToken;
import com.eduplatform.model.User;
import com.eduplatform.repository.RefreshTokenRepository;
import com.eduplatform.service.GoogleTokenVerifier;
import com.eduplatform.service.JwtService;
import com.eduplatform.service.TokenHashUtil;
import com.eduplatform.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final GoogleTokenVerifier googleVerifier;
  private final UserService userService;
  private final JwtService jwtService;
  private final RefreshTokenRepository refreshRepo;
  private final String cookieDomain;

  public AuthController(GoogleTokenVerifier googleVerifier, UserService userService, JwtService jwtService,
                        RefreshTokenRepository refreshRepo, @Value("${COOKIE_DOMAIN:}") String cookieDomain) {
    this.googleVerifier = googleVerifier;
    this.userService = userService;
    this.jwtService = jwtService;
    this.refreshRepo = refreshRepo;
    this.cookieDomain = cookieDomain;
  }

  record GoogleLoginRequest(String idToken) {}

  @PostMapping("/google")
  public ResponseEntity<?> loginWithGoogle(@RequestBody GoogleLoginRequest req, HttpServletResponse resp) {
    var g = googleVerifier.verify(req.idToken());
    User user = userService.upsertGoogleUser(g.sub(), g.email(), g.name(), g.picture());
    UUID sessionId = UUID.randomUUID();
    String access = jwtService.createAccessToken(user.getUserId(), user.getEmail(), user.getName(), user.getUserRole(), sessionId);

    // refresh: random 256-bit
    byte[] bytes = new byte[32]; new SecureRandom().nextBytes(bytes);
    String refreshRaw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    RefreshToken rt = userService.issueRefreshToken(user, sessionId, refreshRaw);

    setRefreshCookie(resp, refreshRaw);

    return ResponseEntity.ok(Map.of(
      "accessToken", access,
      "user", Map.of(
        "id", user.getUserId(),
        "email", user.getEmail(),
        "name", user.getName(),
        "profilePicture", user.getProfilePicture(),
        "profileCompleted", user.isProfileCompleted()
      )
    ));
  }

  @PostMapping("/refresh")
  public ResponseEntity<?> refresh(@CookieValue(name="refresh_token", required=false) String refreshCookie, HttpServletResponse resp) {
    if (refreshCookie == null) return ResponseEntity.status(401).body("No refresh token");
    var hash = TokenHashUtil.sha256B64(refreshCookie);
    var rows = refreshRepo.findAll();
    var match = rows.stream().filter(r -> hash.equals(r.getTokenHash())).findFirst();
    if (match.isEmpty()) return ResponseEntity.status(401).body("Invalid refresh");
    var rt = match.get();
    if (rt.getRevokedAt() != null || rt.getExpiresAt().isBefore(java.time.OffsetDateTime.now())) {
      return ResponseEntity.status(401).body("Expired or revoked");
    }
    var user = rt.getUser();
    String access = jwtService.createAccessToken(user.getUserId(), user.getEmail(), user.getName(), user.getUserRole(), rt.getSessionId());

    // rotate refresh
    byte[] bytes = new byte[32]; new SecureRandom().nextBytes(bytes);
    String newRaw = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    var newRt = new com.eduplatform.model.RefreshToken();
    newRt.setUser(user); newRt.setSessionId(rt.getSessionId());
    newRt.setTokenHash(TokenHashUtil.sha256B64(newRaw));
    newRt.setCreatedAt(java.time.OffsetDateTime.now());
    newRt.setExpiresAt(rt.getExpiresAt());
    newRt = refreshRepo.save(newRt);
    rt.setReplacedBy(newRt.getId());
    refreshRepo.save(rt);

    setRefreshCookie(resp, newRaw);
    return ResponseEntity.ok(Map.of("accessToken", access));
  }

  @PostMapping("/logout")
  public ResponseEntity<?> logout(@CookieValue(name="refresh_token", required=false) String refreshCookie, HttpServletResponse resp) {
    if (refreshCookie != null) {
      var hash = TokenHashUtil.sha256B64(refreshCookie);
      refreshRepo.findAll().forEach(rt -> {
        if (hash.equals(rt.getTokenHash())) {
          rt.setRevokedAt(java.time.OffsetDateTime.now());
          refreshRepo.save(rt);
        }
      });
    }
    Cookie c = new Cookie("refresh_token", "");
    c.setPath("/");
    c.setHttpOnly(true);
    c.setSecure(true);
    c.setMaxAge(0);
    if (!cookieDomain.isBlank()) c.setDomain(cookieDomain);
    resp.addCookie(c);
    return ResponseEntity.ok().build();
  }

  private void setRefreshCookie(HttpServletResponse resp, String value) {
    Cookie c = new Cookie("refresh_token", value);
    c.setHttpOnly(true); c.setSecure(true); c.setPath("/");
    c.setMaxAge(60 * 60 * 24 * 30); // 30d
    if (!cookieDomain.isBlank()) c.setDomain(cookieDomain);
    // SameSite=None via response header (Tomcat cookie API lacks attribute). Use setHeader:
    resp.addHeader("Set-Cookie", String.format("refresh_token=%s; Path=/; Max-Age=%d; HttpOnly; Secure; SameSite=None%s",
      value, 60*60*24*30, cookieDomain.isBlank()?"":"; Domain="+cookieDomain));
  }
}