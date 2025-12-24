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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service handling authentication operations.
 */
@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, 
                       RefreshTokenRepository refreshTokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /**
     * Register a new user.
     *
     * @param request the registration request containing email, password, and name
     * @return RegisterResponse with user details (no password)
     * @throws EmailAlreadyExistsException if email is already registered
     */
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        logger.info("Attempting to register user with email: {}", request.getEmail());

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            logger.warn("Registration failed: email already exists: {}", request.getEmail());
            throw new EmailAlreadyExistsException("Email already registered");
        }

        // Hash password
        String hashedPassword = passwordEncoder.encode(request.getPassword());

        // Create and save user
        User user = new User(request.getEmail(), hashedPassword, request.getName());
        User savedUser = userRepository.save(user);

        logger.info("User registered successfully with id: {}", savedUser.getId());

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getEmail(),
                savedUser.getName(),
                savedUser.getCreatedAt()
        );
    }

    /**
     * Authenticate a user and return JWT tokens.
     *
     * @param request the login request containing email and password
     * @return LoginResponse with access and refresh tokens
     * @throws InvalidCredentialsException if credentials are invalid
     */
    @Transactional
    public LoginResponse login(LoginRequest request) {
        logger.info("Login attempt for email: {}", request.getEmail());

        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    logger.warn("Login failed: user not found for email: {}", request.getEmail());
                    return new InvalidCredentialsException();
                });

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            logger.warn("Login failed: invalid password for email: {}", request.getEmail());
            throw new InvalidCredentialsException();
        }

        // Generate tokens
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken();

        // Save refresh token (hashed)
        String tokenHash = jwtService.hashRefreshToken(refreshToken);
        RefreshToken refreshTokenEntity = new RefreshToken(
                user.getId(),
                tokenHash,
                jwtService.getRefreshTokenExpiry()
        );
        refreshTokenRepository.save(refreshTokenEntity);

        logger.info("Login successful for user: {}", user.getId());

        return new LoginResponse(
                accessToken,
                refreshToken,
                jwtService.getAccessTokenExpirySeconds()
        );
    }

    /**
     * Refresh an access token using a valid refresh token.
     *
     * @param request the refresh token request
     * @return LoginResponse with new access token (and optionally rotated refresh token)
     * @throws InvalidCredentialsException if refresh token is invalid or expired
     */
    @Transactional
    public LoginResponse refreshToken(RefreshTokenRequest request) {
        logger.debug("Refresh token request received");

        // Hash the incoming refresh token
        String tokenHash = jwtService.hashRefreshToken(request.getRefreshToken());

        // Find the refresh token in database
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> {
                    logger.warn("Refresh token not found");
                    return new InvalidCredentialsException("Invalid refresh token");
                });

        // Check if token is expired
        if (storedToken.isExpired()) {
            logger.warn("Refresh token expired for user: {}", storedToken.getUserId());
            refreshTokenRepository.delete(storedToken);
            throw new InvalidCredentialsException("Refresh token expired");
        }

        // Find the user
        User user = userRepository.findById(storedToken.getUserId())
                .orElseThrow(() -> {
                    logger.error("User not found for refresh token");
                    return new InvalidCredentialsException("Invalid refresh token");
                });

        // Generate new access token
        String newAccessToken = jwtService.generateAccessToken(user);

        // Rotate refresh token (generate new one, delete old)
        String newRefreshToken = jwtService.generateRefreshToken();
        String newTokenHash = jwtService.hashRefreshToken(newRefreshToken);
        
        // Delete old token and save new one
        refreshTokenRepository.delete(storedToken);
        RefreshToken newRefreshTokenEntity = new RefreshToken(
                user.getId(),
                newTokenHash,
                jwtService.getRefreshTokenExpiry()
        );
        refreshTokenRepository.save(newRefreshTokenEntity);

        logger.debug("Token refreshed successfully for user: {}", user.getId());

        return new LoginResponse(
                newAccessToken,
                newRefreshToken,
                jwtService.getAccessTokenExpirySeconds()
        );
    }

    /**
     * Find a user by ID.
     * Used internally for token validation.
     */
    public User findUserById(java.util.UUID userId) {
        return userRepository.findById(userId).orElse(null);
    }
}
