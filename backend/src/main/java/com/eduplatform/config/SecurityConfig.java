package com.eduplatform.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  @Bean
  SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                    .requestMatchers("/api/auth/**").permitAll()
                    .requestMatchers("/actuator/**").permitAll()
                    .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth -> oauth.jwt(Customizer.withDefaults()));

    return http.build();
  }

  // === NEW: JwtDecoder bean using your public RSA key (from env/property) ===
  @Bean
  JwtDecoder jwtDecoder(
          // You can set either SPRING property `app.jwt.public-key-pem` or env var `JWT_PUBLIC_KEY_PEM`
          @Value("${app.jwt.public-key-pem:#{null}}") String publicKeyFromProps
  ) throws Exception {
    // Prefer Spring property if present; otherwise read raw env var
    String pem = publicKeyFromProps != null ? publicKeyFromProps : System.getenv("JWT_PUBLIC_KEY_PEM");
    if (pem == null || pem.isBlank()) {
      throw new IllegalStateException("Missing JWT public key PEM (set env JWT_PUBLIC_KEY_PEM or property app.jwt.public-key-pem)");
    }
    RSAPublicKey publicKey = parseRsaPublicKeyFromPem(pem);
    return NimbusJwtDecoder.withPublicKey(publicKey).build();
  }

  private static RSAPublicKey parseRsaPublicKeyFromPem(String pem) throws Exception {
    String normalized = pem
            .replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .replaceAll("\\s", "");
    byte[] der = Base64.getDecoder().decode(normalized);
    X509EncodedKeySpec keySpec = new X509EncodedKeySpec(der);
    return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(keySpec);
  }

  @Bean
  CorsConfigurationSource corsConfigurationSource() {
    var cfg = new CorsConfiguration();
    cfg.addAllowedOrigin(System.getenv().getOrDefault("CORS_ALLOWED_ORIGINS", "http://localhost:5173"));
    cfg.addAllowedHeader("*");
    cfg.addAllowedMethod("*");
    cfg.setAllowCredentials(true);

    var source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", cfg);
    return source;
  }
}
