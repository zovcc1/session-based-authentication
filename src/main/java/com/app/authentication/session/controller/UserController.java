package com.app.authentication.session.controller;

import com.app.authentication.session.config.UserService;
import com.app.authentication.session.dto.ApiResponse;
import com.app.authentication.session.dto.UserLoginDto;
import com.app.authentication.session.dto.UserLoginResponse;
import com.app.authentication.session.dto.UserRegisterDto;
import com.app.authentication.session.mapper.UserMapper;
import com.app.authentication.session.model.User;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;


    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Register a new user.
     * Returns 201 Created with Location header pointing to the created resource (/users/{id}).
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@Validated @RequestBody UserRegisterDto registerDto) {
        UserLoginResponse response = userService.register(registerDto);
        return ResponseEntity.ok().body(new ApiResponse("User registered successfully", response));
    }

    /**
     * Login endpoint.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@Validated @RequestBody UserLoginDto loginDto) {
        UserLoginResponse response = userService.login(loginDto);
        return ResponseEntity.ok().body(new ApiResponse("user logged in successfully", response));
    }

    /**
     * Get user by id (returns mapped DTO).
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getById(@PathVariable UUID id) {
        User user = userService.findUserById(id);
        UserLoginResponse dto = UserMapper.userMapper.toDto1(user);
        return ResponseEntity.ok().body(new ApiResponse("User logged in successfully", dto));
    }

    /**
     * Get user by username
     */
    @GetMapping("/by-username/{username}")
    public ResponseEntity<ApiResponse> getByUsername(@PathVariable String username) {
        User user = userService.findUserByUsername(username);
        UserLoginResponse dto = UserMapper.userMapper.toDto1(user);
        return ResponseEntity.ok().body(new ApiResponse("", dto));
    }

    /**
     * Get user by email
     */
    @GetMapping("/by-email")
    public ResponseEntity<ApiResponse> getByEmail(@RequestParam String email) {
        User user = userService.findUserByEmail(email);
        UserLoginResponse dto = UserMapper.userMapper.toDto1(user);
        return ResponseEntity.ok().body(new ApiResponse("", dto));
    }
}
