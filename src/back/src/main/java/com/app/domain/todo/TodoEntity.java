package com.app.domain.todo;

import java.time.LocalDateTime;
import java.util.UUID;

import com.app.domain.todo.dto.CreateTodoRequest;
import com.app.domain.todo.dto.UpdateTodoRequest;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TodoEntity {
  private UUID id;
  private String name;
  private String description;
  private boolean completed;
  private int version;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public TodoEntity(CreateTodoRequest request) {
    this.name = request.name();
    this.description = request.description();
    this.completed = false;
  }

  public TodoEntity(TodoEntity todo, UpdateTodoRequest request) {
    this.id = todo.getId();
    this.name = request.name();
    this.description = request.description();
    this.completed = request.completed();
    this.version = request.version();
  }
}
