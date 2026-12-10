package com.app.domain.project;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ProjectRepository {
  List<ProjectEntity> findAll(@Param("userId") UUID userId);

  Optional<ProjectEntity> findById(@Param("id") UUID id, @Param("userId") UUID userId);

  Optional<ProjectEntity> findByName(@Param("name") String name, @Param("userId") UUID userId);

  int create(ProjectEntity project);

  int update(ProjectEntity project);

  int deleteById(@Param("id") UUID id, @Param("userId") UUID userId);
}
