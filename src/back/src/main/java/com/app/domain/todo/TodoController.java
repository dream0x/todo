package com.app.domain.todo;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.app.domain.auth.AuthInterceptor;
import com.app.domain.todo.dto.CreateTodoRequest;
import com.app.domain.todo.dto.TodoResponse;
import com.app.domain.todo.dto.UpdateTodoRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("todos")
@RequiredArgsConstructor
public class TodoController {
  private final TodoService todoService;

  @GetMapping
  public List<TodoResponse> findAll(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) UUID userId) {
    return todoService.findAll(userId);
  }

  @GetMapping("{id}")
  public TodoResponse findById(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) UUID userId, @PathVariable UUID id) {
    return todoService.findById(userId, id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public TodoResponse create(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) UUID userId, @Valid @RequestBody CreateTodoRequest request) {
    return todoService.create(userId, request);
  }

  @PatchMapping("{id}")
  public TodoResponse update(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) UUID userId, @PathVariable UUID id, @Valid @RequestBody UpdateTodoRequest request) {
    return todoService.update(userId, id, request);
  }

  @DeleteMapping("{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) UUID userId, @PathVariable UUID id) {
    todoService.delete(userId, id);
  }
}
