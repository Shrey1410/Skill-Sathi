package com.skillsathi.backend.skill.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.skillsathi.backend.auth.repository.UserRepository;
import com.skillsathi.backend.skill.constants.EnumConstants.SkillSuggestionStatus;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.SkillSuggestionDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillDTO;
import com.skillsathi.backend.skill.dto.SkillControllerDTO.UserSkillWishDTO;
import com.skillsathi.backend.skill.repository.SkillSetRepository;
import com.skillsathi.backend.skill.repository.SkillSuggestionRepository;
import com.skillsathi.backend.skill.service.SkillService;

@Service
public class SkillServiceImpl implements SkillService {

    private final SkillSuggestionRepository skillSuggestionRepository;
    private final SkillSetRepository skillSetRepository;
    private final UserRepository userRepository;

    public SkillServiceImpl(SkillSuggestionRepository skillSuggestionRepository,
            SkillSetRepository skillSetRepository, UserRepository userRepository) {
        this.skillSuggestionRepository = skillSuggestionRepository;
        this.skillSetRepository = skillSetRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Page<UserSkillWishDTO> getUserWishList(Integer userId, String query, String category) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getUserWishList'");
    }

    @Override
    public Page<UserSkillDTO> getUserSkillCard(Integer userId, String query, String category) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getUserSkillCard'");
    }

    @Override
    public UserSkillDTO addSkillToSkillCard(UserSkillDTO userSkill, Integer userId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'addSkillToSkillCard'");
    }

    @Override
    public UserSkillWishDTO addSkillToWishList(UserSkillWishDTO wishListEntry, Integer userId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'addSkillToWishList'");
    }

    @Override
    public SkillDTO addSkillToSkillSet(SkillDTO skillDTO) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'addSkillToSkillSet'");
    }

    @Override
    public String suggestSkill(SkillDTO skillDTO, Integer userId) {
        return null;
    }

    @Override
    public Page<SkillSuggestionDTO> getSkillSuggestions(String status) {
        return null;
    }

    @Override
    @Transactional
    public SkillSuggestionDTO updateSkillSuggestionStatus(Integer suggestionId, SkillSuggestionStatus status) {
        return null;
    }

    @Override
    public Page<SkillDTO> getSkillSet(String query, String category) {
        return null;
    }

}
