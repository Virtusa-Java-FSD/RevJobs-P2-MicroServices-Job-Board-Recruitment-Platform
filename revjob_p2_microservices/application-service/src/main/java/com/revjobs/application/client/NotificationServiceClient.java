package com.revjobs.application.client;

import com.revjobs.common.dto.ApiResponse;
import com.revjobs.common.event.NotificationEvent;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "notification-service")
public interface NotificationServiceClient {
    
    @PostMapping("/notifications/send")
    ApiResponse<Void> sendNotification(@RequestBody NotificationEvent event);
    
    @PostMapping("/notifications/application-confirmation")
    ApiResponse<Void> sendApplicationConfirmation(
        @RequestParam Long applicantId, 
        @RequestParam Long jobId);
    
    @PostMapping("/notifications/new-application")
    ApiResponse<Void> sendNewApplicationNotification(
        @RequestParam Long jobId, 
        @RequestParam Long applicantId);
}

