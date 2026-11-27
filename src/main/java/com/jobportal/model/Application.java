package com.jobportal.model;

import jakarta.persistence.*;

@Entity
@Table(name = "applications")
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String applicantName;
    private String applicantEmail;
    private String coverLetter;
    private String resumePath;
    private String status = "PENDING"; // ✅ Clean field name (no underscores)

    @ManyToOne(fetch = FetchType.EAGER) // ✅ EAGER loads Job immediately
    @JoinColumn(name = "job_id")
    private Job job;

    // ── Constructors ──────────────────────────────────────────────────────────

    public Application() {}

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getApplicantName() { return applicantName; }
    public void setApplicantName(String applicantName) { this.applicantName = applicantName; }

    public String getApplicantEmail() { return applicantEmail; }
    public void setApplicantEmail(String applicantEmail) { this.applicantEmail = applicantEmail; }

    public String getCoverLetter() { return coverLetter; }
    public void setCoverLetter(String coverLetter) { this.coverLetter = coverLetter; }

    public String getResumePath() { return resumePath; }
    public void setResumePath(String resumePath) { this.resumePath = resumePath; }

    public String getStatus() { return status; }        // ✅ ADDED - was missing!
    public void setStatus(String status) { this.status = status; } // ✅ ADDED - was missing!

    public Job getJob() { return job; }
    public void setJob(Job job) { this.job = job; }
}