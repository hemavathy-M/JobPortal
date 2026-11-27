package com.jobportal.service;

import com.jobportal.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    @Autowired
    private AdminRepository adminRepository;

    public Map<String, Integer> getDashboardStats() {
        return Map.of(
            "totalUsers",        adminRepository.getTotalUsers(),
            "totalEmployers",    adminRepository.getTotalEmployers(),
            "totalJobs",         adminRepository.getTotalJobs(),
            "totalApplications", adminRepository.getTotalApplications()
        );
    }

    public List<Map<String, Object>> getAllStudents() {
        return adminRepository.getAllStudents();
    }

    public void deleteUser(Long id) {
        adminRepository.deleteUserById(id);
    }

    public List<Map<String, Object>> getAllEmployers() {
        return adminRepository.getAllEmployers();
    }

    public void deleteEmployer(Long id) {
        adminRepository.deleteEmployerById(id);
    }

    public List<Map<String, Object>> getAllJobs() {
        return adminRepository.getAllJobs();
    }

    public void deleteJob(Long id) {
        adminRepository.deleteJobById(id);
    }

    public List<Map<String, Object>> getAllApplications() {
        return adminRepository.getAllApplications();
    }
}