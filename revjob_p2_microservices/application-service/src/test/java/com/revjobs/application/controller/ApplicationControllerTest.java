package com.revjobs.application.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.revjobs.application.model.Application;
import com.revjobs.application.model.ApplicationStatus;
import com.revjobs.application.service.ApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ApplicationController.class)
class ApplicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ApplicationService applicationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createApplication_ShouldReturnCreated() throws Exception {
        Application application = new Application();
        application.setId(1L);
        application.setApplicantId(1L);
        application.setJobId(1L);

        when(applicationService.createApplication(any(Application.class))).thenReturn(application);

        mockMvc.perform(post("/applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(application)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Application submitted successfully"));
    }

    @Test
    void getAllApplications_ShouldReturnList() throws Exception {
        Application app1 = new Application();
        app1.setId(1L);
        Application app2 = new Application();
        app2.setId(2L);

        List<Application> applications = Arrays.asList(app1, app2);
        when(applicationService.getAllApplications()).thenReturn(applications);

        mockMvc.perform(get("/applications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void getApplicationById_ShouldReturnApplication() throws Exception {
        Application application = new Application();
        application.setId(1L);

        when(applicationService.getApplicationById(anyLong())).thenReturn(application);

        mockMvc.perform(get("/applications/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));
    }
}