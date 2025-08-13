package org.example.my2fa.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.my2fa.model.User;
import org.example.my2fa.repository.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Service for user management operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TotpService totpService;

    /**
     * Register a new user
     *
     * @param email the user's email
     * @param password the user's password
     * @param twoFaEnabled whether 2FA is enabled
     * @return the registered user
     * @throws IllegalArgumentException if the email is already in use
     */
    @Transactional
    public User registerUser(String email, String password, boolean twoFaEnabled) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email is already in use");
        }

        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(password))
                .twoFaEnabled(twoFaEnabled)
                .build();

        if (twoFaEnabled) {
            String twoFaSecret = totpService.generateTotpSecret();
            user.setTwoFaSecret(twoFaSecret);
        }

        return userRepository.save(user);
    }

    /**
     * Find a user by email
     *
     * @param email the user's email
     * @return an Optional containing the user if found, or empty if not found
     */
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    /**
     * Find a user by ID
     *
     * @param id the user's ID
     * @return an Optional containing the user if found, or empty if not found
     */
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    /**
     * Verify a TOTP code for a user
     *
     * @param userId the user's ID
     * @param code the TOTP code
     * @return true if the code is valid, false otherwise
     * @throws IllegalArgumentException if the user is not found or 2FA is not enabled
     */
    public boolean verifyTotp(Long userId, String code) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.getTwoFaEnabled() || user.getTwoFaSecret() == null) {
            throw new IllegalArgumentException("2FA is not enabled for this user");
        }

        return totpService.verifyCode(user.getTwoFaSecret(), code);
    }

    /**
     * Enable 2FA for a user
     *
     * @param userId the user's ID
     * @return the TOTP secret
     * @throws IllegalArgumentException if the user is not found
     */
    @Transactional
    public String enableTwoFa(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String twoFaSecret = totpService.generateTotpSecret();
        user.setTwoFaEnabled(true);
        user.setTwoFaSecret(twoFaSecret);
        userRepository.save(user);

        return twoFaSecret;
    }

    /**
     * Disable 2FA for a user
     *
     * @param userId the user's ID
     * @throws IllegalArgumentException if the user is not found
     */
    @Transactional
    public void disableTwoFa(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setTwoFaEnabled(false);
        user.setTwoFaSecret(null);
        userRepository.save(user);
    }
}