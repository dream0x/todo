package com.app.domain.auth.dto;

import java.util.Locale;

import com.app.domain.user.UserProfileConstraints;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SignupRequest(
    @NotBlank @Email @Size(max = 255) String email,
    @NotBlank @Size(min = 8, max = 72) String password,
    @Size(max = UserProfileConstraints.NAME_MAX_LENGTH) String name,
    @Size(max = UserProfileConstraints.ICON_IMAGE_MAX_LENGTH)
    @Pattern(regexp = UserProfileConstraints.ICON_IMAGE_PATTERN) String iconImage) {

  public SignupRequest {
    email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    name = UserProfileConstraints.blankToNull(name);
    iconImage = UserProfileConstraints.blankToNull(iconImage);
  }

  public SignupRequest(String email, String password) {
    this(email, password, null, null);
  }
}
