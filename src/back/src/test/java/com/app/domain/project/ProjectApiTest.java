package com.app.domain.project;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import com.app.AbstractApiTest;

class ProjectApiTest extends AbstractApiTest {

  @Test
  void signupCreatesInboxThatCannotBeDeleted() throws Exception {
    String token = signupAndGetToken(uniqueEmail());
    String inboxId = inboxIdOf(token);

    mockMvc.perform(get("/projects").header(HttpHeaders.AUTHORIZATION, bearer(token)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].name").value("インボックス"))
        .andExpect(jsonPath("$[0].inbox").value(true));

    mockMvc.perform(delete("/projects/{id}", inboxId).header(HttpHeaders.AUTHORIZATION, bearer(token)))
        .andExpect(status().isForbidden());
  }

  @Test
  void inboxCannotBeRenamed() throws Exception {
    String token = signupAndGetToken(uniqueEmail());
    String inboxId = inboxIdOf(token);

    mockMvc.perform(patch("/projects/{id}", inboxId)
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"renamed\"}"))
        .andExpect(status().isForbidden());

    mockMvc.perform(get("/projects").header(HttpHeaders.AUTHORIZATION, bearer(token)))
        .andExpect(jsonPath("$[0].name").value("インボックス"));
  }

  @Test
  void deletingProjectAlsoDeletesItsTodos() throws Exception {
    String token = signupAndGetToken(uniqueEmail());
    String projectId = idOf(mockMvc.perform(post("/projects")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"work\"}"))
        .andExpect(status().isCreated())
        .andReturn());
    mockMvc.perform(post("/todos")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"task\",\"description\":\"desc\",\"dueDate\":null,\"tagIds\":[],\"projectId\":\"%s\"}".formatted(projectId)))
        .andExpect(status().isCreated());

    mockMvc.perform(delete("/projects/{id}", projectId).header(HttpHeaders.AUTHORIZATION, bearer(token)))
        .andExpect(status().isNoContent());

    mockMvc.perform(get("/todos").header(HttpHeaders.AUTHORIZATION, bearer(token)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isEmpty());
  }

  @Test
  void rejectsDuplicateNameAndOtherUsersProject() throws Exception {
    String ownerToken = signupAndGetToken(uniqueEmail());
    String otherToken = signupAndGetToken(uniqueEmail());
    String projectId = idOf(mockMvc.perform(post("/projects")
            .header(HttpHeaders.AUTHORIZATION, bearer(ownerToken))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"private\"}"))
        .andExpect(status().isCreated())
        .andReturn());

    mockMvc.perform(post("/projects")
            .header(HttpHeaders.AUTHORIZATION, bearer(ownerToken))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"private\"}"))
        .andExpect(status().isConflict());

    mockMvc.perform(get("/projects").header(HttpHeaders.AUTHORIZATION, bearer(otherToken)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(1));

    mockMvc.perform(post("/todos")
            .header(HttpHeaders.AUTHORIZATION, bearer(otherToken))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"borrowed\",\"description\":\"desc\",\"dueDate\":null,\"tagIds\":[],\"projectId\":\"%s\"}".formatted(projectId)))
        .andExpect(status().isNotFound());
  }
}
