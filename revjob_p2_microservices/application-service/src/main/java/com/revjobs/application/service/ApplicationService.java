package com.revjobs.application.service;

import com.revjobs.application.model.Application;
import com.revjobs.application.model.ApplicationStatus;
import com.revjobs.application.repository.ApplicationRepository;
import com.revjobs.application.saga.ApplicationSagaOrchestrator;
import com.revjobs.application.client.NotificationServiceClient;
import com.revjobs.common.exception.BadRequestException;
import com.revjobs.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationSagaOrchestrator sagaOrchestrator;
    private final NotificationServiceClient notificationServiceClient;

    @Transactional
    public Application createApplication(Application application) {
        log.info("Creating application for job: {} by user: {}", 
                application.getJobId(), application.getApplicantId());
        
        // Check if application already exists
        if (applicationRepository.findByApplicantIdAndJobId(
                application.getApplicantId(), application.getJobId()).isPresent()) {
            throw new BadRequestException("You have already applied for this job");
        }
        
        // Save application
        Application saved = applicationRepository.save(application);
        
        // Send email notifications
        try {
            // Send confirmation email to job seeker
            notificationServiceClient.sendApplicationConfirmation(
                saved.getApplicantId(), saved.getJobId());
            
            // Send notification email to recruiter
            notificationServiceClient.sendNewApplicationNotification(
                saved.getJobId(), saved.getApplicantId());
                
            log.info("Email notifications sent for application: {}", saved.getId());
        } catch (Exception e) {
            log.error("Failed to send email notifications for application: {}", saved.getId(), e);
        }
        
        // Start saga asynchronously
        sagaOrchestrator.orchestrateApplicationCreation(saved.getId());
        
        return saved;
    }

    public List<Application> getAllApplications() {
        return applicationRepository.findAll();
    }

    public Application getApplicationById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
    }

    public List<Application> getApplicationsByApplicant(Long applicantId) {
        return applicationRepository.findByApplicantId(applicantId);
    }

    public List<Application> getApplicationsByJob(Long jobId) {
        return applicationRepository.findByJobId(jobId);
    }

    @Transactional
    public Application updateApplicationStatus(Long id, ApplicationStatus status) {
        Application application = getApplicationById(id);
        application.setStatus(status);
        return applicationRepository.save(application);
    }

    @Transactional
    public void deleteApplication(Long id) {
        Application application = getApplicationById(id);
        applicationRepository.delete(application);
    }
}

