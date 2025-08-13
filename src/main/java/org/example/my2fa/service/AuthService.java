package org.example.my2fa.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.my2fa.dto.*;
import org.example.my2fa.model.User;
import org.example.my2fa.repository.UserRepository;
import org.example.my2fa.security.jwt.JwtUtils;
import org.example.my2fa.security.service.UserDetailsImpl;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for authentication operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TotpService totpService;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;

    /**
     * Register a new user
     *
     * @param request the registration request
     * @return the registration response
     */
    @Transactional
    public Object registerUser(RegisterRequest request) {
        // Check if email is already in use
        if (userRepository.existsByEmail(request.getEmail())) {
            return new MessageResponse("Error: Email is already in use!");
        }

        // Create new user
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .twoFaEnabled(request.isTwoFaEnabled())
                .build();

        // If 2FA is enabled, generate secret and QR code
        if (request.isTwoFaEnabled()) {
            String twoFaSecret = totpService.generateTotpSecret();
            user.setTwoFaSecret(twoFaSecret);
            userRepository.save(user);

            String qrCodeImage = totpService.generateQrCodeImage(user.getEmail(), twoFaSecret);
            
            return TwoFaRegistrationResponse.builder()
                    .userId(user.getId())
                    .email(user.getEmail())
                    .qrCodeImage(qrCodeImage)
                    .secret(twoFaSecret)
                    .build();
        }

        // Save user without 2FA
        userRepository.save(user);
        
        return new MessageResponse("User registered successfully!");
    }

    /**
     * Authenticate a user
     *
     * @param request the login request
     * @return the login response
     */
    public Object authenticateUser(LoginRequest request) {
        try {
            // Authenticate with username and password
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            
            // Check if 2FA is enabled
            if (userDetails.getTwoFaEnabled()) {
                return TwoFaLoginResponse.builder()
                        .userId(userDetails.getId())
                        .email(userDetails.getUsername())
                        .build();
            }

            // If no 2FA, generate JWT token
            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateJwtToken(authentication);
            
            return new JwtResponse(jwt, userDetails.getId(), userDetails.getUsername());
        } catch (BadCredentialsException e) {
            return new MessageResponse("Error: Invalid email or password!");
        }
    }

    /**
     * Verify TOTP code and complete authentication
     *
     * @param request the TOTP verification request
     * @return the JWT response
     */
    public Object verifyTotp(VerifyTotpRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.getTwoFaEnabled() || user.getTwoFaSecret() == null) {
            return new MessageResponse("Error: 2FA is not enabled for this user");
        }

        // Verify TOTP code
        if (!totpService.verifyCode(user.getTwoFaSecret(), request.getCode())) {
            return new MessageResponse("Error: Invalid TOTP code");
        }

        // Generate JWT token
        String jwt = jwtUtils.generateTokenFromUsername(user.getEmail());
        
        return new JwtResponse(jwt, user.getId(), user.getEmail());
    }
}