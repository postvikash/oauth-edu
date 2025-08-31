package com.eduplatform.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration
public class KeyConfig {
  @Value("${app.jwt.public-key-pem}")
  private String publicKeyPem;
  @Value("${app.jwt.private-key-pem}")
  private String privateKeyPem;

  private static byte[] stripAndDecode(String pem, String begin, String end) {
    String normalized = pem.replace("\r", "").replace("\n", "\n");
    String body = normalized
      .replace(begin + "\n", "")
      .replace("\n" + end, "")
      .replace(begin, "")
      .replace(end, "")
      .replaceAll("-----.*?-----", "")
      .replaceAll("\n", "");
    return Base64.getDecoder().decode(body);
  }

  @Bean
  public RSAPublicKey jwtPublicKey() throws Exception {
    byte[] der = stripAndDecode(publicKeyPem, "-----BEGIN PUBLIC KEY-----", "-----END PUBLIC KEY-----");
    X509EncodedKeySpec spec = new X509EncodedKeySpec(der);
    return (RSAPublicKey) KeyFactory.getInstance("RSA").generatePublic(spec);
  }

  @Bean
  public RSAPrivateKey jwtPrivateKey() throws Exception {
    byte[] der = stripAndDecode(privateKeyPem, "-----BEGIN PRIVATE KEY-----", "-----END PRIVATE KEY-----");
    PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(der);
    return (RSAPrivateKey) KeyFactory.getInstance("RSA").generatePrivate(spec);
  }
}