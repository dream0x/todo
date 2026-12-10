package com.app.domain.project;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.app.domain.auth.AuthInterceptor;
import com.app.domain.project.dto.CreateProjectRequest;
import com.app.domain.project.dto.ProjectResponse;
import com.app.domain.project.dto.UpdateProjectRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("projects")
@RequiredArgsConstructor
public class ProjectController {
  private final ProjectService projectService;

  @GetMapping
  public List<ProjectResponse> findAll(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) UUID userId) {
    return projectService.findAll(userId);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public ProjectResponse create(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) UUID userId, @Valid @RequestBody CreateProjectRequest request) {
    return projectService.create(userId, request);
  }

  @PatchMapping("{id}")
  public ProjectResponse update(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) UUID userId, @PathVariable UUID id, @Valid @RequestBody UpdateProjectRequest request) {
    return projectService.update(userId, id, request);
  }

  @DeleteMapping("{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@RequestAttribute(AuthInterceptor.USER_ID_ATTRIBUTE) UUID userId, @PathVariable UUID id) {
    projectService.delete(userId, id);
  }
}
