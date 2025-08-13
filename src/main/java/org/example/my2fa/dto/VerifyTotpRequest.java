package org.example.my2fa.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for TOTP verification request.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VerifyTotpRequest {
    
    @NotNull(message = "User ID is required")
    private Long userId;
    
    @NotBlank(message = "TOTP code is required")
    private String code;
}