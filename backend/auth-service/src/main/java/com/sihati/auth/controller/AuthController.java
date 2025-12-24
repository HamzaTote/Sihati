package com.sihati.auth.controller;

import com.sihati.auth.dto.LoginRequest;
import com.sihati.auth.dto.LoginResponse;
import com.sihati.auth.dto.RefreshTokenRequest;
import com.sihati.auth.dto.RegisterRequest;
import com.sihati.auth.dto.RegisterResponse;
import com.sihati.auth.service.AuthService;
import com.sihati.common.dto.ApiResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller handling authentication endpoints.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Register a new user.
     *
     * @param request the registration request
     * @return 201 Created with user details
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(
            @Valid @RequestBody RegisterRequest request) {
        
        logger.info("Registration request received for email: {}", request.getEmail());
        
        RegisterResponse response = authService.register(request);
        
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("User registered successfully", response));
    }

    /**
     * Authenticate a user and return JWT tokens.
     *
     * @param request the login request
     * @return 200 OK with access and refresh tokens
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        
        logger.info("Login request received for email: {}", request.getEmail());
        
        LoginResponse response = authService.login(request);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Refresh an access token using a valid refresh token.
     *
     * @param request the refresh token request
     * @return 200 OK with new access token
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {
        
        logger.debug("Refresh token request received");
        
        LoginResponse response = authService.refreshToken(request);
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
