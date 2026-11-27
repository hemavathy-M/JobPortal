package com.jobportal.controller;

import com.jobportal.service.AdminService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    // ─── Session Guard ─────────────────────────────────────────────────────────
    private boolean isAdmin(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return "ADMIN".equalsIgnoreCase(role);
    }

    // ─── Dashboard ─────────────────────────────────────────────────────────────
    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("stats", adminService.getDashboardStats());
        model.addAttribute("adminName", session.getAttribute("name"));
        return "admin-dashboard";
    }

    // ─── Users ─────────────────────────────────────────────────────────────────
    @GetMapping("/users")
    public String manageUsers(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("users", adminService.getAllStudents());
        model.addAttribute("adminName", session.getAttribute("name"));
        return "admin-users";
    }

    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        adminService.deleteUser(id);
        return "redirect:/admin/users";
    }

    // ─── Employers ─────────────────────────────────────────────────────────────
    @GetMapping("/employers")
    public String manageEmployers(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("employers", adminService.getAllEmployers());
        model.addAttribute("adminName", session.getAttribute("name"));
        return "admin-employers";
    }

    @PostMapping("/employers/delete/{id}")
    public String deleteEmployer(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        adminService.deleteEmployer(id);
        return "redirect:/admin/employers";
    }

    // ─── Jobs ──────────────────────────────────────────────────────────────────
    @GetMapping("/jobs")
    public String manageJobs(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("jobs", adminService.getAllJobs());
        model.addAttribute("adminName", session.getAttribute("name"));
        return "admin-jobs";
    }

    @PostMapping("/jobs/delete/{id}")
    public String deleteJob(@PathVariable Long id, HttpSession session) {
        if (!isAdmin(session)) return "redirect:/login";
        adminService.deleteJob(id);
        return "redirect:/admin/jobs";
    }

    // ─── Applications ──────────────────────────────────────────────────────────
    @GetMapping("/applications")
    public String viewApplications(HttpSession session, Model model) {
        if (!isAdmin(session)) return "redirect:/login";
        model.addAttribute("applications", adminService.getAllApplications());
        model.addAttribute("adminName", session.getAttribute("name"));
        return "admin-applications";
    }
}