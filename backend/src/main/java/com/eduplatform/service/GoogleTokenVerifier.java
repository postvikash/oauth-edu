package com.eduplatform.service;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.RemoteJWKSet;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.nimbusds.jwt.proc.BadJWTException;
import com.nimbusds.jwt.proc.ConfigurableJWTProcessor;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URL;
import java.time.Instant;
import java.util.Date;

@Service
public class GoogleTokenVerifier {

  private final String audienceClientId;
  private final ConfigurableJWTProcessor<SecurityContext> jwtProcessor;

  public GoogleTokenVerifier(@Value("${app.google.audience-client-id}") String audienceClientId) throws Exception {
    this.audienceClientId = audienceClientId;

    // Use Google's JWKS endpoint
    JWKSource<SecurityContext> jwkSource =
            new RemoteJWKSet<>(new URL("https://www.googleapis.com/oauth2/v3/certs"));

    // Processor that verifies RS256 signatures against JWKS
    this.jwtProcessor = new DefaultJWTProcessor<>();
    this.jwtProcessor.setJWSKeySelector(
            new JWSVerificationKeySelector<>(JWSAlgorithm.RS256, jwkSource)
    );
  }

  public GoogleUser verify(String idToken) {
    try {
      // Parse & verify signature + get claims
      SignedJWT jwt = SignedJWT.parse(idToken);
      JWTClaimsSet claims = jwtProcessor.process(jwt, null);

      // Validate audience and expiration
      if (claims.getAudience() == null || !claims.getAudience().contains(audienceClientId)) {
        throw new BadJWTException("Invalid audience");
      }
      if (claims.getExpirationTime() == null ||
              claims.getExpirationTime().before(Date.from(Instant.now()))) {
        throw new BadJWTException("Expired token");
      }

      String sub = claims.getSubject();
      String email = (String) claims.getClaim("email");
      Boolean emailVerified = (Boolean) claims.getClaim("email_verified");
      String name = (String) claims.getClaim("name");
      String picture = (String) claims.getClaim("picture");

      return new GoogleUser(
              sub,
              email,
              emailVerified != null && emailVerified,
              name,
              picture
      );

    } catch (BadJWTException e) {
      throw new RuntimeException("Invalid Google ID token: " + e.getMessage(), e);
    } catch (Exception e) {
      throw new RuntimeException("Failed to verify Google ID token", e);
    }
  }

  /** Plain POJO to avoid Lombok/Spring @Value name clash */
  public static class GoogleUser {
    private final String sub;
    private final String email;
    private final boolean emailVerified;
    private final String name;
    private final String picture;

    public GoogleUser(String sub, String email, boolean emailVerified, String name, String picture) {
      this.sub = sub;
      this.email = email;
      this.emailVerified = emailVerified;
      this.name = name;
      this.picture = picture;
    }

    public String getSub() { return sub; }
    public String getEmail() { return email; }
    public boolean isEmailVerified() { return emailVerified; }
    public String getName() { return name; }
    public String getPicture() { return picture; }
  }
}
