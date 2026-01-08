package com.app.authentication.session.controller;

import com.app.authentication.session.config.SecurityConfiguration;
import com.app.authentication.session.config.UserService;
import com.app.authentication.session.dto.UserLoginDto;
import com.app.authentication.session.dto.UserLoginResponse;
import com.app.authentication.session.dto.UserRegisterDto;
import com.app.authentication.session.exceptions.UsernameNotFoundException;
import com.app.authentication.session.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

//@WebMvcTest(UserController.class)
@SpringBootTest(properties = "server.servlet.context-path=") // empty for tests
@AutoConfigureMockMvc
@Import({SecurityConfiguration.class,})
class UserControllerTest {

    @MockitoBean
    UserService userService;

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    UserDetailsService userDetailsService;

    @MockitoBean
    AuthenticationProvider authenticationProvider;

    @Autowired
    ObjectMapper objectMapper;

    @Nested
    @DisplayName("POST /users/register")
    class RegisterUser {

        @Test
        @WithAnonymousUser
        @DisplayName("should register successfully and return 200 (controller currently returns 200)")
        void registerSuccessfully() throws Exception {

            when(userService.register(any(UserRegisterDto.class))).thenReturn(Mockito.mock(UserLoginResponse.class));

            String json = objectMapper.writeValueAsString(
                    Map.of("id", UUID.randomUUID().toString(),
                            "username", "alice",
                            "email", "alice@example.com",
                            "firstName", "Alice",
                            "lastName", "Johnson",
                            "phoneNumber", "+963945321678",
                            "role", "USER")
            );

            mockMvc.perform(post("/api/v1/users/register")
                            // <-- يخبر MockMvc أن الطلب تحت هذا الcontext
//                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andDo(print())
                    .andExpect(status().isOk());

        }

        @Test
        @DisplayName("should return 400 when payload is invalid (empty body)")
        void registrationValidationFailure() throws Exception {
            String emptyJson = "{}";

            mockMvc.perform(post("/users/register")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(emptyJson))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 500 when service throws unexpected exception")
        void registerServiceError() throws Exception {
            when(userService.register(any(UserRegisterDto.class))).thenThrow(new RuntimeException("boom"));

            String json = objectMapper.writeValueAsString(
                    Map.of("email", "bob@example.com", "password", "Password123!", "username", "bob")
            );

            mockMvc.perform(post("/users/register")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isInternalServerError());
        }
    }

    @Nested
    @DisplayName("POST /users/login")
    class Login {

        @Test
        @DisplayName("login success -> 200")
        void loginSuccessfully() throws Exception {
            UserLoginResponse userLoginResponse = Mockito.mock(UserLoginResponse.class);
            when(userService.login(any(UserLoginDto.class))).thenReturn(userLoginResponse);

            String json = objectMapper.writeValueAsString(
                    Map.of("username", "alice", "password", "Password123!")
            );

            mockMvc.perform(post("/users/login")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message").exists());
        }

        @Test
        @DisplayName("login validation failure -> 400")
        void loginValidationFailure() throws Exception {
            String json = "{}";

            mockMvc.perform(post("/users/login")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("login service throws -> 500")
        void loginServiceFailure() throws Exception {
            when(userService.login(any(UserLoginDto.class))).thenThrow(new RuntimeException("auth fail"));

            String json = objectMapper.writeValueAsString(
                    Map.of("username", "alice", "password", "badpass")
            );

            mockMvc.perform(post("/users/login")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isInternalServerError());
        }

        @Test
        @DisplayName("login with bad credentials (unregistered user) -> 401 Unauthorized")
        void loginUnregisteredUser_returns401() throws Exception {
            when(userService.login(any(UserLoginDto.class)))
                    .thenThrow(new UsernameNotFoundException("user not found"));

            String json = objectMapper.writeValueAsString(
                    Map.of("username", "nonexistent", "password", "irrelevant")
            );

            mockMvc.perform(post("/users/login")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json))
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
        }
    }

    @Nested
    @DisplayName("GET endpoints for user queries")
    class GetUser {

        @Test
        @DisplayName("GET /users/{id} -> 200")
        void getByIdSuccess() throws Exception {
            User fakeUser = Mockito.mock(User.class);
            when(userService.findUserById(any(UUID.class))).thenReturn(fakeUser);

            mockMvc.perform(get("/users/{id}", UUID.randomUUID()))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message").exists());
        }

        @Test
        @DisplayName("GET /users/{id} -> not found -> 404")
        void getByIdFailure() throws Exception {
            when(userService.findUserById(any(UUID.class))).thenThrow(new UsernameNotFoundException("user not found"));

            mockMvc.perform(get("/users/{id}", UUID.randomUUID()))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message").exists());
        }

        @Test
        @DisplayName("GET /users/by-username/{username} -> 200")
        void getByUsernameSuccess() throws Exception {
            User fakeUser = Mockito.mock(User.class);
            when(userService.findUserByUsername("alice")).thenReturn(fakeUser);

            mockMvc.perform(get("/users/by-username/{username}", "alice"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.message").exists());
        }

        @Test
        @DisplayName("GET /users/by-email -> 200")
        void getByEmailSuccess() throws Exception {
            User fakeUser = Mockito.mock(User.class);
            when(userService.findUserByEmail("alice@example.com")).thenReturn(fakeUser);

            mockMvc.perform(get("/users/by-email").param("email", "alice@example.com"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").exists());
        }
    }
}
