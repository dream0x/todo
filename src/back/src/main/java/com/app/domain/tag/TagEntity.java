package com.app.domain.tag;

import java.time.LocalDateTime;
import java.util.UUID;

import com.app.domain.tag.dto.CreateTagRequest;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TagEntity {
  private UUID id;
  private UUID userId;
  private String name;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public TagEntity(UUID userId, CreateTagRequest request) {
    this.userId = userId;
    this.name = request.name();
  }
}
