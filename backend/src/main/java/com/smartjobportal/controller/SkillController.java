package com.smartjobportal.controller;

import com.smartjobportal.dto.SkillDTO;
import com.smartjobportal.dto.ApiResponse;
import com.smartjobportal.service.SkillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/skills")
@Tag(name = "Skills", description = "Skill management")
@CrossOrigin(origins = "*", maxAge = 3600)
public class SkillController {

    @Autowired
    private SkillService skillService;

    @GetMapping
    @Operation(summary = "Get all skills")
    public ResponseEntity<ApiResponse<?>> getAllSkills() {
        List<SkillDTO> skills = skillService.getAllSkills();
        return new ResponseEntity<>(
                ApiResponse.success("Skills retrieved successfully", skills),
                HttpStatus.OK
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get skill by ID")
    public ResponseEntity<ApiResponse<?>> getSkillById(@PathVariable Long id) {
        SkillDTO skill = skillService.getSkillById(id);
        return new ResponseEntity<>(
                ApiResponse.success("Skill retrieved successfully", skill),
                HttpStatus.OK
        );
    }

    @PostMapping
    @Operation(summary = "Create a new skill")
    public ResponseEntity<ApiResponse<?>> createSkill(@RequestBody SkillDTO skillDTO) {
        SkillDTO createdSkill = skillService.createSkill(skillDTO);
        return new ResponseEntity<>(
                ApiResponse.success("Skill created successfully", createdSkill),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/search")
    @Operation(summary = "Search skills by keyword")
    public ResponseEntity<ApiResponse<?>> searchSkills(@RequestParam String keyword) {
        List<SkillDTO> skills = skillService.searchSkills(keyword);
        return new ResponseEntity<>(
                ApiResponse.success("Search completed", skills),
                HttpStatus.OK
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a skill")
    public ResponseEntity<ApiResponse<?>> deleteSkill(@PathVariable Long id) {
        skillService.deleteSkill(id);
        return new ResponseEntity<>(
                ApiResponse.success("Skill deleted successfully", null),
                HttpStatus.OK
        );
    }
}
