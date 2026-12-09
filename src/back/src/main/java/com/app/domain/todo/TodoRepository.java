package com.app.domain.todo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TodoRepository {
  List<TodoEntity> findAll(@Param("userId") UUID userId);

  Optional<TodoEntity> findById(@Param("id") UUID id, @Param("userId") UUID userId);

  int create(TodoEntity todo);

  int update(TodoEntity todo);

  int deleteTagsByTodoId(@Param("todoId") UUID todoId);

  int addTags(@Param("todoId") UUID todoId, @Param("tagIds") List<UUID> tagIds);

  int deleteById(@Param("id") UUID id, @Param("userId") UUID userId);
}
