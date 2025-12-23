package com.smartjobportal.controller;

import com.smartjobportal.dto.JobDTO;
import com.smartjobportal.dto.ApiResponse;
import com.smartjobportal.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/jobs")
@Tag(name = "Jobs", description = "Job posting management")
@CrossOrigin(origins = "*", maxAge = 3600)
public class JobController {

    @Autowired
    private JobService jobService;

    @GetMapping
    @Operation(summary = "Get all active jobs")
    public ResponseEntity<ApiResponse<?>> getAllJobs() {
        List<JobDTO> jobs = jobService.getAllJobs();
        return new ResponseEntity<>(
                ApiResponse.success("Jobs retrieved successfully", jobs),
                HttpStatus.OK
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get job by ID")
    public ResponseEntity<ApiResponse<?>> getJobById(@PathVariable Long id) {
        JobDTO job = jobService.getJobById(id);
        return new ResponseEntity<>(
                ApiResponse.success("Job retrieved successfully", job),
                HttpStatus.OK
        );
    }

    @PostMapping
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Create a new job posting", security = @SecurityRequirement(name = "bearer-jwt"))
    public ResponseEntity<ApiResponse<?>> createJob(@RequestBody JobDTO jobDTO, Principal principal) {
        // Get recruiter ID from principal
        Long recruiterId = 1L; // In real app, extract from JWT token
        JobDTO createdJob = jobService.createJob(jobDTO, recruiterId);
        return new ResponseEntity<>(
                ApiResponse.success("Job created successfully", createdJob),
                HttpStatus.CREATED
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Update a job posting", security = @SecurityRequirement(name = "bearer-jwt"))
    public ResponseEntity<ApiResponse<?>> updateJob(
            @PathVariable Long id,
            @RequestBody JobDTO jobDTO,
            Principal principal) {
        Long recruiterId = 1L; // In real app, extract from JWT token
        JobDTO updatedJob = jobService.updateJob(id, jobDTO, recruiterId);
        return new ResponseEntity<>(
                ApiResponse.success("Job updated successfully", updatedJob),
                HttpStatus.OK
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Delete a job posting", security = @SecurityRequirement(name = "bearer-jwt"))
    public ResponseEntity<ApiResponse<?>> deleteJob(@PathVariable Long id, Principal principal) {
        Long recruiterId = 1L; // In real app, extract from JWT token
        jobService.deleteJob(id, recruiterId);
        return new ResponseEntity<>(
                ApiResponse.success("Job deleted successfully", null),
                HttpStatus.OK
        );
    }

    @GetMapping("/search")
    @Operation(summary = "Search jobs by keyword")
    public ResponseEntity<ApiResponse<?>> searchJobs(@RequestParam String keyword) {
        List<JobDTO> jobs = jobService.searchJobs(keyword);
        return new ResponseEntity<>(
                ApiResponse.success("Search completed", jobs),
                HttpStatus.OK
        );
    }
}
