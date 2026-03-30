package com.studytodo.todo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class TodoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    record TestSignupRequest(String username, String email, String password) {}
    record TestCategoryRequest(String name, String color) {}

    private String userToken;
    private String otherUserToken;
    private String categoryId;
    private final String today = LocalDate.now().toString();

    @BeforeEach
    void setUp() throws Exception {
        userToken = signupAndGetToken("user1", "user1@example.com", "password123");
        otherUserToken = signupAndGetToken("user2", "user2@example.com", "password456");

        // user1의 카테고리 생성
        String catBody = objectMapper.writeValueAsString(new TestCategoryRequest("공부", "#3B82F6"));
        MvcResult catResult = mockMvc.perform(post("/api/categories")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(catBody))
                .andExpect(status().isOk())
                .andReturn();
        categoryId = objectMapper.readTree(catResult.getResponse().getContentAsString())
                .path("data").path("id").asText();
    }

    private String signupAndGetToken(String username, String email, String password) throws Exception {
        String body = objectMapper.writeValueAsString(new TestSignupRequest(username, email, password));
        MvcResult result = mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();
    }

    @Test
    @DisplayName("할일 생성 성공 (카테고리 없이)")
    void createTodo_withoutCategory_success() throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("title", "운동하기", "dueDate", today));

        mockMvc.perform(post("/api/todos")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("운동하기"))
                .andExpect(jsonPath("$.data.isCompleted").value(false))
                .andExpect(jsonPath("$.data.categoryId").doesNotExist());
    }

    @Test
    @DisplayName("할일 생성 성공 (카테고리 포함)")
    void createTodo_withCategory_success() throws Exception {
        String body = objectMapper.writeValueAsString(
                Map.of("title", "자바 공부", "categoryId", categoryId, "dueDate", today));

        mockMvc.perform(post("/api/todos")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("자바 공부"))
                .andExpect(jsonPath("$.data.categoryId").value(categoryId))
                .andExpect(jsonPath("$.data.categoryName").value("공부"))
                .andExpect(jsonPath("$.data.categoryColor").value("#3B82F6"));
    }

    @Test
    @DisplayName("날짜별 할일 목록 조회")
    void getTodosByDate_success() throws Exception {
        // 오늘 날짜로 할일 2개 생성
        mockMvc.perform(post("/api/todos")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("title", "할일1", "dueDate", today))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/todos")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("title", "할일2", "dueDate", today))))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/todos")
                        .header("Authorization", "Bearer " + userToken)
                        .param("date", today))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    @DisplayName("할일 완료 처리")
    void completeTodo_success() throws Exception {
        // 할일 생성
        String createBody = objectMapper.writeValueAsString(
                Map.of("title", "완료할 할일", "dueDate", today));
        MvcResult createResult = mockMvc.perform(post("/api/todos")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn();

        String todoId = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .path("data").path("id").asText();

        // 완료 처리
        mockMvc.perform(patch("/api/todos/" + todoId + "/complete")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("completed", true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.isCompleted").value(true))
                .andExpect(jsonPath("$.data.completedAt").isNotEmpty());
    }

    @Test
    @DisplayName("진행률 조회 (percent 검증)")
    void getProgress_success() throws Exception {
        // 할일 5개 생성 (카테고리 포함 3개, 없이 2개)
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/todos")
                            .header("Authorization", "Bearer " + userToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    Map.of("title", "공부 할일" + i, "categoryId", categoryId, "dueDate", today))))
                    .andExpect(status().isCreated());
        }
        for (int i = 0; i < 2; i++) {
            mockMvc.perform(post("/api/todos")
                            .header("Authorization", "Bearer " + userToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    Map.of("title", "기타 할일" + i, "dueDate", today))))
                    .andExpect(status().isCreated());
        }

        // 할일 목록 조회 후 2개 완료 처리
        MvcResult listResult = mockMvc.perform(get("/api/todos")
                        .header("Authorization", "Bearer " + userToken)
                        .param("date", today))
                .andExpect(status().isOk())
                .andReturn();

        var dataNode = objectMapper.readTree(listResult.getResponse().getContentAsString()).path("data");
        for (int i = 0; i < 2; i++) {
            String todoId = dataNode.get(i).path("id").asText();
            mockMvc.perform(patch("/api/todos/" + todoId + "/complete")
                            .header("Authorization", "Bearer " + userToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of("completed", true))))
                    .andExpect(status().isOk());
        }

        // 진행률 조회: total=5, completed=2, percent=40.0
        mockMvc.perform(get("/api/todos/progress")
                        .header("Authorization", "Bearer " + userToken)
                        .param("date", today))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.total").value(5))
                .andExpect(jsonPath("$.data.completed").value(2))
                .andExpect(jsonPath("$.data.percent").value(40.0))
                .andExpect(jsonPath("$.data.byCategory").isArray());
    }

    @Test
    @DisplayName("타인 할일 삭제 시도 → 403")
    void deleteTodo_otherUser_forbidden() throws Exception {
        // user1이 할일 생성
        String createBody = objectMapper.writeValueAsString(
                Map.of("title", "user1의 할일", "dueDate", today));
        MvcResult createResult = mockMvc.perform(post("/api/todos")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBody))
                .andExpect(status().isCreated())
                .andReturn();

        String todoId = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .path("data").path("id").asText();

        // user2가 user1의 할일 삭제 시도
        mockMvc.perform(delete("/api/todos/" + todoId)
                        .header("Authorization", "Bearer " + otherUserToken))
                .andExpect(status().isForbidden());
    }
}
