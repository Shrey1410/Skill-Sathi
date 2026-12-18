package com.skillsathi.backend.skill.service;

import org.springframework.data.domain.Page;
import com.skillsathi.backend.auth.exception.AuthException;
import com.skillsathi.backend.skill.constants.EnumConstants.SkillSuggestionStatus;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillSetRequestDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillSuggestionRequestDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillSuggestionDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillRequestDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillWishDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillWishRequestDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.MoveWishToSkillCardRequestDTO;
import com.skillsathi.backend.skill.exception.SkillException;

/** Skill catalog, user skill-card, wish-list, and moderation operations. */
public interface SkillService {
        Page<UserSkillWishDTO> getUserWishList(Integer userId, String query, String category, int pageNo, int pageSize)
                        throws SkillException;

        Page<UserSkillDTO> getUserSkillCard(Integer userId, String query, String category, int pageNo, int pageSize)
                        throws SkillException;

        Page<SkillDTO> getSkillSet(String query, String category, int pageNo, int pageSize) throws SkillException;

        UserSkillDTO addOrUpdateSkillToSkillCard(UserSkillRequestDTO userSkill, Integer userId);

        UserSkillWishDTO addOrUpdateSkillToWishList(UserSkillWishRequestDTO wishListEntry, Integer userId);

        UserSkillDTO moveWishToSkillCard(MoveWishToSkillCardRequestDTO request, Integer userId);

        SkillDTO addOrUpdateSkillToSkillSet(SkillSetRequestDTO skillDTO);

        String suggestSkill(SkillSuggestionRequestDTO skillDTO, Integer userId);

        Page<SkillSuggestionDTO> getSkillSuggestions(String status, int pageNo, int pageSize);

        SkillSuggestionDTO updateSkillSuggestionStatus(Integer suggestionId, SkillSuggestionStatus status);

}
