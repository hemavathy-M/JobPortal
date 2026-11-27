package com.jobportal.service;

import com.jobportal.model.Application;
import com.jobportal.model.Job;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Optional;

@Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private EmailService emailService;

    @Value("${app.resume.upload-dir:uploads/resumes}")
    private String uploadDir;

    public void applyForJob(Long jobId, String name, String email,
                            String coverLetter, MultipartFile resumeFile) throws IOException {

        // ✅ FIXED - use your existing JDBC findById directly
        Job job = jobRepository.findById(jobId);

        if (job == null) {
            throw new RuntimeException("Job not found: " + jobId);
        }

        Application application = new Application();
        application.setApplicantName(name);
        application.setApplicantEmail(email);
        application.setCoverLetter(coverLetter);
        application.setJob(job);
        application.setStatus("PENDING");

        if (resumeFile != null && !resumeFile.isEmpty()) {
            String savedFilename = saveResumeFile(resumeFile, name);
            application.setResumePath(savedFilename);
        }

        applicationRepository.save(application);

        // Send confirmation email
        String subject = "Application Submitted";
        String body = "You have successfully applied for " + job.getTitle();
        emailService.sendEmail(email, subject, body);
    }

    private String saveResumeFile(MultipartFile file, String applicantName) throws IOException {
        Path dirPath = Paths.get(uploadDir);
        if (!Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String safeName = applicantName.replaceAll("[^a-zA-Z0-9]", "_").toLowerCase();
        String uniqueFilename = safeName + "_" + System.currentTimeMillis() + extension;

        Path filePath = dirPath.resolve(uniqueFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return uniqueFilename;
    }

    public List<Application> getAllApplications() {
        return applicationRepository.findAll();
    }

    public List<Application> getApplicationsByJob(Long jobId) {
        return applicationRepository.findByJobId(jobId);
    }

    public List<Application> getApplicationsByEmail(String email) {
        return applicationRepository.findByApplicantEmail(email);
    }

    public void updateStatus(Long id, String status) {
        Optional<Application> optional = applicationRepository.findById(id);

        if (optional.isPresent()) {
            Application application = optional.get();
            application.setStatus(status);
            applicationRepository.save(application);

            if (application.getJob() != null) {
                String jobTitle = application.getJob().getTitle();
                String subject = "Application Status Update";
                String body;

                if ("SELECTED".equals(status)) {
                    body = "Congratulations! You have been selected for " + jobTitle;
                } else {
                    body = "We regret to inform you that you were not selected for " + jobTitle;
                }

                emailService.sendEmail(application.getApplicantEmail(), subject, body);
            }
        }
    }
}