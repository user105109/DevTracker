package org.backend;

import org.backend.auth.AuthService;
import org.backend.auth.dto.AuthResponse;
import org.backend.auth.dto.LoginRequest;
import org.backend.auth.dto.RegisterRequest;
import org.backend.security.helper.CurrentUser;
import org.backend.security.jwt.JwtService;
import org.backend.security.userdetails.CustomUserDetails;
import org.backend.user.User;
import org.backend.user.UserRepository;
import org.backend.user.UserResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private CurrentUser currentUser;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_shouldThrow_whenEmailAlreadyExists() {
        RegisterRequest request = new RegisterRequest("John Doe", "john@example.com", "password123");
        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);

        assertThrows(DataIntegrityViolationException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_shouldEncodePasswordAndReturnToken_whenValid() {
        RegisterRequest request = new RegisterRequest("John Doe", "john@example.com", "password123");

        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded_pass");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User saved = inv.getArgument(0);
            saved.setId(1L);
            return saved;
        });
        when(jwtService.generateToken(any(CustomUserDetails.class))).thenReturn("mock-jwt-token");

        AuthResponse response = authService.register(request);

        assertEquals("mock-jwt-token", response.token());
        assertEquals("john@example.com", response.user().email());
        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void login_shouldAuthenticateAndReturnToken() {
        LoginRequest request = new LoginRequest("john@example.com", "password123");
        User user = User.builder().id(1L).email("john@example.com").password("encoded").build();
        CustomUserDetails userDetails = new CustomUserDetails(user);

        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(userDetails);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(auth);
        when(jwtService.generateToken(userDetails)).thenReturn("login-jwt-token");

        AuthResponse response = authService.login(request);

        assertEquals("login-jwt-token", response.token());
        assertEquals("john@example.com", response.user().email());
    }

    @Test
    void getCurrentUser_shouldReturnUserDto() {
        User user = User.builder().id(1L).email("john@example.com").build();
        when(currentUser.getUser()).thenReturn(user);

        UserResponse result = authService.getCurrentUser();

        assertEquals(1L, result.id());
        assertEquals("john@example.com", result.email());
    }
}
