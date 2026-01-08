package com.app.authentication.session.config;

import com.app.authentication.session.dto.UserLoginDto;
import com.app.authentication.session.dto.UserRegisterDto;
import com.app.authentication.session.enums.Role;
import com.app.authentication.session.exceptions.UsernameNotFoundException;
import com.app.authentication.session.model.User;
import com.app.authentication.session.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    UserRepository userRepository;
    @Mock
    PasswordEncoder passwordEncoder;
    @InjectMocks
    UserService userService;

    @BeforeEach
    void setUp() {

    }

    @Test
    void login_whenUserExists_shouldReturnDto() {
        var userLoginDto = new UserLoginDto("kasem", "pwd");
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("kasem");
        when(userRepository.findByUsername(user.getUsername())).thenReturn(user);
        var response = userService.login(userLoginDto);
        assertNotNull(response);
        assertEquals("kasem", response.username());
        verify(userRepository, times(1)).findByUsername(user.getUsername());

    }

    @Test
    void login_whenUserDoesNotExist_shouldReturnException() {
        var userLoginDto = new UserLoginDto("missing", "x");
        when(userRepository.findByUsername("missing")).thenReturn(null);
        assertThrows(UsernameNotFoundException.class, () -> userService.login(userLoginDto));
    }

    @Test
    void register_whenUnique_shouldReturnDto() {
        var response = new UserRegisterDto(UUID.randomUUID(), "user123", "email@example.com",
                "pwd", "first", "last", "0991951404", Role.USER);
        when(userRepository.findByEmail("email@example.com")).thenReturn(null);
        when(userRepository.findByUsername("user123")).thenReturn(null);
        when(passwordEncoder.encode("pwd")).thenReturn("ENCODED");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(UUID.randomUUID());
            return u;
        });
        var result = userService.register(response);

        // assertions (adapt to your DTO fields/method names)
        assertNotNull(result);
        assertEquals("user123", result.username());
        assertEquals("email@example.com", result.email());
        verify(userRepository).findByEmail("email@example.com");
        verify(userRepository).findByUsername("user123");
        verify(passwordEncoder).encode("pwd");
        verify(userRepository).save(any(User.class));

    }

    @Test
    void register_whenEmailOrUsernameExists_shouldThrow() {


    }

    @Test
    void findUserByUsername() {
        var response = new User(UUID.randomUUID(), "user123", "email@example.com",
                "pwd", "first", "last", "0991951404", Role.USER);
        when(userRepository.findByUsername("user123")).thenReturn(response);
        assertEquals(response, userService.findUserByUsername("user123"));
    }

    @Test
    void findUserById_whenMissing_shouldThrow() {
        // adapt type to whatever your User id type is: UUID or Long
        // If your service expects a Long, replace with Long and adjust User model accordingly.
        when(userRepository.findById((UUID) any())).thenReturn(java.util.Optional.empty());
        assertThrows(UsernameNotFoundException.class, () -> userService.findUserById(any()));

    }

    @Test
    void findUserByEmail() {
    }
}