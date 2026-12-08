package com.app.domain.todo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TodoRepository {
  List<TodoEntity> findAll();

  Optional<TodoEntity> findById(UUID id);

  int create(TodoEntity todo);

  int update(TodoEntity todo);

  int deleteTagsByTodoId(@Param("todoId") UUID todoId);

  int addTags(@Param("todoId") UUID todoId, @Param("tagIds") List<UUID> tagIds);

  int deleteById(UUID id);
}
