package org.example.my2fa.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorConfig;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import com.warrenstrange.googleauth.GoogleAuthenticatorQRGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

/**
 * Service for TOTP (Time-based One-Time Password) operations.
 * This service handles generating TOTP secrets, verifying TOTP codes, and generating QR codes.
 */
@Service
@Slf4j
public class TotpService {

    private final GoogleAuthenticator googleAuthenticator;
    private final String issuer = "My2FA";

    /**
     * Constructor for TotpService.
     * Initializes GoogleAuthenticator with a time step of 30 seconds.
     */
    public TotpService() {
        GoogleAuthenticatorConfig config = new GoogleAuthenticatorConfig.GoogleAuthenticatorConfigBuilder()
                .setTimeStepSizeInMillis(TimeUnit.SECONDS.toMillis(30))
                .setWindowSize(2) // Allow 1 step before and after current time
                .setCodeDigits(6)
                .build();
        this.googleAuthenticator = new GoogleAuthenticator(config);
    }

    /**
     * Generate a new TOTP secret
     *
     * @return the generated secret
     */
    public String generateTotpSecret() {
        GoogleAuthenticatorKey key = googleAuthenticator.createCredentials();
        return key.getKey();
    }

    /**
     * Verify a TOTP code
     *
     * @param secret the TOTP secret
     * @param code the code to verify
     * @return true if the code is valid, false otherwise
     */
    public boolean verifyCode(String secret, String code) {
        try {
            int codeInt = Integer.parseInt(code);
            return googleAuthenticator.authorize(secret, codeInt);
        } catch (NumberFormatException e) {
            log.error("Invalid TOTP code format: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Generate a QR code for TOTP setup
     *
     * @param email the user's email
     * @param secret the TOTP secret
     * @return Base64 encoded QR code image
     */
    public String generateQrCodeImage(String email, String secret) {
        try {
            // Manually create the otpauth URL
            String otpAuthURL = String.format(
                "otpauth://totp/%s:%s?secret=%s&issuer=%s",
                issuer, email, secret, issuer
            );
            
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(otpAuthURL, BarcodeFormat.QR_CODE, 200, 200);
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
            
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (WriterException | IOException e) {
            log.error("Error generating QR code: {}", e.getMessage());
            throw new RuntimeException("Error generating QR code", e);
        }
    }
}