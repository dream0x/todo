package com.app.domain.user.dto;

import java.util.UUID;

import com.app.domain.user.UserEntity;

public record UserResponse(
    UUID id,
    String email,
    String name,
    String iconImage) {

  public static UserResponse from(UserEntity user) {
    return new UserResponse(user.getId(), user.getEmail(), user.getName(), user.getIconImage());
  }
}
