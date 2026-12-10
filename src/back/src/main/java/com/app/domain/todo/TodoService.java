package com.app.domain.todo;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.app.domain.project.ProjectRepository;
import com.app.domain.tag.TagRepository;
import com.app.domain.todo.dto.CreateTodoRequest;
import com.app.domain.todo.dto.TodoResponse;
import com.app.domain.todo.dto.UpdateTodoRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class TodoService {
  private static final String TODO_NOT_FOUND_MESSAGE = "対象のTodoが見つかりません。";
  private static final String TAG_NOT_FOUND_MESSAGE = "対象のタグが見つかりません。";
  private static final String PROJECT_NOT_FOUND_MESSAGE = "対象のプロジェクトが見つかりません。";

  private final TodoRepository todoRepository;
  private final TagRepository tagRepository;
  private final ProjectRepository projectRepository;

  public List<TodoResponse> findAll(UUID userId) {
    return todoRepository.findAll(userId).stream()
        .map(TodoResponse::from)
        .toList();
  }

  public TodoResponse findById(UUID userId, UUID id) {
    return TodoResponse.from(findEntityById(userId, id));
  }

  public TodoResponse create(UUID userId, CreateTodoRequest request) {
    validateProjectExists(userId, request.projectId());
    TodoEntity todo = new TodoEntity(userId, request);
    todoRepository.create(todo);
    replaceTags(userId, todo.getId(), request.tagIds());
    return findById(userId, todo.getId());
  }

  public TodoResponse update(UUID userId, UUID id, UpdateTodoRequest request) {
    validateProjectExists(userId, request.projectId());
    TodoEntity todo = new TodoEntity(findEntityById(userId, id), request);
    if (todoRepository.update(todo) == 0) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "別のリクエストによってTodoが変更されました。");
    }
    replaceTags(userId, id, request.tagIds());
    return findById(userId, id);
  }

  public void delete(UUID userId, UUID id) {
    if (todoRepository.deleteById(id, userId) == 0) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, TODO_NOT_FOUND_MESSAGE);
    }
  }

  private void replaceTags(UUID userId, UUID todoId, List<UUID> requestedTagIds) {
    List<UUID> tagIds = requestedTagIds.stream().distinct().toList();
    for (UUID tagId : tagIds) {
      if (tagRepository.findById(tagId, userId).isEmpty()) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, TAG_NOT_FOUND_MESSAGE);
      }
    }
    todoRepository.deleteTagsByTodoId(todoId);
    if (!tagIds.isEmpty()) {
      todoRepository.addTags(todoId, tagIds);
    }
  }

  private void validateProjectExists(UUID userId, UUID projectId) {
    if (projectRepository.findById(projectId, userId).isEmpty()) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, PROJECT_NOT_FOUND_MESSAGE);
    }
  }

  private TodoEntity findEntityById(UUID userId, UUID id) {
    return todoRepository.findById(id, userId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, TODO_NOT_FOUND_MESSAGE));
  }
}
