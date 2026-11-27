package com.jobportal.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
public class AuthController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // =========================================================================
    // ALL METHODS BELOW ARE UNCHANGED — DO NOT MODIFY
    // =========================================================================

    // 🔹 LOGIN PAGE
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // 🔹 LOGIN LOGIC (FIXED)
    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session) {
        String sql = "SELECT * FROM users WHERE email=? AND password=?";
        List<Map<String, Object>> users = jdbcTemplate.queryForList(sql, email, password);
        if (!users.isEmpty()) {
            session.setAttribute("userId", users.get(0).get("id"));
            String role = users.get(0).get("role").toString();
            session.setAttribute("role", role);
            System.out.println("LOGIN ROLE = " + role);
            if (role.equalsIgnoreCase("ADMIN")) {
                return "redirect:/admin/dashboard";
            } else if (role.equalsIgnoreCase("EMPLOYER")) {
                return "redirect:/dashboard";
            } else {
                return "redirect:/jobs";
            }
        } else {
            return "redirect:/login?error";
        }
    }

    // 🔹 LOGOUT
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // 🔹 REGISTER PAGE
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    // 🔹 REGISTER LOGIC (original — kept unchanged)
    @PostMapping("/register")
    public String register(@RequestParam String name,
                           @RequestParam String email,
                           @RequestParam String password) {
        String sql = "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, name, email, password, "STUDENT");
        return "redirect:/login";
    }

    // =========================================================================
    // ✅ NEW ENDPOINT — called by register.html AFTER OTP is verified
    //
    // The register form no longer calls /register directly.
    // Instead, the JS verifies OTP first, then calls this endpoint with
    // the full user data as JSON. This saves the user to the database
    // only after email verification is confirmed.
    // =========================================================================

    @ResponseBody
    @PostMapping("/register/complete")
    public ResponseEntity<Map<String, String>> registerComplete(
            @RequestBody Map<String, String> body) {

        String name     = body.get("name");
        String email    = body.get("email");
        String password = body.get("password");
        String role     = body.get("role");

        // Basic server-side validation
        if (name == null || name.isBlank() ||
            email == null || email.isBlank() ||
            password == null || password.isBlank() ||
            role == null || role.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "All fields are required."));
        }

        // Check if email already registered
        String checkSql = "SELECT COUNT(*) FROM users WHERE email = ?";
        int count = jdbcTemplate.queryForObject(checkSql, Integer.class, email);
        if (count > 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "This email is already registered."));
        }

        // Save user to database
        String insertSql = "INSERT INTO users (name, email, password, role) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(insertSql, name, email, password, role);

        return ResponseEntity.ok(Map.of("message", "Account created successfully."));
    }
}