package com.app.domain.user;

import java.util.Optional;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserRepository {
  Optional<UserEntity> findById(UUID id);

  Optional<UserEntity> findByEmail(String email);

  int create(UserEntity user);

  int update(UserEntity user);
}
