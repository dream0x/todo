package com.app.domain.user;

import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserEntity {
  private UUID id;
  private String email;
  private String passwordHash;
  private String name;
  private String iconImage;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public UserEntity(String email, String passwordHash) {
    this.email = email;
    this.passwordHash = passwordHash;
  }
}
