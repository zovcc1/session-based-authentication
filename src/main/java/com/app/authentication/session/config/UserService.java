package com.app.authentication.session.config;

import com.app.authentication.session.dto.UserLoginDto;
import com.app.authentication.session.dto.UserLoginResponse;
import com.app.authentication.session.dto.UserRegisterDto;
import com.app.authentication.session.exceptions.EmailOrUsernameAlreadyExistException;
import com.app.authentication.session.exceptions.UsernameNotFoundException;
import com.app.authentication.session.mapper.UserMapper;
import com.app.authentication.session.model.User;
import com.app.authentication.session.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }


    @Transactional(readOnly = true)
    public UserLoginResponse login(UserLoginDto dto) {
        User user = userRepository.findByUsername(dto.username());
        UsernamePasswordAuthenticationToken token =
                new UsernamePasswordAuthenticationToken(dto.username(), dto.password());
        Authentication auth = authenticationManager.authenticate(token);
        SecurityContextHolder.getContext().setAuthentication(auth); // establishes session

        if (user == null) {
            throw new UsernameNotFoundException("Username " + dto.username() + " not found");
        }
        return UserMapper.userMapper.toDto1(user);

    }

    @Transactional
    public UserLoginResponse register(UserRegisterDto userRegisterDto) {
        User userEmail = findUserByEmail(userRegisterDto.email());
        User userUsername = findUserByUsername(userRegisterDto.username());
        if (userEmail != null || userUsername != null) {
            throw new EmailOrUsernameAlreadyExistException("Email or Username already exist");
        }
        User newUser = new User();
        newUser.setUsername(userRegisterDto.username());
        newUser.setPassword(passwordEncoder.encode(userRegisterDto.password()));
        newUser.setEmail(userRegisterDto.email());
        newUser.setFirstName(userRegisterDto.firstName());
        newUser.setLastName(userRegisterDto.lastName());
        newUser.setPhoneNumber(userRegisterDto.phoneNumber());
        newUser.setRole(userRegisterDto.role());

        return UserMapper.userMapper.toDto1(userRepository.save(newUser));
    }


    public User findUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }


    public User findUserById(UUID id) {
        return userRepository.findById(id).orElseThrow(() -> new UsernameNotFoundException("Username " + id + " not found"));
    }

    public User findUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }


}
