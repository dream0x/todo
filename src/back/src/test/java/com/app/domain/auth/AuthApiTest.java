package com.app.domain.auth;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import com.app.AbstractApiTest;
import com.jayway.jsonpath.JsonPath;

class AuthApiTest extends AbstractApiTest {
  private static final String ICON_IMAGE = "data:image/png;base64,iVBORw0KGgo=";

  @Test
  void signupStoresOptionalNameAndIconImage() throws Exception {
    String body = "{\"email\":\"%s\",\"password\":\"%s\",\"name\":\"  太郎  \",\"iconImage\":\"%s\"}"
        .formatted(uniqueEmail(), PASSWORD, ICON_IMAGE);

    mockMvc.perform(post("/auth/signup")
            .contentType(MediaType.APPLICATION_JSON)
            .content(body))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.user.name").value("太郎"))
        .andExpect(jsonPath("$.user.iconImage").value(ICON_IMAGE));
  }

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

  @Test
  void updateProfileIsReflectedInMe() throws Exception {
    String token = signupAndGetToken(uniqueEmail());

    mockMvc.perform(patch("/auth/me/profile")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"次郎\",\"iconImage\":\"%s\"}".formatted(ICON_IMAGE)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("次郎"));

    mockMvc.perform(get("/auth/me").header(HttpHeaders.AUTHORIZATION, bearer(token)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("次郎"))
        .andExpect(jsonPath("$.iconImage").value(ICON_IMAGE));

    mockMvc.perform(patch("/auth/me/profile")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"iconImage\":\"https://example.com/icon.png\"}"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void updateEmailRequiresCurrentPasswordAndUniqueEmail() throws Exception {
    String email = uniqueEmail();
    String token = signupAndGetToken(email);
    String newEmail = uniqueEmail();

    mockMvc.perform(patch("/auth/me/email")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"%s\",\"currentPassword\":\"wrong-password\"}".formatted(newEmail)))
        .andExpect(status().isBadRequest());

    mockMvc.perform(patch("/auth/me/email")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"%s\",\"currentPassword\":\"%s\"}".formatted(email, PASSWORD)))
        .andExpect(status().isOk());

    mockMvc.perform(patch("/auth/me/email")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"%s\",\"currentPassword\":\"%s\"}".formatted(newEmail, PASSWORD)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.email").value(newEmail));

    String takenEmail = uniqueEmail();
    signupAndGetToken(takenEmail);
    mockMvc.perform(patch("/auth/me/email")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"email\":\"%s\",\"currentPassword\":\"%s\"}".formatted(takenEmail, PASSWORD)))
        .andExpect(status().isConflict());

    mockMvc.perform(post("/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(credentials(newEmail, PASSWORD)))
        .andExpect(status().isOk());
  }

  @Test
  void updatePasswordChangesLoginCredentials() throws Exception {
    String email = uniqueEmail();
    String token = signupAndGetToken(email);
    String newPassword = "new-password-456";

    mockMvc.perform(patch("/auth/me/password")
            .header(HttpHeaders.AUTHORIZATION, bearer(token))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"currentPassword\":\"%s\",\"newPassword\":\"%s\"}".formatted(PASSWORD, newPassword)))
        .andExpect(status().isNoContent());

    mockMvc.perform(post("/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(credentials(email, PASSWORD)))
        .andExpect(status().isUnauthorized());

    mockMvc.perform(post("/auth/login")
            .contentType(MediaType.APPLICATION_JSON)
            .content(credentials(email, newPassword)))
        .andExpect(status().isOk());
  }

  @Test
  void profileEndpointsRequireAuthentication() throws Exception {
    mockMvc.perform(patch("/auth/me/profile")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"次郎\"}"))
        .andExpect(status().isUnauthorized());
  }
}
