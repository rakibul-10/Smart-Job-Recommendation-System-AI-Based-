package com.smartjobportal.service;

import com.smartjobportal.dto.JobRecommendationDTO;
import java.util.List;

public interface RecommendationService {
    List<JobRecommendationDTO> getRecommendations(Long jobSeekerId);
    List<JobRecommendationDTO> getRecommendationsBySkills(Long jobSeekerId);
}
