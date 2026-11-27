package com.jobportal.controller;

import com.jobportal.model.Application;
import com.jobportal.model.Job;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Controller
public class JobController {

    @Autowired
    private JobService jobService;

    @Autowired
    private ApplicationService applicationService;

    @Value("${app.resume.upload-dir:uploads/resumes}")
    private String uploadDir;

    // ── DASHBOARD ─────────────────────────────

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        List<Job> jobs = jobService.getJobs();
        List<Application> allApps = applicationService.getAllApplications();

        long resumeCount = allApps.stream()
                .filter(a -> a.getResumePath() != null && !a.getResumePath().isBlank())
                .count();

        // ✅ Selected and Rejected counts
        long selectedCount = allApps.stream()
                .filter(a -> "SELECTED".equals(a.getStatus()))
                .count();

        long rejectedCount = allApps.stream()
                .filter(a -> "REJECTED".equals(a.getStatus()))
                .count();

        model.addAttribute("jobs", jobs);
        model.addAttribute("totalApplications", allApps.size());
        model.addAttribute("resumeCount", resumeCount);
        model.addAttribute("selectedCount", selectedCount);
        model.addAttribute("rejectedCount", rejectedCount);

        return "dashboard";
    }

    // ── SHOW JOBS ─────────────────────────────

    @GetMapping("/jobs")
    public String showJobs(Model model, Authentication auth) {
        model.addAttribute("jobs", jobService.getJobs());
        model.addAttribute("username", auth != null ? auth.getName() : "");
        return "jobs";
    }

    // ── ADD JOB ─────────────────────────────

    @GetMapping("/add-job")
    public String showAddJobForm() {
        return "add-job";
    }

    @PostMapping("/saveJob")
    public String saveJob(@ModelAttribute Job job) {
        jobService.saveJob(job);
        return "redirect:/dashboard";
    }

    @GetMapping("/deleteJob/{id}")
    public String deleteJob(@PathVariable Long id) {
        jobService.deleteJob(id);
        return "redirect:/dashboard";
    }

    // ── APPLY JOB ─────────────────────────────

    @PostMapping("/apply/{jobId}")
    public String applyForJob(
            @PathVariable Long jobId,
            @RequestParam("applicantName") String name,
            @RequestParam("applicantEmail") String email,
            @RequestParam(value = "coverLetter", required = false, defaultValue = "") String coverLetter,
            @RequestParam(value = "resume", required = false) MultipartFile resume) {

        try {
            applicationService.applyForJob(jobId, name, email, coverLetter, resume);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "redirect:/my-applications?email=" + email;
    }

    // ── STUDENT APPLICATIONS ─────────────────────────────

    @GetMapping("/my-applications")
    public String myApplications(@RequestParam(required = false) String email, Model model) {
        if (email != null && !email.isBlank()) {
            model.addAttribute("applications", applicationService.getApplicationsByEmail(email));
            model.addAttribute("email", email);
        }
        return "applications";
    }

    // ── APPLICANTS ─────────────────────────────

    @GetMapping("/applicants/{jobId}")
    public String viewApplicants(@PathVariable Long jobId, Model model) {

        try {
            List<Application> applicants = applicationService.getApplicationsByJob(jobId);

            if (applicants == null) {
                applicants = List.of();
            }

            model.addAttribute("applicants", applicants);
            model.addAttribute("jobId", jobId);

        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("applicants", List.of());
            model.addAttribute("error", "Error loading applicants");
        }

        return "applicants";
    }

    // ── RESUME VIEW ─────────────────────────────

    @GetMapping("/resumes/{filename:.+}")
    public ResponseEntity<Resource> serveResume(@PathVariable String filename) {

        try {
            Path filePath = Paths.get(uploadDir).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists() || !resource.isReadable()) {
                return ResponseEntity.notFound().build();
            }

            String contentType = "application/octet-stream";

            if (filename.toLowerCase().endsWith(".pdf")) {
                contentType = "application/pdf";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // ── UPDATE STATUS ─────────────────────────────

    @GetMapping("/update-status/{id}/{status}")
    public String updateApplicationStatus(@PathVariable Long id,
                                          @PathVariable String status,
                                          @RequestParam Long jobId) {

        applicationService.updateStatus(id, status);
        return "redirect:/applicants/" + jobId;
    }
}