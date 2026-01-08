package com.app.authentication.session.dto;

import com.app.authentication.session.enums.Role;

import java.io.Serializable;
import java.util.UUID;

public record UserLoginResponse(UUID id, String username, String email, String firstName, String lastName,
                                String phoneNumber, Role role) implements Serializable {

}
