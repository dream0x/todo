package com.app.domain.project;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.app.domain.project.dto.CreateProjectRequest;
import com.app.domain.project.dto.ProjectResponse;
import com.app.domain.project.dto.UpdateProjectRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectService {
  public static final String INBOX_NAME = "インボックス";

  private static final String NOT_FOUND_MESSAGE = "対象のプロジェクトが見つかりません。";
  private static final String DUPLICATE_MESSAGE = "同じ名前のプロジェクトが既に存在します。";
  private static final String INBOX_DELETE_MESSAGE = "インボックスは削除できません。";
  private static final String INBOX_UPDATE_MESSAGE = "インボックスの名前は変更できません。";

  private final ProjectRepository projectRepository;

  public List<ProjectResponse> findAll(UUID userId) {
    return projectRepository.findAll(userId).stream()
        .map(ProjectResponse::from)
        .toList();
  }

  public ProjectResponse create(UUID userId, CreateProjectRequest request) {
    validateNameAvailable(userId, request.name(), null);
    ProjectEntity project = new ProjectEntity(userId, request);
    projectRepository.create(project);
    return findById(userId, project.getId());
  }

  public ProjectResponse update(UUID userId, UUID id, UpdateProjectRequest request) {
    ProjectEntity project = findEntityById(userId, id);
    if (project.isInbox()) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, INBOX_UPDATE_MESSAGE);
    }
    validateNameAvailable(userId, request.name(), id);
    project.setName(request.name());
    if (projectRepository.update(project) == 0) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE);
    }
    return findById(userId, id);
  }

  public void delete(UUID userId, UUID id) {
    if (findEntityById(userId, id).isInbox()) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, INBOX_DELETE_MESSAGE);
    }
    if (projectRepository.deleteById(id, userId) == 0) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE);
    }
  }

  public void createInbox(UUID userId) {
    projectRepository.create(ProjectEntity.inbox(userId, INBOX_NAME));
  }

  private void validateNameAvailable(UUID userId, String name, UUID currentId) {
    projectRepository.findByName(name, userId)
        .filter(existing -> !existing.getId().equals(currentId))
        .ifPresent(existing -> {
          throw new ResponseStatusException(HttpStatus.CONFLICT, DUPLICATE_MESSAGE);
        });
  }

  private ProjectResponse findById(UUID userId, UUID id) {
    return ProjectResponse.from(findEntityById(userId, id));
  }

  private ProjectEntity findEntityById(UUID userId, UUID id) {
    return projectRepository.findById(id, userId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE));
  }
}
