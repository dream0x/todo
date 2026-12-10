package com.app.domain.auth;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.app.domain.auth.dto.AuthResponse;
import com.app.domain.auth.dto.LoginRequest;
import com.app.domain.auth.dto.SignupRequest;
import com.app.domain.auth.dto.UpdateEmailRequest;
import com.app.domain.auth.dto.UpdatePasswordRequest;
import com.app.domain.auth.dto.UpdateProfileRequest;
import com.app.domain.project.ProjectService;
import com.app.domain.user.UserEntity;
import com.app.domain.user.UserRepository;
import com.app.domain.user.dto.UserResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthService {
  private static final int BCRYPT_MAX_BYTES = 72;

  private final UserRepository userRepository;
  private final JwtService jwtService;
  private final ProjectService projectService;
  private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  public AuthResponse signup(SignupRequest request) {
    validatePasswordBytes(request.password());
    if (userRepository.findByEmail(request.email()).isPresent()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "このメールアドレスは既に登録されています。");
    }
    UserEntity user = new UserEntity(request.email(), passwordEncoder.encode(request.password()));
    user.setName(request.name());
    user.setIconImage(request.iconImage());
    userRepository.create(user);
    projectService.createInbox(user.getId());
    return issueToken(user);
  }

  public AuthResponse login(LoginRequest request) {
    UserEntity user = userRepository.findByEmail(request.email())
        .filter(found -> passwordEncoder.matches(request.password(), found.getPasswordHash()))
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "メールアドレスまたはパスワードが正しくありません。"));
    return issueToken(user);
  }

  public UserResponse me(UUID userId) {
    return UserResponse.from(findCurrentUser(userId));
  }

  public UserResponse updateProfile(UUID userId, UpdateProfileRequest request) {
    UserEntity user = findCurrentUser(userId);
    user.setName(request.name());
    user.setIconImage(request.iconImage());
    userRepository.update(user);
    return UserResponse.from(user);
  }

  public UserResponse updateEmail(UUID userId, UpdateEmailRequest request) {
    UserEntity user = findCurrentUser(userId);
    verifyCurrentPassword(user, request.currentPassword());
    if (!user.getEmail().equals(request.email())) {
      if (userRepository.findByEmail(request.email()).isPresent()) {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "このメールアドレスは既に登録されています。");
      }
      user.setEmail(request.email());
      userRepository.update(user);
    }
    return UserResponse.from(user);
  }

  public void updatePassword(UUID userId, UpdatePasswordRequest request) {
    UserEntity user = findCurrentUser(userId);
    verifyCurrentPassword(user, request.currentPassword());
    validatePasswordBytes(request.newPassword());
    user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
    userRepository.update(user);
  }

  private UserEntity findCurrentUser(UUID userId) {
    return userRepository.findById(userId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "認証情報が無効です。ログインし直してください。"));
  }

  // 認証済みユーザーのパスワード確認失敗は 400 にする（401 だとフロントがログアウトさせてしまうため）
  private void verifyCurrentPassword(UserEntity user, String currentPassword) {
    if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "現在のパスワードが正しくありません。");
    }
  }

  private void validatePasswordBytes(String password) {
    if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "パスワードは72バイト以内で入力してください。");
    }
  }

  private AuthResponse issueToken(UserEntity user) {
    return new AuthResponse(jwtService.createToken(user.getId()), UserResponse.from(user));
  }
}
