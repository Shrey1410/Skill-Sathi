package com.skillsathi.backend.skill.dto;

import com.skillsathi.backend.skill.constants.EnumConstants.SkillCategory;
import com.skillsathi.backend.skill.constants.EnumConstants.SkillSuggestionStatus;

import lombok.Data;

public class SkillControllerDTO {

    public static class SkillDTO {
        public Integer id;
        public String skillName;
        public SkillCategory skillCategory;
        public String description;
    }

    public static class UserSkillDTO {

    }

    public static class UserSkillWishDTO {
        
    }

    public static class SkillSuggestionDTO {
        public Integer id;
        public String skillName;
        public SkillCategory skillCategory;
        public String description;
        public SkillSuggestionStatus status;
    }

    @Data
    public static class SkillSuggestionStatusRequest {
        private SkillSuggestionStatus status;
    }

}
