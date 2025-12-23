package com.smartjobportal.service.impl;

import com.smartjobportal.dto.JobDTO;
import com.smartjobportal.dto.UserDTO;
import com.smartjobportal.entity.Job;
import com.smartjobportal.entity.User;
import com.smartjobportal.exception.BadRequestException;
import com.smartjobportal.exception.ResourceNotFoundException;
import com.smartjobportal.repository.JobRepository;
import com.smartjobportal.repository.UserRepository;
import com.smartjobportal.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class JobServiceImpl implements JobService {

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public JobDTO createJob(JobDTO jobDTO, Long recruiterId) {
        User recruiter = userRepository.findById(recruiterId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter not found"));

        if (!recruiter.getRole().name().equals("RECRUITER")) {
            throw new BadRequestException("Only recruiters can create jobs");
        }

        Job job = Job.builder()
                .title(jobDTO.getTitle())
                .description(jobDTO.getDescription())
                .requirements(jobDTO.getRequirements())
                .recruiter(recruiter)
                .experienceRequired(jobDTO.getExperienceRequired())
                .location(jobDTO.getLocation())
                .salaryMin(jobDTO.getSalaryMin())
                .salaryMax(jobDTO.getSalaryMax())
                .jobType(jobDTO.getJobType())
                .active(true)
                .build();

        job = jobRepository.save(job);
        return mapToDTO(job);
    }

    @Override
    public JobDTO getJobById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));
        return mapToDTO(job);
    }

    @Override
    public List<JobDTO> getAllJobs() {
        return jobRepository.findByActiveTrue().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<JobDTO> getJobsByRecruiter(Long recruiterId) {
        return jobRepository.findByRecruiterId(recruiterId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public JobDTO updateJob(Long id, JobDTO jobDTO, Long recruiterId) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (!job.getRecruiter().getId().equals(recruiterId)) {
            throw new BadRequestException("You can only update your own jobs");
        }

        job.setTitle(jobDTO.getTitle());
        job.setDescription(jobDTO.getDescription());
        job.setRequirements(jobDTO.getRequirements());
        job.setExperienceRequired(jobDTO.getExperienceRequired());
        job.setLocation(jobDTO.getLocation());
        job.setSalaryMin(jobDTO.getSalaryMin());
        job.setSalaryMax(jobDTO.getSalaryMax());
        job.setJobType(jobDTO.getJobType());

        job = jobRepository.save(job);
        return mapToDTO(job);
    }

    @Override
    public void deleteJob(Long id, Long recruiterId) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found"));

        if (!job.getRecruiter().getId().equals(recruiterId)) {
            throw new BadRequestException("You can only delete your own jobs");
        }

        jobRepository.delete(job);
    }

    @Override
    public List<JobDTO> searchJobs(String keyword) {
        return jobRepository.findAll().stream()
                .filter(job -> job.getTitle().toLowerCase().contains(keyword.toLowerCase()) ||
                        job.getDescription().toLowerCase().contains(keyword.toLowerCase()))
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private JobDTO mapToDTO(Job job) {
        UserDTO recruiterDTO = UserDTO.builder()
                .id(job.getRecruiter().getId())
                .email(job.getRecruiter().getEmail())
                .firstName(job.getRecruiter().getFirstName())
                .lastName(job.getRecruiter().getLastName())
                .build();

        return JobDTO.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .experienceRequired(job.getExperienceRequired())
                .location(job.getLocation())
                .salaryMin(job.getSalaryMin())
                .salaryMax(job.getSalaryMax())
                .jobType(job.getJobType())
                .active(job.getActive())
                .createdAt(job.getCreatedAt().toString())
                .updatedAt(job.getUpdatedAt().toString())
                .recruiter(recruiterDTO)
                .build();
    }
}
