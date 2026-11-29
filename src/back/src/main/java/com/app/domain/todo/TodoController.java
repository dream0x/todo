package com.app.domain.todo;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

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
  public List<TodoResponse> findAll() {
    return todoService.findAll();
  }

  @GetMapping("{id}")
  public TodoResponse findById(@PathVariable UUID id) {
    return todoService.findById(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public TodoResponse create(@Valid @RequestBody CreateTodoRequest request) {
    return todoService.create(request);
  }

  @PatchMapping("{id}")
  public TodoResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateTodoRequest request) {
    return todoService.update(id, request);
  }

  @DeleteMapping("{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable UUID id) {
    todoService.delete(id);
  }
}
