package com.productsmanager.service;

import com.productsmanager.config.security.JwtTokenProvider;
import com.productsmanager.entity.dto.AuthResponse;
import com.productsmanager.entity.dto.LoginRequest;
import com.productsmanager.entity.dto.RegisterDto;
import com.productsmanager.entity.dto.UserDto;
import com.productsmanager.entity.model.User;
import com.productsmanager.exception.ConflictException;
import com.productsmanager.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterDto userDto) {
        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new ConflictException("E-mail em uso");
        }
        if (userRepository.existsByName(userDto.getUsername())) {
            throw new ConflictException("Nome de utilizador em uso");
        }

        User user = new User();
        user.setName(userDto.getUsername());
        user.setEmail(userDto.getEmail());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));

        userRepository.save(user);

        String jwtToken = jwtTokenProvider.generateToken(user);
        return new AuthResponse(jwtToken);
    }

    public AuthResponse login(LoginRequest loginRequest) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        User user = userRepository.findByEmail(loginRequest.getEmail()).orElseThrow();
        String jwtToken = jwtTokenProvider.generateToken(user);
        return new AuthResponse(jwtToken);
    }
}
