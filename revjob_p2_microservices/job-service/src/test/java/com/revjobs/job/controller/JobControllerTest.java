package com.revjobs.job.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.revjobs.job.model.Job;
import com.revjobs.job.service.JobService;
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

@WebMvcTest(JobController.class)
class JobControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JobService jobService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createJob_ShouldReturnCreated() throws Exception {
        Job job = new Job();
        job.setId(1L);
        job.setTitle("Software Engineer");
        job.setCompanyName("Tech Corp");

        when(jobService.createJob(any(Job.class))).thenReturn(job);

        mockMvc.perform(post("/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(job)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Job created successfully"));
    }

    @Test
    void getAllJobs_ShouldReturnJobList() throws Exception {
        Job job1 = new Job();
        job1.setId(1L);
        job1.setTitle("Software Engineer");
        
        Job job2 = new Job();
        job2.setId(2L);
        job2.setTitle("Data Analyst");

        List<Job> jobs = Arrays.asList(job1, job2);
        when(jobService.getAllJobs()).thenReturn(jobs);

        mockMvc.perform(get("/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void getJobById_ShouldReturnJob() throws Exception {
        Job job = new Job();
        job.setId(1L);
        job.setTitle("Software Engineer");

        when(jobService.getJobById(anyLong())).thenReturn(job);

        mockMvc.perform(get("/jobs/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));
    }
}