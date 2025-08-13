package org.example.my2fa.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for login response when 2FA is required.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TwoFaLoginResponse {
    
    private static final String TWO_FA_REQUIRED = "NEED_2FA";
    
    private String status = TWO_FA_REQUIRED;
    private Long userId;
    private String email;
}