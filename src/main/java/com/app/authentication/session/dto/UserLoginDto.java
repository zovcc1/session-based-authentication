package com.app.authentication.session.dto;

import java.io.Serializable;

public record UserLoginDto(String username, String password) implements Serializable {

}
