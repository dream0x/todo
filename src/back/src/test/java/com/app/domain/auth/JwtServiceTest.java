package com.app.domain.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class JwtServiceTest {
  private static final String SECRET = "test-secret-key-that-is-at-least-32-bytes";

  private final JwtService jwtService = new JwtService(SECRET, 1);

  @Test
  void parsesUserIdFromIssuedToken() {
    UUID userId = UUID.randomUUID();

    assertThat(jwtService.parseUserId(jwtService.createToken(userId))).contains(userId);
  }

  @Test
  void rejectsTokenSignedWithAnotherSecret() {
    String token = new JwtService("another-secret-key-that-is-at-least-32-bytes", 1)
        .createToken(UUID.randomUUID());

    assertThat(jwtService.parseUserId(token)).isEmpty();
  }

  @Test
  void rejectsTamperedOrMalformedToken() {
    String token = jwtService.createToken(UUID.randomUUID());
    String tampered = token.substring(0, token.length() - 1) + (token.endsWith("A") ? "B" : "A");

    assertThat(jwtService.parseUserId(tampered)).isEmpty();
    assertThat(jwtService.parseUserId("not-a-jwt")).isEmpty();
  }
}
