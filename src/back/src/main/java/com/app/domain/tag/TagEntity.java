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
  private String name;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public TagEntity(CreateTagRequest request) {
    this.name = request.name();
  }
}
