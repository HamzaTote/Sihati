package com.sihati.auth.service;

import com.sihati.auth.dto.LoginRequest;
import com.sihati.auth.dto.LoginResponse;
import com.sihati.auth.dto.RefreshTokenRequest;
import com.sihati.auth.dto.RegisterRequest;
import com.sihati.auth.dto.RegisterResponse;
import com.sihati.auth.entity.RefreshToken;
import com.sihati.auth.entity.User;
import com.sihati.auth.exception.EmailAlreadyExistsException;
import com.sihati.auth.exception.InvalidCredentialsException;
import com.sihati.auth.repository.RefreshTokenRepository;
import com.sihati.auth.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuthService.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, refreshTokenRepository, passwordEncoder, jwtService);
    }

    @Test
    @DisplayName("Register should create user successfully")
    void register_withValidRequest_shouldCreateUser() {
        // Arrange
        RegisterRequest request = new RegisterRequest(
                "test@example.com",
                "Password123",
                "John Doe"
        );

        String hashedPassword = "$2a$10$hashedpassword";
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(request.getPassword())).thenReturn(hashedPassword);
        
        User savedUser = new User(request.getEmail(), hashedPassword, request.getName());
        savedUser.setId(UUID.randomUUID());
        savedUser.setCreatedAt(Instant.now());
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Act
        RegisterResponse response = authService.register(request);

        // Assert
        assertNotNull(response);
        assertEquals(savedUser.getId(), response.getId());
        assertEquals(request.getEmail(), response.getEmail());
        assertEquals(request.getName(), response.getName());
        assertNotNull(response.getCreatedAt());

        // Verify password was hashed
        verify(passwordEncoder).encode(request.getPassword());
        
        // Verify user was saved with hashed password
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals(hashedPassword, userCaptor.getValue().getPasswordHash());
    }

    @Test
    @DisplayName("Register should throw exception when email exists")
    void register_withExistingEmail_shouldThrowException() {
        // Arrange
        RegisterRequest request = new RegisterRequest(
                "existing@example.com",
                "Password123",
                "John Doe"
        );

        when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);

        // Act & Assert
        EmailAlreadyExistsException exception = assertThrows(
                EmailAlreadyExistsException.class,
                () -> authService.register(request)
        );

        assertEquals("Email already registered", exception.getMessage());
        
        // Verify password was never encoded and user was never saved
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Register should hash password before saving")
    void register_shouldHashPassword() {
        // Arrange
        RegisterRequest request = new RegisterRequest(
                "test@example.com",
                "PlainPassword123",
                "John Doe"
        );

        String hashedPassword = "$2a$10$verylonghash";
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode("PlainPassword123")).thenReturn(hashedPassword);
        
        User savedUser = new User(request.getEmail(), hashedPassword, request.getName());
        savedUser.setId(UUID.randomUUID());
        savedUser.setCreatedAt(Instant.now());
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Act
        authService.register(request);

        // Assert
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        
        User capturedUser = userCaptor.getValue();
        assertEquals(hashedPassword, capturedUser.getPasswordHash());
        assertNotEquals("PlainPassword123", capturedUser.getPasswordHash());
    }

    // ==================== Login Tests ====================

    @Test
    @DisplayName("Login should return tokens for valid credentials")
    void login_withValidCredentials_shouldReturnTokens() {
        // Arrange
        LoginRequest request = new LoginRequest("test@example.com", "Password123");
        
        User user = new User("test@example.com", "$2a$10$hashedpassword", "Test User");
        user.setId(UUID.randomUUID());
        
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.getPassword(), user.getPasswordHash())).thenReturn(true);
        when(jwtService.generateAccessToken(user)).thenReturn("access-token");
        when(jwtService.generateRefreshToken()).thenReturn("refresh-token");
        when(jwtService.hashRefreshToken("refresh-token")).thenReturn("hashed-refresh-token");
        when(jwtService.getRefreshTokenExpiry()).thenReturn(Instant.now().plusSeconds(604800));
        when(jwtService.getAccessTokenExpirySeconds()).thenReturn(900L);
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        LoginResponse response = authService.login(request);

        // Assert
        assertNotNull(response);
        assertEquals("access-token", response.getAccessToken());
        assertEquals("refresh-token", response.getRefreshToken());
        assertEquals(900L, response.getExpiresIn());
        assertEquals("Bearer", response.getTokenType());
        
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    @DisplayName("Login should throw exception for non-existent email")
    void login_withNonExistentEmail_shouldThrowException() {
        // Arrange
        LoginRequest request = new LoginRequest("nonexistent@example.com", "Password123");
        
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(InvalidCredentialsException.class, () -> authService.login(request));
        
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    @DisplayName("Login should throw exception for wrong password")
    void login_withWrongPassword_shouldThrowException() {
        // Arrange
        LoginRequest request = new LoginRequest("test@example.com", "WrongPassword");
        
        User user = new User("test@example.com", "$2a$10$hashedpassword", "Test User");
        user.setId(UUID.randomUUID());
        
        when(userRepository.findByEmail(request.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.getPassword(), user.getPasswordHash())).thenReturn(false);

        // Act & Assert
        assertThrows(InvalidCredentialsException.class, () -> authService.login(request));
        
        verify(jwtService, never()).generateAccessToken(any());
    }

    // ==================== Refresh Token Tests ====================

    @Test
    @DisplayName("RefreshToken should return new tokens for valid refresh token")
    void refreshToken_withValidToken_shouldReturnNewTokens() {
        // Arrange
        RefreshTokenRequest request = new RefreshTokenRequest("valid-refresh-token");
        UUID userId = UUID.randomUUID();
        
        RefreshToken storedToken = new RefreshToken(userId, "hashed-token", Instant.now().plusSeconds(3600));
        User user = new User("test@example.com", "$2a$10$hashedpassword", "Test User");
        user.setId(userId);
        
        when(jwtService.hashRefreshToken("valid-refresh-token")).thenReturn("hashed-token");
        when(refreshTokenRepository.findByTokenHash("hashed-token")).thenReturn(Optional.of(storedToken));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(jwtService.generateAccessToken(user)).thenReturn("new-access-token");
        when(jwtService.generateRefreshToken()).thenReturn("new-refresh-token");
        when(jwtService.hashRefreshToken("new-refresh-token")).thenReturn("new-hashed-token");
        when(jwtService.getRefreshTokenExpiry()).thenReturn(Instant.now().plusSeconds(604800));
        when(jwtService.getAccessTokenExpirySeconds()).thenReturn(900L);
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        LoginResponse response = authService.refreshToken(request);

        // Assert
        assertNotNull(response);
        assertEquals("new-access-token", response.getAccessToken());
        assertEquals("new-refresh-token", response.getRefreshToken());
        
        verify(refreshTokenRepository).delete(storedToken);
        verify(refreshTokenRepository).save(any(RefreshToken.class));
    }

    @Test
    @DisplayName("RefreshToken should throw exception for invalid token")
    void refreshToken_withInvalidToken_shouldThrowException() {
        // Arrange
        RefreshTokenRequest request = new RefreshTokenRequest("invalid-token");
        
        when(jwtService.hashRefreshToken("invalid-token")).thenReturn("hashed-invalid");
        when(refreshTokenRepository.findByTokenHash("hashed-invalid")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(InvalidCredentialsException.class, () -> authService.refreshToken(request));
    }

    @Test
    @DisplayName("RefreshToken should throw exception for expired token")
    void refreshToken_withExpiredToken_shouldThrowException() {
        // Arrange
        RefreshTokenRequest request = new RefreshTokenRequest("expired-token");
        UUID userId = UUID.randomUUID();
        
        // Create an expired token
        RefreshToken expiredToken = new RefreshToken(userId, "hashed-expired", Instant.now().minusSeconds(3600));
        
        when(jwtService.hashRefreshToken("expired-token")).thenReturn("hashed-expired");
        when(refreshTokenRepository.findByTokenHash("hashed-expired")).thenReturn(Optional.of(expiredToken));

        // Act & Assert
        assertThrows(InvalidCredentialsException.class, () -> authService.refreshToken(request));
        
        verify(refreshTokenRepository).delete(expiredToken);
    }
}
