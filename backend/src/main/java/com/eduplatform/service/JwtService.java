package com.eduplatform.service;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.interfaces.RSAPrivateKey;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {
  private final RSAPrivateKey privateKey;
  private final String issuer;
  private final long accessTtlSec;

  public JwtService(RSAPrivateKey privateKey,
                    @Value("${app.jwt.issuer}") String issuer,
                    @Value("${app.jwt.access-token-ttl-seconds}") long accessTtlSec) {
    this.privateKey = privateKey;
    this.issuer = issuer;
    this.accessTtlSec = accessTtlSec;
  }

  public String createAccessToken(UUID userId, String email, String name, String role, UUID sessionId) {
    try {
      Instant now = Instant.now();
      JWTClaimsSet claims = new JWTClaimsSet.Builder()
        .issuer(issuer)
        .issueTime(Date.from(now))
        .expirationTime(Date.from(now.plusSeconds(accessTtlSec)))
        .subject(userId.toString())
        .claim("email", email)
        .claim("name", name)
        .claim("role", role)
        .claim("sid", sessionId.toString())
        .jwtID(UUID.randomUUID().toString())
        .build();
      JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.RS256).type(JOSEObjectType.JWT).build();
      SignedJWT jwt = new SignedJWT(header, claims);
      jwt.sign(new RSASSASigner(privateKey));
      return jwt.serialize();
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }
}