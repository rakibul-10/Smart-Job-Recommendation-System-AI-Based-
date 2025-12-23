package com.smartjobportal.service.impl;

import com.smartjobportal.dto.ApiResponse;
import com.smartjobportal.entity.Resume;
import com.smartjobportal.entity.User;
import com.smartjobportal.entity.Skill;
import com.smartjobportal.entity.UserSkill;
import com.smartjobportal.exception.ResourceNotFoundException;
import com.smartjobportal.exception.BadRequestException;
import com.smartjobportal.repository.ResumeRepository;
import com.smartjobportal.repository.UserRepository;
import com.smartjobportal.repository.SkillRepository;
import com.smartjobportal.repository.UserSkillRepository;
import com.smartjobportal.service.ResumeService;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Service
@Slf4j
public class ResumeServiceImpl implements ResumeService {

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private UserSkillRepository userSkillRepository;

    private static final String UPLOAD_DIR = "uploads/resumes/";
    private static final List<String> COMMON_SKILLS = Arrays.asList(
            "java", "python", "javascript", "typescript", "c++", "c#", "golang", "rust",
            "spring", "hibernate", "jpa", "sql", "mysql", "postgresql", "mongodb", "redis",
            "react", "angular", "vue", "node.js", "express", "django", "flask",
            "html", "css", "scss", "bootstrap", "tailwind",
            "git", "docker", "kubernetes", "jenkins", "aws", "azure", "gcp",
            "junit", "mockito", "jest", "selenium", "postman",
            "rest", "graphql", "microservices", "socket.io",
            "agile", "scrum", "jira", "confluence",
            "linux", "windows", "macos", "bash", "shell",
            "machine learning", "tensorflow", "keras", "pytorch", "nlp",
            "data analysis", "pandas", "numpy", "matplotlib", "excel",
            "communication", "leadership", "teamwork", "problem solving"
    );

    @Override
    public ApiResponse<?> uploadResume(Long userId, MultipartFile file) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        if (!file.getContentType().equals("application/pdf")) {
            throw new BadRequestException("Only PDF files are allowed");
        }

        try {
            // Create uploads directory if it doesn't exist
            Files.createDirectories(Paths.get(UPLOAD_DIR));

            // Generate unique filename
            String filename = userId + "_" + System.currentTimeMillis() + ".pdf";
            Path filepath = Paths.get(UPLOAD_DIR + filename);

            // Save file
            Files.write(filepath, file.getBytes());

            // Extract text from PDF
            String resumeText = extractTextFromPDF(file);

            // Extract skills from text
            List<String> extractedSkills = extractSkills(resumeText);

            // Save resume to database
            Resume resume = Resume.builder()
                    .user(user)
                    .fileName(file.getOriginalFilename())
                    .filePath(filepath.toString())
                    .rawText(resumeText)
                    .build();

            resume = resumeRepository.save(resume);

            // Save extracted skills to user_skills table
            for (String skillName : extractedSkills) {
                // Find or create skill
                Skill skill = skillRepository.findByName(skillName.toLowerCase())
                        .orElseGet(() -> skillRepository.save(Skill.builder()
                                .name(skillName.toLowerCase())
                                .category("Technical")
                                .build()));

                // Create user skill if not already exists
                if (!userSkillRepository.existsByUserIdAndSkillId(userId, skill.getId())) {
                    UserSkill userSkill = UserSkill.builder()
                            .user(user)
                            .skill(skill)
                            .proficiencyLevel("INTERMEDIATE")
                            .build();
                    userSkillRepository.save(userSkill);
                }
            }

            return ApiResponse.success("Resume uploaded successfully", Map.of(
                    "resumeId", resume.getId(),
                    "extractedSkills", extractedSkills,
                    "skillCount", extractedSkills.size()
            ));
        } catch (IOException e) {
            log.error("Error uploading resume", e);
            throw new BadRequestException("Error uploading resume: " + e.getMessage());
        }
    }

    @Override
    public List<String> extractSkills(String resumeText) {
        Set<String> foundSkills = new HashSet<>();
        String lowerText = resumeText.toLowerCase();

        for (String skill : COMMON_SKILLS) {
            if (lowerText.contains(skill)) {
                foundSkills.add(skill);
            }
        }

        return new ArrayList<>(foundSkills);
    }

    @Override
    public void deleteResume(Long resumeId, Long userId) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        if (!resume.getUser().getId().equals(userId)) {
            throw new BadRequestException("You can only delete your own resumes");
        }

        try {
            Files.deleteIfExists(Paths.get(resume.getFilePath()));
            resumeRepository.delete(resume);
        } catch (IOException e) {
            log.error("Error deleting resume file", e);
            throw new BadRequestException("Error deleting resume");
        }
    }

    private String extractTextFromPDF(MultipartFile file) throws IOException {
        File tempFile = File.createTempFile("resume", ".pdf");
        file.transferTo(tempFile);
        PDDocument document = PDDocument.load(tempFile);
        PDFTextStripper stripper = new PDFTextStripper();
        String text = stripper.getText(document);
        document.close();
        tempFile.delete();
        return text;
    }
}
