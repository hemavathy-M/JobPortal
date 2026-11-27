package com.jobportal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/chatbot")
public class ChatbotController {

    @PostMapping("/ask")
    public ResponseEntity<Map<String, String>> ask(@RequestBody Map<String, String> request) {
        String message = request.getOrDefault("message", "").trim().toLowerCase();
        String reply = getReply(message);

        Map<String, String> response = new HashMap<>();
        response.put("reply", reply);
        return ResponseEntity.ok(response);
    }

    private String getReply(String message) {

        // ── Greetings ──────────────────────────────────────────────────────────
        if (matches(message, "hello", "hi", "hey", "greetings", "good morning",
                "good afternoon", "good evening", "howdy")) {
            return "👋 Hello! Welcome to JobPortal. I'm your assistant. You can ask me about jobs, "
                    + "how to apply, account help, or anything about this platform. How can I help you today?";
        }

        if (matches(message, "how are you", "how r u", "what's up", "whats up")) {
            return "I'm doing great, thanks for asking! 😊 I'm here to help you navigate JobPortal. "
                    + "What would you like to know?";
        }

        // ── Job Search ─────────────────────────────────────────────────────────
        if (matches(message, "find job", "search job", "job search", "looking for job",
                "browse job", "available job", "job listing", "job openings", "jobs")) {
            return "🔍 To find jobs:\n"
                    + "1. Click <b>Jobs</b> in the top navigation bar.\n"
                    + "2. Use filters to narrow by title, location, or type.\n"
                    + "3. Click any job card to view full details.\n"
                    + "Need help with something more specific?";
        }

        if (matches(message, "apply", "apply job", "how to apply", "job application",
                "submit application")) {
            return "📝 To apply for a job:\n"
                    + "1. Go to <b>Jobs</b> and open the job you want.\n"
                    + "2. Click the <b>Apply Now</b> button.\n"
                    + "3. Fill in the application form and submit.\n"
                    + "You can track your applications in <b>My Applications</b> on your dashboard.";
        }

        // ⭐⭐⭐⭐⭐ THIS IS THE ONLY UPDATED BLOCK ⭐⭐⭐⭐⭐
        if (matches(message, "my application", "application status", "track application",
                "check application", "applied jobs",
                "selection", "selected", "result", "status")) {
            return "📋 To check your application or selection status:\n"
                    + "1. Log in to your account.\n"
                    + "2. Go to your <b>Dashboard</b>.\n"
                    + "3. Click <b>My Applications</b>.\n"
                    + "You will see whether your application is <b>Selected</b>, <b>Rejected</b>, or <b>Pending</b>.";
        }
        // ⭐⭐⭐⭐⭐ END OF UPDATE ⭐⭐⭐⭐⭐

        // ── Account & Auth ─────────────────────────────────────────────────────
        if (matches(message, "register", "sign up", "create account", "new account",
                "how to register")) {
            return "✅ To create an account:\n"
                    + "1. Click <b>Register</b> on the top-right of the page.\n"
                    + "2. Fill in your name, email, and password.\n"
                    + "3. Select your role (Job Seeker or Employer).\n"
                    + "4. Click <b>Submit</b> — you're all set!";
        }

        if (matches(message, "login", "log in", "sign in", "forgot password",
                "reset password", "can't login", "cannot login")) {
            return "🔐 To log in:\n"
                    + "1. Click <b>Login</b> on the navigation bar.\n"
                    + "2. Enter your registered email and password.\n"
                    + "3. Click <b>Login</b>.\n\n"
                    + "Forgot your password? Use the <b>Forgot Password</b> link on the login page.";
        }

        if (matches(message, "logout", "log out", "sign out")) {
            return "👋 To log out, click your profile name on the top-right and select <b>Logout</b>. "
                    + "Your session will be ended safely.";
        }

        if (matches(message, "profile", "update profile", "edit profile", "my profile",
                "change details")) {
            return "👤 To update your profile:\n"
                    + "1. Log in and go to your <b>Dashboard</b>.\n"
                    + "2. Click <b>Edit Profile</b>.\n"
                    + "3. Update your details and click <b>Save</b>.";
        }

        // ── Employer ───────────────────────────────────────────────────────────
        if (matches(message, "post job", "add job", "create job", "employer", "hire",
                "recruit", "post a job")) {
            return "🏢 Employers can post jobs by:\n"
                    + "1. Logging in with an Employer account.\n"
                    + "2. Going to <b>Dashboard → Add Job</b>.\n"
                    + "3. Filling in job title, description, location, and salary.\n"
                    + "4. Clicking <b>Post Job</b>.";
        }

        if (matches(message, "view applicants", "see applicants", "who applied",
                "applicant list", "manage applicants")) {
            return "📊 To view applicants for your job postings:\n"
                    + "1. Log in as an Employer.\n"
                    + "2. Go to <b>Dashboard → My Jobs</b>.\n"
                    + "3. Click on a job to see all applicants.";
        }

        // ── Admin ──────────────────────────────────────────────────────────────
        if (matches(message, "admin", "admin panel", "admin dashboard", "admin access")) {
            return "🔧 The Admin panel is accessible only to users with Administrator roles. "
                    + "Admins can manage users, jobs, employers, and applications. "
                    + "If you need admin access, contact the system administrator.";
        }

        // ── Dashboard ─────────────────────────────────────────────────────────
        if (matches(message, "dashboard", "my dashboard", "home page", "portal home")) {
            return "🏠 Your Dashboard is your central hub. After logging in, you'll see:\n"
                    + "• Recommended jobs\n"
                    + "• Your recent applications\n"
                    + "• Notifications\n"
                    + "• Quick links to search and apply.";
        }

        // ── Contact & Support ──────────────────────────────────────────────────
        if (matches(message, "contact", "support", "help", "contact us",
                "customer support", "reach out")) {
            return "📞 Need further help? You can:\n"
                    + "• Email us at <b>support@jobportal.com</b>\n"
                    + "• Use the <b>Contact Us</b> page in the footer.\n"
                    + "Our support team typically responds within 24 hours.";
        }

        // ── Thanks ─────────────────────────────────────────────────────────────
        if (matches(message, "thank", "thanks", "thank you", "thx", "ty", "great", "awesome")) {
            return "😊 You're welcome! Is there anything else I can help you with?";
        }

        // ── Bye ────────────────────────────────────────────────────────────────
        if (matches(message, "bye", "goodbye", "see you", "exit", "quit", "close")) {
            return "👋 Goodbye! Have a great day. Come back anytime you need help. Best of luck with your job search! 🚀";
        }

        // ── Default Fallback ───────────────────────────────────────────────────
        return "🤖 I'm not sure I understood that. Here are some things I can help you with:\n"
                + "• <b>Find Jobs</b>\n"
                + "• <b>Apply</b>\n"
                + "• <b>Register / Login</b>\n"
                + "• <b>Post a Job</b>\n"
                + "• <b>Track Applications</b>\n\n"
                + "Try asking one of the above! 😊";
    }

    private boolean matches(String message, String... keywords) {
        for (String keyword : keywords) {
            if (message.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}