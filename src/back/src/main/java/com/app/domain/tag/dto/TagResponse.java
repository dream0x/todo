package com.app.domain.tag.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.app.domain.tag.TagEntity;

public record TagResponse(
    UUID id,
    String name,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {

  public static TagResponse from(TagEntity tag) {
    return new TagResponse(
        tag.getId(),
        tag.getName(),
        tag.getCreatedAt(),
        tag.getUpdatedAt());
  }
}
