package com.app.authentication.session.dto;

import com.app.authentication.session.enums.Role;

import java.util.UUID;

public record UserRegisterDto(UUID id, String username, String email, String password, String firstName,
                              String lastName, String phoneNumber, Role role) {
}
