package org.example.my2fa.controller;

import lombok.RequiredArgsConstructor;
import org.example.my2fa.dto.MessageResponse;
import org.example.my2fa.security.service.UserDetailsImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for protected dashboard endpoints.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class DashboardController {

    /**
     * Get dashboard data
     * This endpoint is protected and requires JWT authentication
     *
     * @param userDetails the authenticated user details
     * @return the dashboard response
     */
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(new MessageResponse(
                "Welcome to the dashboard, " + userDetails.getUsername() + "! " +
                "This is a protected endpoint that requires JWT authentication."));
    }
}