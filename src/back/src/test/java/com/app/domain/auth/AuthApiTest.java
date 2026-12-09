package com.app.domain.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import com.app.AbstractApiTest;
import com.jayway.jsonpath.JsonPath;

class AuthApiTest extends AbstractApiTest {

  @Test
  void signupNormalizesEmailAndReturnsToken() throws Exception {
    String email = uniqueEmail();

    mockMvc.perform(post("/auth/signup")
            .contentType(MediaType.APPLICATION_JSON)
            .content(credentials("  " + email.toUpperCase() + " ", PASSWORD)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.token").isNotEmpty())
        .andExpect(jsonPath("$.user.email").value(email));
  }

  @Test
  void signupRejectsDuplicateEmailCaseInsensitively() throws Exception {
    String email = uniqueEmail();
    signupAndGetToken(email);

    mockMvc.perform(post("/auth/signup")
            .contentType(MediaType.APPLICATION_JSON)
            .content(credentials(email.toUpperCase(), PASSWORD)))
        .andExpect(status().isConflict());
  }

  @Test
  void signupRejectsInvalidEmailAndShortPassword() throws Exception {
    mockMvc.perform(post("/auth/signup")
            .contentType(MediaType.APPLICATION_JSON)
            .content(credentials("not-an-email", PASSWORD)))
        .andExpect(status().isBadRequest());

    mockMvc.perform(post("/auth/signup")
            .contentType(MediaType.APPLICATION_JSON)
            .content(credentials(uniqueEmail(), "short")))
        .andExpect(status().isBadRequest());
  }

  @Test
  void signupRejectsPasswordOver72Bytes() throws Exception {
    // 25文字でも UTF-8 で75バイトになり、bcrypt の上限(72バイト)を超える
    mockMvc.perform(post("/auth/signup")
            .contentType(MediaType.APPLICATION_JSON)
            .content(credentials(uniqueEmail(), "あ".repeat(25))))
        .andExpect(status().isBadRequest());
  }

  @Test
  void loginReturnsTokenThatAuthenticatesMe() throws Exception {
    String email = uniqueEmail();
    signupAndGetToken(email);

    String token = JsonPath.read(mockMvc.perform(post("/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(credentials(email, PASSWORD)))
        .andExpect(status().isOk())
        .andReturn().getResponse().getContentAsString(), "$.token");

    mockMvc.perform(get("/auth/me").header(HttpHeaders.AUTHORIZATION, bearer(token)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value(email));
  }

  @Test
  void loginRejectsWrongPasswordAndUnknownEmailWithSameStatus() throws Exception {
    String email = uniqueEmail();
    signupAndGetToken(email);

    mockMvc.perform(post("/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(credentials(email, "wrong-password")))
        .andExpect(status().isUnauthorized());

    mockMvc.perform(post("/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(credentials(uniqueEmail(), PASSWORD)))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void meRequiresValidBearerToken() throws Exception {
    String token = signupAndGetToken(uniqueEmail());

    mockMvc.perform(get("/auth/me"))
        .andExpect(status().isUnauthorized());

    mockMvc.perform(get("/auth/me").header(HttpHeaders.AUTHORIZATION, bearer(token + "x")))
        .andExpect(status().isUnauthorized());
  }
}
