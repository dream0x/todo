package com.app.domain.todo;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.app.domain.tag.TagRepository;
import com.app.domain.todo.dto.CreateTodoRequest;
import com.app.domain.todo.dto.TodoResponse;
import com.app.domain.todo.dto.UpdateTodoRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class TodoService {
  private final TodoRepository todoRepository;
  private final TagRepository tagRepository;

  public List<TodoResponse> findAll() {
    return todoRepository.findAll().stream()
        .map(TodoResponse::from)
        .toList();
  }

  public TodoResponse findById(UUID id) {
    return TodoResponse.from(findEntityById(id));
  }

  public TodoResponse create(CreateTodoRequest request) {
    TodoEntity createTodo = new TodoEntity(request);
    todoRepository.create(createTodo);
    replaceTags(createTodo.getId(), request.tagIds());
    return findById(createTodo.getId());
  }

  public TodoResponse update(UUID id, UpdateTodoRequest request) {
    TodoEntity findTodo = findEntityById(id);
    TodoEntity updateTodo = new TodoEntity(findTodo, request);
    if (todoRepository.update(updateTodo) == 0) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "別のリクエストによってTodoが変更されました。");
    }
    replaceTags(updateTodo.getId(), request.tagIds());
    return findById(updateTodo.getId());
  }

  public void delete(UUID id) {
    if (todoRepository.deleteById(id) == 0) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "対象のTodoが見つかりません。");
    }
  }

  private void replaceTags(UUID todoId, List<UUID> requestedTagIds) {
    List<UUID> tagIds = requestedTagIds.stream().distinct().toList();
    for (UUID tagId : tagIds) {
      if (tagRepository.findById(tagId).isEmpty()) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "対象のタグが見つかりません。");
      }
    }
    todoRepository.deleteTagsByTodoId(todoId);
    if (!tagIds.isEmpty()) {
      todoRepository.addTags(todoId, tagIds);
    }
  }

  private TodoEntity findEntityById(UUID id) {
    return todoRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "対象のTodoが見つかりません。"));
  }
}
