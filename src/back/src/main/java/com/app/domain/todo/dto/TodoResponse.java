package com.app.domain.todo.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.app.domain.todo.TodoEntity;

public record TodoResponse(
    UUID id,
    String name,
    String description,
    boolean completed,
    int version,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {

  public static TodoResponse from(TodoEntity todo) {
    return new TodoResponse(
        todo.getId(),
        todo.getName(),
        todo.getDescription(),
        todo.isCompleted(),
        todo.getVersion(),
        todo.getCreatedAt(),
        todo.getUpdatedAt());
  }
}
