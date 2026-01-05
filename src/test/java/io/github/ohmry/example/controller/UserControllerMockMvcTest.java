package io.github.ohmry.example.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.ohmry.example.data.UserCreateRequest;
import io.github.ohmry.example.data.UserUpdateRequest;
import io.github.ohmry.example.domain.User;
import io.github.ohmry.example.entity.UserEntity;
import io.github.ohmry.example.exception.PasswordPolicyViolationException;
import io.github.ohmry.example.exception.UserNotFoundException;
import io.github.ohmry.example.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@DisplayName("UserController MockMvc 테스트")
class UserControllerMockMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    private User testUser;
    private String testUserId;
    private String testUserName;
    private String testUserEmail;

    @BeforeEach
    void setUp() {
        testUserId = "test-user-id";
        testUserName = "홍길동";
        testUserEmail = "test@example.com";
        UserEntity testEntity = new UserEntity(testUserId, testUserName, testUserEmail, "encoded-password");
        testUser = User.from(testEntity);
    }

    @Test
    @DisplayName("POST /user - 사용자 생성 성공 (HTTP 200)")
    void createUser_Success() throws Exception {
        // given
        UserCreateRequest request = new UserCreateRequest(
                testUserEmail,
                testUserName,
                "Password123!"
        );
        when(userService.createUser(any(UserCreateRequest.class))).thenReturn(testUser);

        // when & then
        mockMvc.perform(post("/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("0000"))
                .andExpect(jsonPath("$.message").value("success"))
                .andExpect(jsonPath("$.data.id").value(testUserId))
                .andExpect(jsonPath("$.data.name").value(testUserName))
                .andExpect(jsonPath("$.data.email").value(testUserEmail));

        verify(userService, times(1)).createUser(any(UserCreateRequest.class));
    }

    @Test
    @DisplayName("GET /user/{id} - 사용자 조회 성공 (HTTP 200)")
    void selectUserById_Success() throws Exception {
        // given
        when(userService.selectUserById(testUserId)).thenReturn(testUser);

        // when & then
        mockMvc.perform(get("/user/{id}", testUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("0000"))
                .andExpect(jsonPath("$.message").value("success"))
                .andExpect(jsonPath("$.data.id").value(testUserId))
                .andExpect(jsonPath("$.data.name").value(testUserName))
                .andExpect(jsonPath("$.data.email").value(testUserEmail));

        verify(userService, times(1)).selectUserById(testUserId);
    }

    @Test
    @DisplayName("PUT /user - 사용자 정보 수정 성공 (HTTP 200)")
    void updateUser_Success() throws Exception {
        // given
        String newName = "김철수";
        UserUpdateRequest request = new UserUpdateRequest(
                testUserId,
                newName,
                null
        );
        UserEntity updatedEntity = new UserEntity(testUserId, newName, testUserEmail, "encoded-password");
        User updatedUser = User.from(updatedEntity);
        when(userService.updateUserById(any(UserUpdateRequest.class))).thenReturn(updatedUser);

        // when & then
        mockMvc.perform(put("/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("0000"))
                .andExpect(jsonPath("$.message").value("success"))
                .andExpect(jsonPath("$.data.id").value(testUserId))
                .andExpect(jsonPath("$.data.name").value(newName))
                .andExpect(jsonPath("$.data.email").value(testUserEmail));

        verify(userService, times(1)).updateUserById(any(UserUpdateRequest.class));
    }

    @Test
    @DisplayName("DELETE /user - 사용자 삭제 성공 (HTTP 200)")
    void deleteUser_Success() throws Exception {
        // given
        doNothing().when(userService).deleteUserById(testUserId);

        // when & then
        mockMvc.perform(delete("/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(testUserId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("0000"))
                .andExpect(jsonPath("$.message").value("success"))
                .andExpect(jsonPath("$.data").isEmpty());

        verify(userService, times(1)).deleteUserById(testUserId);
    }

    @Test
    @DisplayName("GET /user/{id} - 사용자 조회 실패 (HTTP 404)")
    void selectUserById_NotFound() throws Exception {
        // given
        String nonExistentId = "non-existent-id";
        when(userService.selectUserById(nonExistentId))
                .thenThrow(new UserNotFoundException());

        // when & then
        mockMvc.perform(get("/user/{id}", nonExistentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("1001"))
                .andExpect(jsonPath("$.message").value("User is not exists."))
                .andExpect(jsonPath("$.data").isEmpty());

        verify(userService, times(1)).selectUserById(nonExistentId);
    }

    @Test
    @DisplayName("POST /user - 비밀번호 정책 위반 (HTTP 400)")
    void createUser_PasswordPolicyViolation() throws Exception {
        // given
        UserCreateRequest request = new UserCreateRequest(
                testUserEmail,
                testUserName,
                "weak"
        );
        when(userService.createUser(any(UserCreateRequest.class)))
                .thenThrow(new PasswordPolicyViolationException());

        // when & then
        mockMvc.perform(post("/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("1002"))
                .andExpect(jsonPath("$.message").value("The password does not satisfy the required password rules."))
                .andExpect(jsonPath("$.data").isEmpty());

        verify(userService, times(1)).createUser(any(UserCreateRequest.class));
    }

    @Test
    @DisplayName("PUT /user - 존재하지 않는 사용자 수정 시도 (HTTP 404)")
    void updateUser_NotFound() throws Exception {
        // given
        UserUpdateRequest request = new UserUpdateRequest(
                "non-existent-id",
                "새이름",
                null
        );
        when(userService.updateUserById(any(UserUpdateRequest.class)))
                .thenThrow(new UserNotFoundException());

        // when & then
        mockMvc.perform(put("/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("1001"))
                .andExpect(jsonPath("$.message").value("User is not exists."));

        verify(userService, times(1)).updateUserById(any(UserUpdateRequest.class));
    }

    @Test
    @DisplayName("DELETE /user - 존재하지 않는 사용자 삭제 시도 (HTTP 404)")
    void deleteUser_NotFound() throws Exception {
        // given
        String nonExistentId = "non-existent-id";
        doThrow(new UserNotFoundException())
                .when(userService).deleteUserById(nonExistentId);

        // when & then
        mockMvc.perform(delete("/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nonExistentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("1001"))
                .andExpect(jsonPath("$.message").value("User is not exists."));

        verify(userService, times(1)).deleteUserById(nonExistentId);
    }

    @Test
    @DisplayName("POST /user - 잘못된 JSON 형식 (HTTP 400)")
    void createUser_InvalidJson() throws Exception {
        // given
        String invalidJson = "{ invalid json }";

        // when & then
        mockMvc.perform(post("/user")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());

        verify(userService, never()).createUser(any());
    }

    @Test
    @DisplayName("POST /user - Content-Type이 없는 경우")
    void createUser_WithoutContentType() throws Exception {
        // given
        UserCreateRequest request = new UserCreateRequest(
                testUserEmail,
                testUserName,
                "Password123!"
        );

        // when & then
        mockMvc.perform(post("/user")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().is4xxClientError()); // 4xx 클라이언트 오류

        verify(userService, never()).createUser(any());
    }
}

