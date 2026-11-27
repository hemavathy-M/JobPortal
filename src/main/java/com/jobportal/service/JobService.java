package com.jobportal.service;

import com.jobportal.model.Job;
import com.jobportal.repository.JobRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class JobService {

    @Autowired
    private JobRepository repo;

    public List<Job> getJobs() {
        return repo.getJobs();
    }

    public void saveJob(Job job) {
        repo.saveJob(job);
    }

    public void deleteJob(Long jobId) {
        repo.deleteJob(jobId.intValue());
    }

    public List<Map<String, Object>> getMyApplications(int userId) {
        return repo.getApplicationsByUser(userId);
    }

    public List<Map<String, Object>> getApplicants(int jobId) {
        return repo.getApplicantsByJob(jobId);
    }

    public void changeStatus(int appId, String status) {
        repo.updateStatus(appId, status);
    }

    public Integer getUserId(String email, String password) {
        return repo.getUserId(email, password);
    }

    public String getUserRole(int userId) {
        return repo.getUserRole(userId);
    }
}