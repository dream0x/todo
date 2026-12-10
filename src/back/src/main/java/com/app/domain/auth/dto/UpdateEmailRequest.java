package com.app.domain.auth.dto;

import java.util.Locale;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateEmailRequest(
    @NotBlank @Email @Size(max = 255) String email,
    @NotBlank @Size(max = 72) String currentPassword) {

  public UpdateEmailRequest {
    email = email == null ? null : email.trim().toLowerCase(Locale.ROOT);
  }
}
