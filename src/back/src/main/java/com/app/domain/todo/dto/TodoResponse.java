package com.app.domain.todo.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.app.domain.tag.dto.TagResponse;
import com.app.domain.todo.TodoEntity;

public record TodoResponse(
    UUID id,
    UUID projectId,
    String name,
    String description,
    boolean completed,
    LocalDate dueDate,
    int version,
    List<TagResponse> tags,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {

  public static TodoResponse from(TodoEntity todo) {
    return new TodoResponse(
        todo.getId(),
        todo.getProjectId(),
        todo.getName(),
        todo.getDescription(),
        todo.isCompleted(),
        todo.getDueDate(),
        todo.getVersion(),
        todo.getTags().stream().map(TagResponse::from).toList(),
        todo.getCreatedAt(),
        todo.getUpdatedAt());
  }
}
