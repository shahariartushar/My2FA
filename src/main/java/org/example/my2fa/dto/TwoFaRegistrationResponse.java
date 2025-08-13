package org.example.my2fa.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for 2FA registration response.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TwoFaRegistrationResponse {
    
    private Long userId;
    private String email;
    private String qrCodeImage;
    private String secret;
}