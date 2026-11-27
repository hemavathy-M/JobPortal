package com.jobportal.repository;

import com.jobportal.model.Job;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class JobRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 🔹 GET ALL JOBS
    public List<Job> getJobs() {
        String sql = "SELECT * FROM jobs";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Job job = new Job();
            job.setId(rs.getLong("id"));
            job.setTitle(rs.getString("title"));
            job.setDescription(rs.getString("description"));
            job.setSkills(rs.getString("skills"));
            job.setSalary(rs.getDouble("salary"));
            return job;
        });
    }

    // 🔹 SAVE JOB
    public void saveJob(Job job) {
        String sql = "INSERT INTO jobs (title, description, skills, salary) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                job.getTitle(),
                job.getDescription(),
                job.getSkills(),
                job.getSalary());
    }

    // 🔹 DELETE JOB
    public void deleteJob(int jobId) {
        jdbcTemplate.update("DELETE FROM applications WHERE job_id=?", jobId);
        jdbcTemplate.update("DELETE FROM jobs WHERE id=?", jobId);
    }

    // 🔹 FIND JOB BY ID
    public Job findById(Long jobId) {
        String sql = "SELECT * FROM jobs WHERE id=?";

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
            Job job = new Job();
            job.setId(rs.getLong("id"));
            job.setTitle(rs.getString("title"));
            job.setDescription(rs.getString("description"));
            job.setSkills(rs.getString("skills"));
            job.setSalary(rs.getDouble("salary"));
            return job;
        }, jobId);
    }

    // 🔹 APPLY JOB
    public void applyJob(int userId, int jobId) {
        String sql = "INSERT INTO applications (user_id, job_id, status) VALUES (?, ?, 'APPLIED')";
        jdbcTemplate.update(sql, userId, jobId);
    }

    // 🔹 GET APPLIED JOB IDS
    public List<Integer> getAppliedJobIds(int userId) {
        String sql = "SELECT job_id FROM applications WHERE user_id=?";
        return jdbcTemplate.queryForList(sql, Integer.class, userId);
    }

    // 🔹 GET USER EMAIL
    public String getUserEmail(int userId) {
        return jdbcTemplate.queryForObject(
                "SELECT email FROM users WHERE id=?",
                String.class,
                userId
        );
    }

    // 🔹 GET JOB TITLE
    public String getJobTitle(int jobId) {
        return jdbcTemplate.queryForObject(
                "SELECT title FROM jobs WHERE id=?",
                String.class,
                jobId
        );
    }

    // 🔹 USER APPLICATIONS
    public List<Map<String, Object>> getApplicationsByUser(int userId) {
        String sql = "SELECT j.title, a.status " +
                     "FROM applications a " +
                     "JOIN jobs j ON a.job_id = j.id " +
                     "WHERE a.user_id=?";
        return jdbcTemplate.queryForList(sql, userId);
    }

    // 🔹 ADMIN VIEW APPLICANTS
    public List<Map<String, Object>> getApplicantsByJob(int jobId) {
        String sql = "SELECT u.name, u.email, a.status " +
                     "FROM applications a " +
                     "JOIN users u ON a.user_id = u.id " +
                     "WHERE a.job_id=?";
        return jdbcTemplate.queryForList(sql, jobId);
    }

    // 🔹 UPDATE APPLICATION STATUS
    public void updateStatus(int appId, String status) {
        String sql = "UPDATE applications SET status=? WHERE id=?";
        jdbcTemplate.update(sql, status, appId);
    }

    // 🔹 LOGIN - GET USER ID
    public Integer getUserId(String email, String password) {
        String sql = "SELECT id FROM users WHERE email=? AND password=?";
        try {
            return jdbcTemplate.queryForObject(sql, Integer.class, email, password);
        } catch (Exception e) {
            return null;
        }
    }

    // 🔹 LOGIN - GET ROLE
    public String getUserRole(int userId) {
        String sql = "SELECT role FROM users WHERE id=?";
        return jdbcTemplate.queryForObject(sql, String.class, userId);
    }
}