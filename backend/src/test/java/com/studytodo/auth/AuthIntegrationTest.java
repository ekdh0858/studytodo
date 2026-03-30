package com.studytodo.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.studytodo.auth.dto.LoginRequest;
import com.studytodo.auth.dto.SignupRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @TestConfiguration
    static class TestControllerConfig {

        @Bean
        public TestEndpointController testEndpointController() {
            return new TestEndpointController();
        }
    }

    @RestController
    @RequestMapping("/api/test")
    static class TestEndpointController {

        @GetMapping
        public String test() {
            return "ok";
        }
    }

    private SignupRequest createSignupRequest(String username, String email, String password) throws Exception {
        // Use reflection-free approach with JSON
        return null; // not used directly
    }

    private String signupAndGetToken(String username, String email, String password) throws Exception {
        String body = objectMapper.writeValueAsString(
                new TestSignupRequest(username, email, password));

        MvcResult result = mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        return objectMapper.readTree(response).path("data").path("accessToken").asText();
    }

    record TestSignupRequest(String username, String email, String password) {}
    record TestLoginRequest(String email, String password) {}

    @Test
    @DisplayName("회원가입 성공 테스트")
    void signup_success() throws Exception {
        String body = objectMapper.writeValueAsString(
                new TestSignupRequest("testuser", "test@example.com", "password123"));

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.data.username").value("testuser"));
    }

    @Test
    @DisplayName("중복 이메일 회원가입 실패 테스트")
    void signup_duplicateEmail_fail() throws Exception {
        String body = objectMapper.writeValueAsString(
                new TestSignupRequest("testuser", "test@example.com", "password123"));

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        String duplicateBody = objectMapper.writeValueAsString(
                new TestSignupRequest("otheruser", "test@example.com", "password456"));

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(duplicateBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("이미 존재하는 사용자입니다."));
    }

    @Test
    @DisplayName("로그인 성공 → accessToken 반환 확인")
    void login_success_returnsAccessToken() throws Exception {
        String signupBody = objectMapper.writeValueAsString(
                new TestSignupRequest("testuser", "test@example.com", "password123"));

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signupBody))
                .andExpect(status().isOk());

        String loginBody = objectMapper.writeValueAsString(
                new TestLoginRequest("test@example.com", "password123"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.username").value("testuser"));
    }

    @Test
    @DisplayName("잘못된 비밀번호 로그인 실패 테스트")
    void login_wrongPassword_fail() throws Exception {
        String signupBody = objectMapper.writeValueAsString(
                new TestSignupRequest("testuser", "test@example.com", "password123"));

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signupBody))
                .andExpect(status().isOk());

        String loginBody = objectMapper.writeValueAsString(
                new TestLoginRequest("test@example.com", "wrongpassword"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("이메일 또는 비밀번호가 올바르지 않습니다."));
    }

    @Test
    @DisplayName("토큰 없이 보호된 엔드포인트 접근 → 401")
    void accessProtectedEndpoint_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/test"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("유효한 토큰으로 보호된 엔드포인트 접근 성공")
    void accessProtectedEndpoint_withValidToken_success() throws Exception {
        String signupBody = objectMapper.writeValueAsString(
                new TestSignupRequest("testuser", "test@example.com", "password123"));

        MvcResult signupResult = mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(signupBody))
                .andExpect(status().isOk())
                .andReturn();

        String signupResponse = signupResult.getResponse().getContentAsString();
        String accessToken = objectMapper.readTree(signupResponse)
                .path("data").path("accessToken").asText();

        mockMvc.perform(get("/api/test")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk());
    }
}
