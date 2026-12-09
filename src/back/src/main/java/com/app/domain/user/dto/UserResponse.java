package com.app.domain.user.dto;

import java.util.UUID;

import com.app.domain.user.UserEntity;

public record UserResponse(
    UUID id,
    String email) {

  public static UserResponse from(UserEntity user) {
    return new UserResponse(user.getId(), user.getEmail());
  }
}
