package com.eduplatform.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
public class DashboardController {
  @GetMapping("/api/dashboard")
  public Map<String,Object> dash() {
    return Map.of("message","Welcome to your dashboard","ts",java.time.Instant.now().toString());
  }
}