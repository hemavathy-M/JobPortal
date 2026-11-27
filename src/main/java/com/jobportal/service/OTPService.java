package com.jobportal.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

/**
 * OTPService — Handles OTP generation, storage, verification, and expiry.
 *
 * STORAGE  : In-memory ConcurrentHashMap (no database needed)
 * EXPIRY   : 5 minutes from generation time
 * FORMAT   : 6-digit numeric OTP (e.g. "483920")
 *
 * This service is self-contained and DOES NOT modify any existing service.
 * It reuses the existing EmailService bean to send emails.
 */
@Service
public class OTPService {

    // ── Inner record to hold OTP + its expiry timestamp ──────────────────────

    private static class OTPEntry {
        final String otp;
        final LocalDateTime expiresAt;

        OTPEntry(String otp) {
            this.otp = otp;
            // OTP is valid for 5 minutes from now
            this.expiresAt = LocalDateTime.now().plusMinutes(5);
        }

        boolean isExpired() {
            return LocalDateTime.now().isAfter(expiresAt);
        }
    }

    // ── In-memory store: email → OTPEntry ────────────────────────────────────
    // ConcurrentHashMap is thread-safe (safe for multiple users at once)

    private final Map<String, OTPEntry> otpStore = new ConcurrentHashMap<>();

    // ── Reuse existing EmailService (no new email setup needed) ──────────────

    @Autowired
    private EmailService emailService;

    // ── Random number generator ───────────────────────────────────────────────

    private final Random random = new Random();

    // =========================================================================
    // PUBLIC METHODS
    // =========================================================================

    /**
     * Generates a 6-digit OTP, stores it, and emails it to the user.
     *
     * @param email  the recipient's email address
     */
    public void generateAndSendOTP(String email) {
        String otp = generateSixDigitOTP();

        // Store (or overwrite old OTP for this email)
        otpStore.put(email, new OTPEntry(otp));

        // Build email content
        String subject = "Your JobPortal OTP Code";
        String body    = buildEmailBody(otp);

        // Send using your existing EmailService
        emailService.sendEmail(email, subject, body);
    }

    /**
     * Verifies the OTP entered by the user.
     *
     * @param email  the user's email
     * @param otp    the OTP entered by the user
     * @return OTPResult enum describing the outcome
     */
    public OTPResult verifyOTP(String email, String otp) {
        OTPEntry entry = otpStore.get(email);

        // Case 1: No OTP was ever sent for this email
        if (entry == null) {
            return OTPResult.INVALID;
        }

        // Case 2: OTP has expired
        if (entry.isExpired()) {
            otpStore.remove(email);   // clean up
            return OTPResult.EXPIRED;
        }

        // Case 3: OTP doesn't match
        if (!entry.otp.equals(otp)) {
            return OTPResult.INVALID;
        }

        // Case 4: OTP is correct and not expired — success!
        otpStore.remove(email);       // one-time use: delete after success
        return OTPResult.SUCCESS;
    }

    // =========================================================================
    // PRIVATE HELPERS
    // =========================================================================

    /**
     * Generates a 6-digit OTP as a zero-padded string.
     * e.g. 7 → "000007",  483920 → "483920"
     */
    private String generateSixDigitOTP() {
        int number = random.nextInt(1_000_000);   // 0 to 999999
        return String.format("%06d", number);
    }

    /**
     * Builds a clean plain-text email body.
     */
    private String buildEmailBody(String otp) {
        return "Hello,\n\n"
             + "Your JobPortal verification code is:\n\n"
             + "  " + otp + "\n\n"
             + "This code expires in 5 minutes.\n"
             + "If you didn't request this, please ignore this email.\n\n"
             + "— The JobPortal Team";
    }

    // =========================================================================
    // RESULT ENUM
    // =========================================================================

    /**
     * Represents the three possible outcomes of an OTP verification attempt.
     */
    public enum OTPResult {
        SUCCESS,   // OTP matched and is not expired
        EXPIRED,   // OTP existed but the 5-minute window has passed
        INVALID    // OTP doesn't exist or doesn't match
    }
}