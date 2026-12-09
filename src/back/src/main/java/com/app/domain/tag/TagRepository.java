package com.app.domain.tag;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TagRepository {
  List<TagEntity> findAll(@Param("userId") UUID userId);

  Optional<TagEntity> findById(@Param("id") UUID id, @Param("userId") UUID userId);

  Optional<TagEntity> findByName(@Param("name") String name, @Param("userId") UUID userId);

  int create(TagEntity tag);

  int update(TagEntity tag);

  int deleteById(@Param("id") UUID id, @Param("userId") UUID userId);
}
