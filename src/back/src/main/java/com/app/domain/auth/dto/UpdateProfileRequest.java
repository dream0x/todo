package com.app.domain.auth.dto;

import com.app.domain.user.UserProfileConstraints;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// 名前とアイコンは送られた値で置き換える（null を送ると削除される）
public record UpdateProfileRequest(
    @Size(max = UserProfileConstraints.NAME_MAX_LENGTH) String name,
    @Size(max = UserProfileConstraints.ICON_IMAGE_MAX_LENGTH)
    @Pattern(regexp = UserProfileConstraints.ICON_IMAGE_PATTERN) String iconImage) {

  public UpdateProfileRequest {
    name = UserProfileConstraints.blankToNull(name);
    iconImage = UserProfileConstraints.blankToNull(iconImage);
  }
}
