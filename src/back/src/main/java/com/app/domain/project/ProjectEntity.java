package com.app.domain.project;

import java.time.LocalDateTime;
import java.util.UUID;

import com.app.domain.project.dto.CreateProjectRequest;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ProjectEntity {
  private UUID id;
  private UUID userId;
  private String name;
  private boolean inbox;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public ProjectEntity(UUID userId, CreateProjectRequest request) {
    this.userId = userId;
    this.name = request.name();
    this.inbox = false;
  }

  private ProjectEntity(UUID userId, String name, boolean inbox) {
    this.userId = userId;
    this.name = name;
    this.inbox = inbox;
  }

  public static ProjectEntity inbox(UUID userId, String name) {
    return new ProjectEntity(userId, name, true);
  }
}
