package com.app.domain.user;

public final class UserProfileConstraints {
  public static final int NAME_MAX_LENGTH = 50;
  // 256px の JPEG を base64 化した data URL を想定した上限
  public static final int ICON_IMAGE_MAX_LENGTH = 300_000;
  public static final String ICON_IMAGE_PATTERN = "^data:image/(jpeg|png|webp);base64,[A-Za-z0-9+/]+=*$";

  private UserProfileConstraints() {
  }

  public static String blankToNull(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }
}
