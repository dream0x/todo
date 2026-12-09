package com.app.domain.tag;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.app.domain.tag.dto.CreateTagRequest;
import com.app.domain.tag.dto.TagResponse;
import com.app.domain.tag.dto.UpdateTagRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class TagService {
  private final TagRepository tagRepository;

  public List<TagResponse> findAll(UUID userId) {
    return tagRepository.findAll(userId).stream()
        .map(TagResponse::from)
        .toList();
  }

  public TagResponse create(UUID userId, CreateTagRequest request) {
    if (tagRepository.findByName(request.name(), userId).isPresent()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "同じ名前のタグが既に存在します。");
    }
    TagEntity createTag = new TagEntity(userId, request);
    tagRepository.create(createTag);
    return findById(userId, createTag.getId());
  }

  public TagResponse update(UUID userId, UUID id, UpdateTagRequest request) {
    TagEntity findTag = findEntityById(userId, id);
    tagRepository.findByName(request.name(), userId)
        .filter(existing -> !existing.getId().equals(findTag.getId()))
        .ifPresent(existing -> {
          throw new ResponseStatusException(HttpStatus.CONFLICT, "同じ名前のタグが既に存在します。");
        });
    findTag.setName(request.name());
    if (tagRepository.update(findTag) == 0) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "対象のタグが見つかりません。");
    }
    return findById(userId, id);
  }

  public void delete(UUID userId, UUID id) {
    if (tagRepository.deleteById(id, userId) == 0) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "対象のタグが見つかりません。");
    }
  }

  private TagResponse findById(UUID userId, UUID id) {
    return TagResponse.from(findEntityById(userId, id));
  }

  private TagEntity findEntityById(UUID userId, UUID id) {
    return tagRepository.findById(id, userId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "対象のタグが見つかりません。"));
  }
}
