package com.smartjobportal.dto;

import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobRecommendationDTO {
    private JobDTO job;
    private Double matchingScore;
    private Integer matchingPercentage;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private String relevanceReason;
}
