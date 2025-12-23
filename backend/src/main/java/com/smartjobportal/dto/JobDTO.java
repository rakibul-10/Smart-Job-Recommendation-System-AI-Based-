package com.smartjobportal.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobDTO {
    private Long id;
    private String title;
    private String description;
    private String requirements;
    private Integer experienceRequired;
    private String location;
    private Double salaryMin;
    private Double salaryMax;
    private String jobType;
    private Boolean active;
    private String createdAt;
    private String updatedAt;
    private UserDTO recruiter;
}
