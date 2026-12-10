package com.app.config;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.app.domain.auth.AuthService;
import com.app.domain.auth.dto.SignupRequest;
import com.app.domain.project.ProjectService;
import com.app.domain.project.dto.CreateProjectRequest;
import com.app.domain.project.dto.ProjectResponse;
import com.app.domain.tag.TagService;
import com.app.domain.tag.dto.CreateTagRequest;
import com.app.domain.todo.TodoService;
import com.app.domain.todo.dto.CreateTodoRequest;
import com.app.domain.todo.dto.TodoResponse;
import com.app.domain.todo.dto.UpdateTodoRequest;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.seed", name = "enabled", havingValue = "true")
public class DevDataSeeder implements ApplicationRunner {
  private static final String PASSWORD = "password";

  private final AuthService authService;
  private final ProjectService projectService;
  private final TagService tagService;
  private final TodoService todoService;

  @Override
  public void run(ApplicationArguments args) {
    seedTaro();
    seedJiro();
  }

  private void seedTaro() {
    UUID userId = signup("taro@gmail.com");
    UUID inbox = inboxId(userId);
    UUID work = createProject(userId, "仕事");
    UUID personal = createProject(userId, "プライベート");
    UUID important = createTag(userId, "重要");
    UUID urgent = createTag(userId, "急ぎ");
    UUID shopping = createTag(userId, "買い物");

    addTodo(userId, inbox, "牛乳を買う", LocalDate.now(), List.of(shopping), false);
    addTodo(userId, inbox, "郵便局に行く", null, List.of(), true);
    addTodo(userId, work, "企画書のレビュー", LocalDate.now(), List.of(important, urgent), false);
    addTodo(userId, work, "週次レポートを提出", LocalDate.now().minusDays(1), List.of(important), false);
    addTodo(userId, work, "会議の議事録を共有", LocalDate.now().plusDays(3), List.of(), false);
    addTodo(userId, personal, "週末の映画を予約", LocalDate.now().plusDays(5), List.of(), false);
    addTodo(userId, personal, "ジムに行く", LocalDate.now().minusDays(1), List.of(), true);
  }

  private void seedJiro() {
    UUID userId = signup("jiro@gmail.com");
    UUID inbox = inboxId(userId);
    UUID work = createProject(userId, "仕事");
    UUID important = createTag(userId, "重要");

    addTodo(userId, inbox, "本を返却する", LocalDate.now().plusDays(7), List.of(), false);
    addTodo(userId, inbox, "請求書を送付する", LocalDate.now(), List.of(), false);
    addTodo(userId, work, "経費精算を申請", LocalDate.now().plusDays(2), List.of(important), false);
    addTodo(userId, work, "契約書の内容を確認", LocalDate.now().minusDays(2), List.of(important), false);
    addTodo(userId, work, "来期の予算を作成", LocalDate.now().plusDays(45), List.of(), false);
    addTodo(userId, work, "新人向け資料を作成", null, List.of(), false);
    addTodo(userId, work, "見積もりを確認", null, List.of(), true);
  }

  private UUID signup(String email) {
    return authService.signup(new SignupRequest(email, PASSWORD)).user().id();
  }

  private UUID inboxId(UUID userId) {
    return projectService.findAll(userId).stream()
        .filter(ProjectResponse::inbox)
        .findFirst()
        .orElseThrow()
        .id();
  }

  private UUID createProject(UUID userId, String name) {
    return projectService.create(userId, new CreateProjectRequest(name)).id();
  }

  private UUID createTag(UUID userId, String name) {
    return tagService.create(userId, new CreateTagRequest(name)).id();
  }

  private void addTodo(UUID userId, UUID projectId, String name, LocalDate dueDate, List<UUID> tagIds,
      boolean completed) {
    TodoResponse todo = todoService.create(userId,
        new CreateTodoRequest(name, "", dueDate, tagIds, projectId));
    if (completed) {
      todoService.update(userId, todo.id(),
          new UpdateTodoRequest(name, "", true, todo.version(), dueDate, tagIds, projectId));
    }
  }
}
