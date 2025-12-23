package com.smartjobportal.service.impl;

import com.smartjobportal.dto.JobDTO;
import com.smartjobportal.dto.JobRecommendationDTO;
import com.smartjobportal.entity.Job;
import com.smartjobportal.entity.User;
import com.smartjobportal.exception.ResourceNotFoundException;
import com.smartjobportal.repository.JobRepository;
import com.smartjobportal.repository.UserRepository;
import com.smartjobportal.service.RecommendationService;
import com.smartjobportal.service.matching.MatchingEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RecommendationServiceImpl implements RecommendationService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private MatchingEngine matchingEngine;

    @Autowired
    private JobServiceImpl jobService;

    @Override
    public List<JobRecommendationDTO> getRecommendations(Long jobSeekerId) {
        User jobSeeker = userRepository.findById(jobSeekerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<Job> activeJobs = jobRepository.findByActiveTrue();

        return activeJobs.stream()
                .map(job -> buildRecommendation(jobSeeker, job))
                .filter(rec -> rec.getMatchingScore() > 0.0)
                .sorted((a, b) -> Double.compare(b.getMatchingScore(), a.getMatchingScore()))
                .collect(Collectors.toList());
    }

    @Override
    public List<JobRecommendationDTO> getRecommendationsBySkills(Long jobSeekerId) {
        return getRecommendations(jobSeekerId);
    }

    private JobRecommendationDTO buildRecommendation(User jobSeeker, Job job) {
        double matchingScore = matchingEngine.calculateMatchingScore(jobSeeker, job);
        List<String> matchedSkills = matchingEngine.getMatchedSkills(jobSeeker, job);
        List<String> missingSkills = matchingEngine.getMissingSkills(jobSeeker, job);

        int totalSkills = matchedSkills.size() + missingSkills.size();
        int matchingPercentage = totalSkills > 0 ? (int) ((matchedSkills.size() / (double) totalSkills) * 100) : 0;

        JobDTO jobDTO = jobService.getJobById(job.getId());

        String relevanceReason = buildRelevanceReason(matchingPercentage, job.getExperienceRequired());

        return JobRecommendationDTO.builder()
                .job(jobDTO)
                .matchingScore(matchingScore)
                .matchingPercentage(matchingPercentage)
                .matchedSkills(matchedSkills)
                .missingSkills(missingSkills)
                .relevanceReason(relevanceReason)
                .build();
    }

    private String buildRelevanceReason(int matchingPercentage, Integer experienceRequired) {
        if (matchingPercentage >= 80) {
            return "Excellent match! You have most of the required skills.";
        } else if (matchingPercentage >= 60) {
            return "Good match! You have a majority of the required skills.";
        } else if (matchingPercentage >= 40) {
            return "Moderate match. You may need to develop some additional skills.";
        } else {
            return "Entry-level match. Consider developing the required skills.";
        }
    }
}
