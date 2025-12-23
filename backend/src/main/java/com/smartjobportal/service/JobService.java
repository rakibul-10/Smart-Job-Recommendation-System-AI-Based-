package com.smartjobportal.service;

import com.smartjobportal.dto.JobDTO;
import java.util.List;

public interface JobService {
    JobDTO createJob(JobDTO jobDTO, Long recruiterId);
    JobDTO getJobById(Long id);
    List<JobDTO> getAllJobs();
    List<JobDTO> getJobsByRecruiter(Long recruiterId);
    JobDTO updateJob(Long id, JobDTO jobDTO, Long recruiterId);
    void deleteJob(Long id, Long recruiterId);
    List<JobDTO> searchJobs(String keyword);
}
