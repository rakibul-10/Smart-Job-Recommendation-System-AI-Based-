package com.smartjobportal.service;

import com.smartjobportal.dto.SkillDTO;
import java.util.List;

public interface SkillService {
    SkillDTO createSkill(SkillDTO skillDTO);
    SkillDTO getSkillById(Long id);
    List<SkillDTO> getAllSkills();
    List<SkillDTO> searchSkills(String keyword);
    void deleteSkill(Long id);
}
