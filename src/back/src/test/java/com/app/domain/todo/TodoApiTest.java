package com.app.domain.todo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import com.app.AbstractApiTest;

class TodoApiTest extends AbstractApiTest {

  @Test
  void requiresAuthentication() throws Exception {
    mockMvc.perform(get("/todos"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void createsUpdatesAndDeletesOwnTodo() throws Exception {
    String token = signupAndGetToken(uniqueEmail());
    String tagId = createTag(token, "work");
    String projectId = inboxIdOf(token);

    MvcResult created = mockMvc.perform(post("/todos")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content(createBody("report", "2030-01-01", "[\"%s\"]".formatted(tagId), projectId)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.tags[0].id").value(tagId))
        .andReturn();
    String todoId = idOf(created);

    mockMvc.perform(get("/todos/{id}", todoId).header(HttpHeaders.AUTHORIZATION, bearer(token)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("report"));

    mockMvc.perform(patch("/todos/{id}", todoId)
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content(updateBody("report done", true, 0, projectId)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.completed").value(true))
        .andExpect(jsonPath("$.version").value(1));

    // 更新後の version は 1 なので、古い version 0 での更新は競合になる
    mockMvc.perform(patch("/todos/{id}", todoId)
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content(updateBody("stale", false, 0, projectId)))
        .andExpect(status().isConflict());

    mockMvc.perform(delete("/todos/{id}", todoId).header(HttpHeaders.AUTHORIZATION, bearer(token)))
        .andExpect(status().isNoContent());

    mockMvc.perform(get("/todos/{id}", todoId).header(HttpHeaders.AUTHORIZATION, bearer(token)))
        .andExpect(status().isNotFound());
  }

  @Test
  void rejectsBlankName() throws Exception {
    String token = signupAndGetToken(uniqueEmail());

    mockMvc.perform(post("/todos")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content(createBody(" ", null, "[]", inboxIdOf(token))))
        .andExpect(status().isBadRequest());
  }

  @Test
  void otherUserCannotSeeOrModifyTodoOrUseTag() throws Exception {
    String ownerToken = signupAndGetToken(uniqueEmail());
    String otherToken = signupAndGetToken(uniqueEmail());
    String tagId = createTag(ownerToken, "private");
    String ownerProjectId = inboxIdOf(ownerToken);
    String todoId = idOf(mockMvc.perform(post("/todos")
            .header(HttpHeaders.AUTHORIZATION, bearer(ownerToken))
            .contentType(MediaType.APPLICATION_JSON)
            .content(createBody("secret", null, "[\"%s\"]".formatted(tagId), ownerProjectId)))
        .andReturn());

    mockMvc.perform(get("/todos").header(HttpHeaders.AUTHORIZATION, bearer(otherToken)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isEmpty());
    mockMvc.perform(get("/todos/{id}", todoId).header(HttpHeaders.AUTHORIZATION, bearer(otherToken)))
        .andExpect(status().isNotFound());
    mockMvc.perform(patch("/todos/{id}", todoId)
            .header(HttpHeaders.AUTHORIZATION, bearer(otherToken))
            .contentType(MediaType.APPLICATION_JSON)
            .content(updateBody("hacked", true, 0, ownerProjectId)))
        .andExpect(status().isNotFound());
    mockMvc.perform(delete("/todos/{id}", todoId).header(HttpHeaders.AUTHORIZATION, bearer(otherToken)))
        .andExpect(status().isNotFound());
    mockMvc.perform(post("/todos")
            .header(HttpHeaders.AUTHORIZATION, bearer(otherToken))
            .contentType(MediaType.APPLICATION_JSON)
            .content(createBody("borrowed", null, "[\"%s\"]".formatted(tagId), inboxIdOf(otherToken))))
        .andExpect(status().isNotFound());

    mockMvc.perform(get("/todos/{id}", todoId).header(HttpHeaders.AUTHORIZATION, bearer(ownerToken)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("secret"));
  }

  private String createTag(String token, String name) throws Exception {
    return idOf(mockMvc.perform(post("/tags")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"%s\"}".formatted(name)))
        .andExpect(status().isCreated())
        .andReturn());
  }

  private static String createBody(String name, String dueDate, String tagIds, String projectId) {
    String due = dueDate == null ? "null" : "\"" + dueDate + "\"";
    return "{\"name\":\"%s\",\"description\":\"desc\",\"dueDate\":%s,\"tagIds\":%s,\"projectId\":\"%s\"}"
        .formatted(name, due, tagIds, projectId);
  }

  private static String updateBody(String name, boolean completed, int version, String projectId) {
    return "{\"name\":\"%s\",\"description\":\"desc\",\"completed\":%s,\"version\":%d,\"dueDate\":null,\"tagIds\":[],\"projectId\":\"%s\"}"
        .formatted(name, completed, version, projectId);
  }
}
