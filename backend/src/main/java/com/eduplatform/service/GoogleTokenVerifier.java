package com.eduplatform.service;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.JWSAlgorithmFamilyJWSKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.SignedJWT;
import com.nimbusds.jwt.proc.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URL;
import java.time.Instant;
import java.util.Date;

@Service
public class GoogleTokenVerifier {
  private final String audienceClientId;

  public GoogleTokenVerifier(@Value("${app.google.audience-client-id}") String audienceClientId) {
    this.audienceClientId = audienceClientId;
  }

  public GoogleUser verify(String idToken) {
    try {
      SignedJWT jwt = SignedJWT.parse(idToken);
      JWKSet jwkSet = JWKSet.load(new URL("https://www.googleapis.com/oauth2/v3/certs"));
      JWKSource<SecurityContext> jwkSource = (jwkSelector, context) -> jwkSelector.select(jwkSet);

      ConfigurableJWTProcessor<SecurityContext> jwtProcessor = new DefaultJWTProcessor<>();
      JWSAlgorithmFamilyJWSKeySelector<SecurityContext> keySelector =
        new JWSAlgorithmFamilyJWSKeySelector<>(jwt.getHeader().getAlgorithm(), jwkSource);
      jwtProcessor.setJWSKeySelector(keySelector);

      SecurityContext ctx = null;
      jwtProcessor.process(jwt, ctx);

      var claims = jwt.getJWTClaimsSet();
      if (!claims.getAudience().contains(audienceClientId)) {
        throw new BadJWTException("Invalid audience");
      }
      if (claims.getExpirationTime().before(Date.from(Instant.now()))) {
        throw new BadJWTException("Expired token");
      }
      String sub = claims.getSubject();
      String email = (String) claims.getClaim("email");
      Boolean emailVerified = (Boolean) claims.getClaim("email_verified");
      String name = (String) claims.getClaim("name");
      String picture = (String) claims.getClaim("picture");
      return new GoogleUser(sub, email, emailVerified != null && emailVerified, name, picture);
    } catch (BadJWTException e) {
      throw new RuntimeException("Invalid Google ID token: " + e.getMessage());
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }
  public record GoogleUser(String sub, String email, boolean emailVerified, String name, String picture) {}
}