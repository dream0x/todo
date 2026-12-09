package com.app.domain.auth;

import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {
  public static final String USER_ID_ATTRIBUTE = "userId";

  private static final String BEARER_PREFIX = "Bearer ";

  private final JwtService jwtService;

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
    String header = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (header == null || !header.startsWith(BEARER_PREFIX)) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "ログインが必要です。");
    }
    UUID userId = jwtService.parseUserId(header.substring(BEARER_PREFIX.length()))
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "認証情報が無効です。ログインし直してください。"));
    request.setAttribute(USER_ID_ATTRIBUTE, userId);
    return true;
  }
}
