package com.skillsathi.backend.skill.dto;

import java.time.LocalDateTime;

import com.skillsathi.backend.auth.dto.UserControllerDTO.UserDTO;
import com.skillsathi.backend.skill.constants.EnumConstants.ProficiencyLevel;
import com.skillsathi.backend.skill.constants.EnumConstants.SkillCategory;
import com.skillsathi.backend.skill.constants.EnumConstants.SkillSuggestionStatus;
import com.skillsathi.backend.skill.constants.EnumConstants.UserSkillWishStatus;
import com.skillsathi.backend.skill.constants.MessageConstants;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Request and response models exposed by the skill API. */
public class SkillControllerDTO {

    @Data
    public static class UserSkillRequestDTO {
        private Integer id;

        @Valid
        @NotNull(message = MessageConstants.SKILL_ID_REQUIRED)
        private Integer skillId;

        private ProficiencyLevel proficiencyLevel;

        private Integer yearsOfExp;

    }

    @Data
    public static class SkillDTO {
        private Integer id;
        private String skillName;
        private SkillCategory skillCategory;
        private String description;
    }

    @Data
    public static class SkillSetRequestDTO {
        private Integer id;

        @NotBlank(message = MessageConstants.REQUIRED)
        @Size(min = 2, max = 100, message = MessageConstants.SKILL_NAME_SIZE)
        private String skillName;

        @NotNull(message = MessageConstants.REQUIRED)
        private SkillCategory skillCategory;

        @NotBlank(message = MessageConstants.REQUIRED)
        @Size(min = 2, max = 1000, message = MessageConstants.DESCRIPTION_SIZE)
        private String description;
    }

    @Data
    public static class SkillSuggestionRequestDTO {
        @NotBlank(message = MessageConstants.REQUIRED)
        @Size(min = 2, max = 100, message = MessageConstants.SKILL_NAME_SIZE)
        private String skillName;

        @NotNull(message = MessageConstants.REQUIRED)
        private SkillCategory skillCategory;

        @NotBlank(message = MessageConstants.REQUIRED)
        @Size(min = 2, max = 1000, message = MessageConstants.DESCRIPTION_SIZE)
        private String description;
    }

    @Data
    public static class UserSkillDTO {
        private Integer id;
        private UserDTO user;
        @Valid
        @NotNull(message = MessageConstants.SKILL_ID_REQUIRED)
        private SkillReferenceDTO skill;
        private ProficiencyLevel proficiencyLevel;
        private Integer yearsOfExp;
        private Double rating;
        private Integer noOfUserRated;
        private Integer completedTeachingSessions;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    public static class UserSkillWishDTO {
        private Integer id;
        private UserDTO user;
        @Valid
        @NotNull(message = MessageConstants.SKILL_ID_REQUIRED)
        private SkillReferenceDTO skill;
        private ProficiencyLevel targetProficiencyLevel;
        private UserSkillWishStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    public static class UserSkillWishRequestDTO {
        private Integer id;

        @NotNull(message = MessageConstants.SKILL_ID_REQUIRED)
        private Integer skillId;

        @NotNull(message = MessageConstants.REQUIRED)
        private ProficiencyLevel targetProficiencyLevel;
    }

    @Data
    public static class MoveWishToSkillCardRequestDTO {
        @NotNull(message = MessageConstants.REQUIRED)
        private Integer wishId;

        @NotNull(message = MessageConstants.REQUIRED)
        private ProficiencyLevel proficiencyLevel;

        private Integer yearsOfExp;
    }

    @Data
    public static class SkillReferenceDTO {
        @NotNull(message = MessageConstants.SKILL_ID_REQUIRED)
        private Integer id;
    }

    @Data
    public static class SkillSuggestionDTO {
        private Integer id;
        private UserDTO suggestedBy;
        private String skillName;
        private SkillCategory skillCategory;
        private String description;
        private SkillSuggestionStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    public static class SkillSuggestionStatusRequest {
        @NotNull(message = MessageConstants.SUGGESTION_STATUS_REQUIRED)
        private SkillSuggestionStatus status;
    }
    
}
