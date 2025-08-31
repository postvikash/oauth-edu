package com.eduplatform.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import java.util.Map;

@RestController
public class UserController {
  @GetMapping("/api/user/me")
  public Map<String,Object> me(@AuthenticationPrincipal Jwt jwt) {
    return Map.of(
      "sub", jwt.getSubject(),
      "email", jwt.getClaim("email"),
      "name", jwt.getClaim("name"),
      "role", jwt.getClaim("role")
    );
  }
}