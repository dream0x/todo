package com.app.domain.todo;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TodoRepository {
  List<TodoEntity> findAll();

  Optional<TodoEntity> findById(UUID id);

  int create(TodoEntity todo);

  int update(TodoEntity todo);

  int deleteById(UUID id);
}
