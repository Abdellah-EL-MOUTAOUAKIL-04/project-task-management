package ma.abdellah_el_moutaouakil.backend.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.abdellah_el_moutaouakil.backend.dtos.request.auth.LoginRequestDTO;
import ma.abdellah_el_moutaouakil.backend.dtos.request.auth.RegisterRequestDTO;
import ma.abdellah_el_moutaouakil.backend.entities.User;
import ma.abdellah_el_moutaouakil.backend.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtEncoder jwtEncoder;

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private User testUser;
    private Set<String> roles;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new ma.abdellah_el_moutaouakil.backend.exceptions.GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();

        roles = new HashSet<>();
        roles.add("ROLE_USER");

        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .password("encodedPassword")
                .roles(roles)
                .build();
    }

    @Test
    void testRegister_Success() throws Exception {
        RegisterRequestDTO registerRequest = new RegisterRequestDTO("testuser", "password123", roles);

        when(authService.registerUser(anyString(), anyString(), any())).thenReturn(testUser);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.id").value(1));

        verify(authService, times(1)).registerUser(anyString(), anyString(), any());
    }

    @Test
    void testRegister_ValidationFailed() throws Exception {
        RegisterRequestDTO registerRequest = new RegisterRequestDTO("", "", roles);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testLogin_Success() throws Exception {
        LoginRequestDTO loginRequest = new LoginRequestDTO("testuser", "password123");

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "testuser",
                "password123",
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
        );

        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "HS512")
                .claim("sub", "testuser")
                .claim("scope", "ROLE_USER")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(3600))
                .build();

        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(jwt);

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.tokenType").value("Bearer"));

        verify(authenticationManager, times(1)).authenticate(any());
    }

    @Test
    void testLogin_InvalidCredentials() throws Exception {
        LoginRequestDTO loginRequest = new LoginRequestDTO("testuser", "wrongpassword");

        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Invalid credentials"));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized()); // GlobalExceptionHandler handles BadCredentialsException

        verify(authenticationManager, times(1)).authenticate(any());
    }

    @Test
    void testLogin_ValidationFailed() throws Exception {
        LoginRequestDTO loginRequest = new LoginRequestDTO("", "");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest());
    }
}

