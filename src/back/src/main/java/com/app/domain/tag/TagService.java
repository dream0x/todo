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
  private static final String NOT_FOUND_MESSAGE = "対象のタグが見つかりません。";
  private static final String DUPLICATE_MESSAGE = "同じ名前のタグが既に存在します。";

  private final TagRepository tagRepository;

  public List<TagResponse> findAll(UUID userId) {
    return tagRepository.findAll(userId).stream()
        .map(TagResponse::from)
        .toList();
  }

  public TagResponse create(UUID userId, CreateTagRequest request) {
    if (tagRepository.findByName(request.name(), userId).isPresent()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, DUPLICATE_MESSAGE);
    }
    TagEntity tag = new TagEntity(userId, request);
    tagRepository.create(tag);
    return findById(userId, tag.getId());
  }

  public TagResponse update(UUID userId, UUID id, UpdateTagRequest request) {
    TagEntity tag = findEntityById(userId, id);
    tagRepository.findByName(request.name(), userId)
        .filter(existing -> !existing.getId().equals(id))
        .ifPresent(existing -> {
          throw new ResponseStatusException(HttpStatus.CONFLICT, DUPLICATE_MESSAGE);
        });
    tag.setName(request.name());
    if (tagRepository.update(tag) == 0) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE);
    }
    return findById(userId, id);
  }

  public void delete(UUID userId, UUID id) {
    if (tagRepository.deleteById(id, userId) == 0) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE);
    }
  }

  private TagResponse findById(UUID userId, UUID id) {
    return TagResponse.from(findEntityById(userId, id));
  }

  private TagEntity findEntityById(UUID userId, UUID id) {
    return tagRepository.findById(id, userId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE));
  }
}
