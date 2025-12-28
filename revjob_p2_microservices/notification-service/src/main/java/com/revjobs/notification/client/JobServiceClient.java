package com.revjobs.notification.client;

import com.revjobs.common.dto.ApiResponse;
import org.springframework.stereotype.Component;

@Component
public class JobServiceClient {
    
    public ApiResponse<Job> getJobById(Long id) {
        // Fallback implementation
        Job job = new Job();
        job.setId(id);
        job.setTitle("Job Title");
        job.setCompanyName("Company Name");
        job.setLocation("Location");
        job.setRecruiterId(1L);
        return ApiResponse.success(job);
    }
    
    public static class Job {
        private Long id;
        private String title;
        private String companyName;
        private String location;
        private Long recruiterId;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getCompanyName() { return companyName; }
        public void setCompanyName(String companyName) { this.companyName = companyName; }
        public String getLocation() { return location; }
        public void setLocation(String location) { this.location = location; }
        public Long getRecruiterId() { return recruiterId; }
        public void setRecruiterId(Long recruiterId) { this.recruiterId = recruiterId; }
    }
}