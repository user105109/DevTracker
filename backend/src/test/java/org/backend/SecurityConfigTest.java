package org.backend;

import org.backend.security.jwt.JwtService;
import org.backend.security.userdetails.CustomUserDetails;
import org.backend.user.User;
import org.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private String validToken;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        User user = User.builder()
                .username("tester")
                .email("sec@example.com")
                .password(passwordEncoder.encode("password123"))
                .build();
        User saved = userRepository.save(user);

        validToken = jwtService.generateToken(new CustomUserDetails(saved));
    }

    @Test
    void protectedEndpoint_shouldReject_whenNoTokenProvided() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().is4xxClientError()); // 401 or 403 depending on your entry point
    }

    @Test
    void protectedEndpoint_shouldReject_whenInvalidTokenProvided() throws Exception {
        mockMvc.perform(get("/api/categories")
                        .header("Authorization", "Bearer invalid.jwt.token"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void protectedEndpoint_shouldAllow_whenValidTokenProvided() throws Exception {
        mockMvc.perform(get("/api/categories")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk());
    }
}
