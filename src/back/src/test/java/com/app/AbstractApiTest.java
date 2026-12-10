package com.app;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public abstract class AbstractApiTest {
  protected static final String PASSWORD = "password123";

  @Autowired
  protected MockMvc mockMvc;

  protected static String uniqueEmail() {
    return "user-" + UUID.randomUUID() + "@example.com";
  }

  protected static String credentials(String email, String password) {
    return "{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password);
  }

  protected static String bearer(String token) {
    return "Bearer " + token;
  }

  protected String signupAndGetToken(String email) throws Exception {
    MvcResult result = mockMvc.perform(post("/auth/signup")
        .contentType(MediaType.APPLICATION_JSON)
        .content(credentials(email, PASSWORD)))
        .andExpect(status().isCreated())
        .andReturn();
    return JsonPath.read(content(result), "$.token");
  }

  protected static String content(MvcResult result) throws Exception {
    return result.getResponse().getContentAsString();
  }

  protected static String idOf(MvcResult result) throws Exception {
    return JsonPath.read(content(result), "$.id");
  }

  protected String inboxIdOf(String token) throws Exception {
    MvcResult result = mockMvc.perform(get("/projects").header(HttpHeaders.AUTHORIZATION, bearer(token)))
        .andExpect(status().isOk())
        .andReturn();
    List<String> inboxIds = JsonPath.read(content(result), "$[?(@.inbox == true)].id");
    return inboxIds.get(0);
  }
}
