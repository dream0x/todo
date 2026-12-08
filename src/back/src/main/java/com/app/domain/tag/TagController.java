package com.app.domain.tag;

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

import com.app.domain.tag.dto.CreateTagRequest;
import com.app.domain.tag.dto.TagResponse;
import com.app.domain.tag.dto.UpdateTagRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("tags")
@RequiredArgsConstructor
public class TagController {
  private final TagService tagService;

  @GetMapping
  public List<TagResponse> findAll() {
    return tagService.findAll();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public TagResponse create(@Valid @RequestBody CreateTagRequest request) {
    return tagService.create(request);
  }

  @PatchMapping("{id}")
  public TagResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateTagRequest request) {
    return tagService.update(id, request);
  }

  @DeleteMapping("{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable UUID id) {
    tagService.delete(id);
  }
}
