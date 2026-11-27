package com.jobportal.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class AdminRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // ─── Dashboard Stats ───────────────────────────────────────────────────────

    public int getTotalUsers() {
        String sql = "SELECT COUNT(*) FROM users WHERE role = 'STUDENT'";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    public int getTotalEmployers() {
        String sql = "SELECT COUNT(*) FROM users WHERE role = 'EMPLOYER'";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    public int getTotalJobs() {
        String sql = "SELECT COUNT(*) FROM jobs";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    public int getTotalApplications() {
        String sql = "SELECT COUNT(*) FROM applications";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
        return count != null ? count : 0;
    }

    // ─── Users ─────────────────────────────────────────────────────────────────

    public List<Map<String, Object>> getAllStudents() {
        String sql = "SELECT id, name, email, role FROM users WHERE role = 'STUDENT' ORDER BY id DESC";
        return jdbcTemplate.queryForList(sql);
    }

    public void deleteUserById(Long id) {
        jdbcTemplate.update("DELETE FROM applications WHERE user_id = ?", id);
        jdbcTemplate.update("DELETE FROM users WHERE id = ? AND role = 'STUDENT'", id);
    }

    // ─── Employers ─────────────────────────────────────────────────────────────

    public List<Map<String, Object>> getAllEmployers() {
        String sql = "SELECT id, name, email, role FROM users WHERE role = 'EMPLOYER' ORDER BY id DESC";
        return jdbcTemplate.queryForList(sql);
    }

    public void deleteEmployerById(Long id) {
        jdbcTemplate.update(
            "DELETE FROM applications WHERE job_id IN (SELECT id FROM jobs WHERE user_id = ?)", id);
        jdbcTemplate.update("DELETE FROM jobs WHERE user_id = ?", id);
        jdbcTemplate.update("DELETE FROM users WHERE id = ? AND role = 'EMPLOYER'", id);
    }

    // ─── Jobs ──────────────────────────────────────────────────────────────────

    public List<Map<String, Object>> getAllJobs() {
        String sql = "SELECT id, title, description, skills, salary FROM jobs ORDER BY id DESC";
        return jdbcTemplate.queryForList(sql);
    }

    public void deleteJobById(Long id) {
        jdbcTemplate.update("DELETE FROM applications WHERE job_id = ?", id);
        jdbcTemplate.update("DELETE FROM jobs WHERE id = ?", id);
    }

    // ─── Applications ──────────────────────────────────────────────────────────

    public List<Map<String, Object>> getAllApplications() {
        String sql = """
                SELECT a.id, a.status, a.applicant_email,
                       u.name AS applicant_name,
                       j.title AS job_title
                FROM applications a
                JOIN users u ON a.user_id = u.id
                JOIN jobs j ON a.job_id = j.id
                ORDER BY a.id DESC
                """;
        return jdbcTemplate.queryForList(sql);
    }
}