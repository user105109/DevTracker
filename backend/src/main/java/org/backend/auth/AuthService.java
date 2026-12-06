package org.backend.auth;

import org.backend.auth.dto.AuthResponse;
import org.backend.auth.dto.LoginRequest;
import org.backend.auth.dto.RegisterRequest;
import lombok.RequiredArgsConstructor;
import org.backend.security.helper.CurrentUser;
import org.backend.security.jwt.JwtService;
import org.backend.security.userdetails.CustomUserDetails;
import org.backend.user.User;
import org.backend.user.UserRepository;
import org.backend.user.UserResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUser currentUser;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DataIntegrityViolationException("Email is already in use");
        }

        User user = RegisterRequest.toEntity(request);
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = userRepository.save(user);
        UserResponse userDTO = UserResponse.toDTO(savedUser);

        String token = jwtService.generateToken(new CustomUserDetails(savedUser));

        return AuthResponse.builder()
                .user(userDTO)
                .token(token)
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        UserResponse userDTO = UserResponse.toDTO(userDetails.getUser());
        String token = jwtService.generateToken(userDetails);

        return AuthResponse.builder()
                .user(userDTO)
                .token(token)
                .build();
    }

    public UserResponse getCurrentUser() {
        return UserResponse.toDTO(currentUser.getUser());
    }
}
