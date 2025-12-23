package com.smartjobportal.service.matching;

import com.smartjobportal.entity.Job;
import com.smartjobportal.entity.User;
import com.smartjobportal.entity.UserSkill;
import com.smartjobportal.entity.JobSkill;
import com.smartjobportal.repository.UserSkillRepository;
import com.smartjobportal.repository.JobSkillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MatchingEngine {

    @Autowired
    private UserSkillRepository userSkillRepository;

    @Autowired
    private JobSkillRepository jobSkillRepository;

    public double calculateMatchingScore(User jobSeeker, Job job) {
        List<UserSkill> userSkills = userSkillRepository.findByUserId(jobSeeker.getId());
        List<JobSkill> jobSkills = jobSkillRepository.findByJobId(job.getId());

        if (jobSkills.isEmpty()) {
            return 0.0;
        }

        Set<Long> userSkillIds = new HashSet<>();
        for (UserSkill us : userSkills) {
            userSkillIds.add(us.getSkill().getId());
        }

        // Calculate cosine similarity
        double matchedSkills = 0;
        double weightedScore = 0;

        for (JobSkill jobSkill : jobSkills) {
            if (userSkillIds.contains(jobSkill.getSkill().getId())) {
                matchedSkills++;
                // Higher priority = higher weight
                int priority = jobSkill.getPriority() != null ? jobSkill.getPriority() : 2;
                weightedScore += (priority == 1 ? 2.0 : 1.0);
            }
        }

        // Base cosine similarity
        double cosineSimilarity = matchedSkills / jobSkills.size();

        // Apply rule-based boosts
        double finalScore = cosineSimilarity;

        // Boost for experience match
        if (job.getExperienceRequired() != null && jobSeeker.getId() != null) {
            finalScore += applyExperienceBoost(jobSeeker, job.getExperienceRequired());
        }

        // Weighted skill boost
        if (!jobSkills.isEmpty()) {
            finalScore += (weightedScore / (jobSkills.size() * 2.0)) * 0.5;
        }

        return Math.min(finalScore, 1.0);
    }

    private double applyExperienceBoost(User jobSeeker, Integer requiredExperience) {
        // This is a placeholder - in a real system, you would extract experience from resume
        // For now, we assume younger users (newer IDs) have less experience
        double boost = 0.0;
        if (requiredExperience <= 2) {
            boost = 0.1;
        } else if (requiredExperience <= 5) {
            boost = 0.05;
        }
        return boost;
    }

    public List<String> getMatchedSkills(User jobSeeker, Job job) {
        List<UserSkill> userSkills = userSkillRepository.findByUserId(jobSeeker.getId());
        List<JobSkill> jobSkills = jobSkillRepository.findByJobId(job.getId());

        Set<Long> userSkillIds = new HashSet<>();
        Map<Long, String> skillMap = new HashMap<>();

        for (UserSkill us : userSkills) {
            userSkillIds.add(us.getSkill().getId());
            skillMap.put(us.getSkill().getId(), us.getSkill().getName());
        }

        List<String> matched = new ArrayList<>();
        for (JobSkill jobSkill : jobSkills) {
            if (userSkillIds.contains(jobSkill.getSkill().getId())) {
                matched.add(skillMap.get(jobSkill.getSkill().getId()));
            }
        }

        return matched;
    }

    public List<String> getMissingSkills(User jobSeeker, Job job) {
        List<UserSkill> userSkills = userSkillRepository.findByUserId(jobSeeker.getId());
        List<JobSkill> jobSkills = jobSkillRepository.findByJobId(job.getId());

        Set<Long> userSkillIds = new HashSet<>();
        for (UserSkill us : userSkills) {
            userSkillIds.add(us.getSkill().getId());
        }

        List<String> missing = new ArrayList<>();
        for (JobSkill jobSkill : jobSkills) {
            if (!userSkillIds.contains(jobSkill.getSkill().getId())) {
                missing.add(jobSkill.getSkill().getName());
            }
        }

        return missing;
    }
}
