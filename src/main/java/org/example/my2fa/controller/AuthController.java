package org.example.my2fa.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.my2fa.dto.LoginRequest;
import org.example.my2fa.dto.RegisterRequest;
import org.example.my2fa.dto.VerifyTotpRequest;
import org.example.my2fa.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for authentication endpoints.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    /**
     * Register a new user
     *
     * @param request the registration request
     * @return the registration response
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest request) {
        log.info("Registering user with email : {}", request.getEmail());
        return ResponseEntity.ok(authService.registerUser(request));
    }

    /**
     * Authenticate a user
     *
     * @param request the login request
     * @return the login response
     */
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest request) {
        log.info("Authenticating user with email: {}", request.getEmail());
        return ResponseEntity.ok(authService.authenticateUser(request));
    }

    /**
     * Verify TOTP code and complete authentication
     *
     * @param request the TOTP verification request
     * @return the JWT response
     */
    @PostMapping("/verify-2fa")
    public ResponseEntity<?> verifyTotp(@Valid @RequestBody VerifyTotpRequest request) {
        log.info("Verifying TOTP code for user ID: {}", request.getUserId());
        return ResponseEntity.ok(authService.verifyTotp(request));
    }
}