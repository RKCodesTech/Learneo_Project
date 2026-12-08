package com.learneo.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.learneo.auth.dto.LoginRequest;
import com.learneo.auth.dto.LoginResponse;
import com.learneo.auth.dto.RegisterRequest;
import com.learneo.auth.repository.AuthRepository;
import com.learneo.common.exception.BadRequestException;
import com.learneo.common.exception.UnauthorizedException;
import com.learneo.security.JwtService;
import com.learneo.user.dto.UserResponse;
import com.learneo.user.entity.User;
import com.learneo.user.service.UserService;

@Service
public class AuthService {

    private final AuthRepository authRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Value("${jwt.expiration-ms:86400000}")
    private long jwtExpirationMs;

    public AuthService(
            AuthRepository authRepository,
            UserService userService,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {
        this.authRepository = authRepository;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public UserResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        if (authRepository.existsByEmail(normalizedEmail)) {
            throw new BadRequestException("An account with this email already exists.");
        }

        User newUser = new User();
        newUser.setName(request.getName().trim());
        newUser.setEmail(normalizedEmail);
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setBio(request.getBio() != null ? request.getBio().trim() : null);
        newUser.setPhone(request.getPhone() != null ? request.getPhone().trim() : null);
        newUser.setRole("USER");
        newUser.setActive(true);

        Long userId = authRepository.createUser(newUser);
        User savedUser = userService.findEntityById(userId);
        return UserResponse.fromUser(savedUser, true);
    }

    public LoginResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
            );
        } catch (DisabledException ex) {
            throw new UnauthorizedException("Your account is deactivated.");
        } catch (AuthenticationException ex) {
            throw new UnauthorizedException("Invalid email or password.");
        }

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(userDetails);

        User user = userService.findEntityByEmail(normalizedEmail);
        return new LoginResponse(
                token,
                "Bearer",
                jwtExpirationMs,
                UserResponse.fromUser(user, true)
        );
    }
}
