package com.app.domain.auth;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.app.domain.auth.dto.AuthResponse;
import com.app.domain.auth.dto.LoginRequest;
import com.app.domain.auth.dto.SignupRequest;
import com.app.domain.auth.dto.UpdateEmailRequest;
import com.app.domain.auth.dto.UpdatePasswordRequest;
import com.app.domain.auth.dto.UpdateProfileRequest;
import com.app.domain.user.dto.UserResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("auth")
@RequiredArgsConstructor
public class AuthController {
  private final AuthService authService;

  @PostMapping("signup")
  @ResponseStatus(HttpStatus.CREATED)
  public AuthResponse signup(@Valid @RequestBody SignupRequest request) {
    return authService.signup(request);
  }

  @PostMapping("login")
  public AuthResponse login(@Valid @RequestBody LoginRequest request) {
    return authService.login(request);
  }

  @GetMapping("me")
  public UserResponse me(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) UUID userId) {
    return authService.me(userId);
  }

  @PatchMapping("me/profile")
  public UserResponse updateProfile(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) UUID userId,
      @Valid @RequestBody UpdateProfileRequest request) {
    return authService.updateProfile(userId, request);
  }

  @PatchMapping("me/email")
  public UserResponse updateEmail(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) UUID userId,
      @Valid @RequestBody UpdateEmailRequest request) {
    return authService.updateEmail(userId, request);
  }

  @PatchMapping("me/password")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void updatePassword(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) UUID userId,
      @Valid @RequestBody UpdatePasswordRequest request) {
    authService.updatePassword(userId, request);
  }
}
