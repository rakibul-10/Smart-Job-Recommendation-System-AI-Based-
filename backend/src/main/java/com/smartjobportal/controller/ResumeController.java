package com.smartjobportal.controller;

import com.smartjobportal.dto.ApiResponse;
import com.smartjobportal.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;

@RestController
@RequestMapping("/resume")
@Tag(name = "Resume", description = "Resume upload and skill extraction")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ResumeController {

    @Autowired
    private ResumeService resumeService;

    @PostMapping("/upload")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    @Operation(summary = "Upload resume and extract skills", security = @SecurityRequirement(name = "bearer-jwt"))
    public ResponseEntity<ApiResponse<?>> uploadResume(
            @RequestParam("file") MultipartFile file,
            Principal principal) {
        Long userId = 1L; // In real app, extract from JWT token
        ApiResponse<?> response = resumeService.uploadResume(userId, file);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/{resumeId}")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    @Operation(summary = "Delete resume", security = @SecurityRequirement(name = "bearer-jwt"))
    public ResponseEntity<ApiResponse<?>> deleteResume(
            @PathVariable Long resumeId,
            Principal principal) {
        Long userId = 1L; // In real app, extract from JWT token
        resumeService.deleteResume(resumeId, userId);
        return new ResponseEntity<>(
                ApiResponse.success("Resume deleted successfully", null),
                HttpStatus.OK
        );
    }
}
