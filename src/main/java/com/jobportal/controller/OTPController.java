package com.jobportal.controller;

import com.jobportal.service.OTPService;
import com.jobportal.service.OTPService.OTPResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * OTPController — Serves the OTP page + two REST endpoints.
 *
 *   GET  /otp          → opens otp-verify.html in browser / phone
 *   POST /otp/send     → generates and emails an OTP
 *   POST /otp/verify   → checks whether the submitted OTP is valid
 */
@Controller
@RequestMapping("/otp")
public class OTPController {

    @Autowired
    private OTPService otpService;

    // =========================================================================
    // GET /otp  →  serves the HTML page (works in browser AND phone)
    // =========================================================================

    @GetMapping
    public String otpPage() {
        return "otp-verify";   // maps to templates/otp-verify.html
    }

    // =========================================================================
    // POST /otp/send
    // =========================================================================

    @ResponseBody
    @PostMapping("/send")
    public ResponseEntity<Map<String, String>> sendOTP(@RequestBody Map<String, String> request) {

        String email = request.get("email");

        if (email == null || email.trim().isEmpty()) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("message", "Email is required"));
        }

        otpService.generateAndSendOTP(email.trim());

        return ResponseEntity.ok(Map.of("message", "OTP sent successfully"));
    }

    // =========================================================================
    // POST /otp/verify
    // =========================================================================

    @ResponseBody
    @PostMapping("/verify")
    public ResponseEntity<Map<String, String>> verifyOTP(@RequestBody Map<String, String> request) {

        String email = request.get("email");
        String otp   = request.get("otp");

        if (email == null || email.trim().isEmpty() ||
            otp   == null || otp.trim().isEmpty()) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("message", "Email and OTP are required"));
        }

        OTPResult result = otpService.verifyOTP(email.trim(), otp.trim());

        return switch (result) {
            case SUCCESS -> ResponseEntity.ok(
                    Map.of("message", "OTP verified successfully"));
            case EXPIRED -> ResponseEntity.badRequest().body(
                    Map.of("message", "OTP has expired. Please request a new one."));
            case INVALID -> ResponseEntity.badRequest().body(
                    Map.of("message", "Invalid OTP. Please try again."));
        };
    }
}