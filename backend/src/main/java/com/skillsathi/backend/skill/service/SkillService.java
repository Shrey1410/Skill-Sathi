package com.skillsathi.backend.skill.service;

import org.springframework.data.domain.Page;

import com.skillsathi.backend.skill.constants.EnumConstants.SkillSuggestionStatus;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillSuggestionDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillWishDTO;

public interface SkillService {

    Page<UserSkillWishDTO> getUserWishList(Integer userId, String query, String category);

    Page<UserSkillDTO> getUserSkillCard(Integer userId, String query, String category);

    UserSkillDTO addSkillToSkillCard(UserSkillDTO userSkill, Integer userId);

    UserSkillWishDTO addSkillToWishList(UserSkillWishDTO wishListEntry, Integer userId);

    SkillDTO addSkillToSkillSet(SkillDTO skillDTO);

    String suggestSkill(SkillDTO skillDTO, Integer userId);

    Page<SkillSuggestionDTO> getSkillSuggestions(String status);

    SkillSuggestionDTO updateSkillSuggestionStatus(Integer suggestionId, SkillSuggestionStatus status);

    Page<SkillDTO> getSkillSet(String query, String category);

}
