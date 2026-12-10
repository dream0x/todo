package com.app.domain.project.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.app.domain.project.ProjectEntity;

public record ProjectResponse(
    UUID id,
    String name,
    boolean inbox,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {

  public static ProjectResponse from(ProjectEntity project) {
    return new ProjectResponse(
        project.getId(),
        project.getName(),
        project.isInbox(),
        project.getCreatedAt(),
        project.getUpdatedAt());
  }
}
