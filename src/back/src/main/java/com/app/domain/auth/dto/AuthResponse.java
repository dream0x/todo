package com.app.domain.auth.dto;

import com.app.domain.user.dto.UserResponse;

public record AuthResponse(
    String token,
    UserResponse user) {
}
