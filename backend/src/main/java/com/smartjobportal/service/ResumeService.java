package com.smartjobportal.service;

import com.smartjobportal.dto.ApiResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ResumeService {
    ApiResponse<?> uploadResume(Long userId, MultipartFile file);
    List<String> extractSkills(String resumeText);
    void deleteResume(Long resumeId, Long userId);
}
