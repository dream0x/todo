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
    if (request.password().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "パスワードは72バイト以内で入力してください。");
    }
    if (userRepository.findByEmail(request.email()).isPresent()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "このメールアドレスは既に登録されています。");
    }
    UserEntity user = new UserEntity(request.email(), passwordEncoder.encode(request.password()));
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
    return userRepository.findById(userId)
        .map(UserResponse::from)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "認証情報が無効です。ログインし直してください。"));
  }

  private AuthResponse issueToken(UserEntity user) {
    return new AuthResponse(jwtService.createToken(user.getId()), UserResponse.from(user));
  }
}
