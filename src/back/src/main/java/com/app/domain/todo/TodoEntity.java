package com.app.domain.todo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.app.domain.tag.TagEntity;
import com.app.domain.todo.dto.CreateTodoRequest;
import com.app.domain.todo.dto.UpdateTodoRequest;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TodoEntity {
  private UUID id;
  private UUID userId;
  private UUID projectId;
  private String name;
  private String description;
  private boolean completed;
  private LocalDate dueDate;
  private int version;
  private List<TagEntity> tags = new ArrayList<>();
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public TodoEntity(UUID userId, CreateTodoRequest request) {
    this.userId = userId;
    this.projectId = request.projectId();
    this.name = request.name();
    this.description = request.description();
    this.completed = false;
    this.dueDate = request.dueDate();
  }

  public TodoEntity(TodoEntity todo, UpdateTodoRequest request) {
    this.id = todo.getId();
    this.userId = todo.getUserId();
    this.projectId = request.projectId();
    this.name = request.name();
    this.description = request.description();
    this.completed = request.completed();
    this.dueDate = request.dueDate();
    this.version = request.version();
  }
}
