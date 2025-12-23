package com.smartjobportal.controller;

import com.smartjobportal.dto.JobRecommendationDTO;
import com.smartjobportal.dto.ApiResponse;
import com.smartjobportal.service.RecommendationService;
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
@RequestMapping("/recommendations")
@Tag(name = "Recommendations", description = "Smart job recommendations")
@CrossOrigin(origins = "*", maxAge = 3600)
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    @GetMapping
    @PreAuthorize("hasRole('JOB_SEEKER')")
    @Operation(summary = "Get personalized job recommendations", security = @SecurityRequirement(name = "bearer-jwt"))
    public ResponseEntity<ApiResponse<?>> getRecommendations(Principal principal) {
        Long jobSeekerId = 1L; // In real app, extract from JWT token
        List<JobRecommendationDTO> recommendations = recommendationService.getRecommendations(jobSeekerId);
        return new ResponseEntity<>(
                ApiResponse.success("Recommendations retrieved successfully", recommendations),
                HttpStatus.OK
        );
    }

    @GetMapping("/by-skills")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    @Operation(summary = "Get recommendations based on user skills", security = @SecurityRequirement(name = "bearer-jwt"))
    public ResponseEntity<ApiResponse<?>> getRecommendationsBySkills(Principal principal) {
        Long jobSeekerId = 1L; // In real app, extract from JWT token
        List<JobRecommendationDTO> recommendations = recommendationService.getRecommendationsBySkills(jobSeekerId);
        return new ResponseEntity<>(
                ApiResponse.success("Recommendations retrieved successfully", recommendations),
                HttpStatus.OK
        );
    }
}
