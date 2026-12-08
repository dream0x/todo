package com.app.domain.tag;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TagRepository {
  List<TagEntity> findAll();

  Optional<TagEntity> findById(UUID id);

  Optional<TagEntity> findByName(String name);

  int create(TagEntity tag);

  int update(TagEntity tag);

  int deleteById(UUID id);
}
