package com.smartjobportal.service.impl;

import com.smartjobportal.dto.SkillDTO;
import com.smartjobportal.entity.Skill;
import com.smartjobportal.exception.ResourceNotFoundException;
import com.smartjobportal.repository.SkillRepository;
import com.smartjobportal.service.SkillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SkillServiceImpl implements SkillService {

    @Autowired
    private SkillRepository skillRepository;

    @Override
    public SkillDTO createSkill(SkillDTO skillDTO) {
        if (skillRepository.existsByName(skillDTO.getName())) {
            throw new IllegalArgumentException("Skill already exists");
        }

        Skill skill = Skill.builder()
                .name(skillDTO.getName())
                .description(skillDTO.getDescription())
                .category(skillDTO.getCategory())
                .build();

        skill = skillRepository.save(skill);
        return mapToDTO(skill);
    }

    @Override
    public SkillDTO getSkillById(Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));
        return mapToDTO(skill);
    }

    @Override
    public List<SkillDTO> getAllSkills() {
        return skillRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<SkillDTO> searchSkills(String keyword) {
        return skillRepository.findByNameContainingIgnoreCase(keyword).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteSkill(Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));
        skillRepository.delete(skill);
    }

    private SkillDTO mapToDTO(Skill skill) {
        return SkillDTO.builder()
                .id(skill.getId())
                .name(skill.getName())
                .description(skill.getDescription())
                .category(skill.getCategory())
                .build();
    }
}
