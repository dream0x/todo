package com.app.domain.tag;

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

class TagApiTest extends AbstractApiTest {

  @Test
  void requiresAuthentication() throws Exception {
    mockMvc.perform(get("/tags"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void createsUpdatesAndDeletesOwnTag() throws Exception {
    String token = signupAndGetToken(uniqueEmail());
    String tagId = idOf(mockMvc.perform(post("/tags")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"home\"}"))
        .andExpect(status().isCreated())
        .andReturn());

    mockMvc.perform(patch("/tags/{id}", tagId)
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"office\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("office"));

    mockMvc.perform(delete("/tags/{id}", tagId).header(HttpHeaders.AUTHORIZATION, bearer(token)))
        .andExpect(status().isNoContent());

    mockMvc.perform(get("/tags").header(HttpHeaders.AUTHORIZATION, bearer(token)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isEmpty());
  }

  @Test
  void rejectsDuplicateNameForSameUser() throws Exception {
    String token = signupAndGetToken(uniqueEmail());
    createTag(token, "dup");

    mockMvc.perform(post("/tags")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"dup\"}"))
        .andExpect(status().isConflict());
  }

  @Test
  void allowsSameNameForDifferentUsers() throws Exception {
    createTag(signupAndGetToken(uniqueEmail()), "shared");
    createTag(signupAndGetToken(uniqueEmail()), "shared");
  }

  @Test
  void rejectsRenamingToOwnExistingName() throws Exception {
    String token = signupAndGetToken(uniqueEmail());
    createTag(token, "first");
    String secondId = createTag(token, "second");

    mockMvc.perform(patch("/tags/{id}", secondId)
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"first\"}"))
        .andExpect(status().isConflict());
  }

  @Test
  void otherUserCannotUpdateOrDeleteTag() throws Exception {
    String ownerToken = signupAndGetToken(uniqueEmail());
    String otherToken = signupAndGetToken(uniqueEmail());
    String tagId = createTag(ownerToken, "mine");

    mockMvc.perform(patch("/tags/{id}", tagId)
            .header(HttpHeaders.AUTHORIZATION, bearer(otherToken))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"stolen\"}"))
        .andExpect(status().isNotFound());
    mockMvc.perform(delete("/tags/{id}", tagId).header(HttpHeaders.AUTHORIZATION, bearer(otherToken)))
        .andExpect(status().isNotFound());

    mockMvc.perform(get("/tags").header(HttpHeaders.AUTHORIZATION, bearer(ownerToken)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].name").value("mine"));
  }

  private String createTag(String token, String name) throws Exception {
    return idOf(mockMvc.perform(post("/tags")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"%s\"}".formatted(name)))
        .andExpect(status().isCreated())
        .andReturn());
  }
}
