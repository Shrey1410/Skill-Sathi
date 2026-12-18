package com.skillsathi.backend.skill.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.skillsathi.backend.skill.constants.EnumConstants.SkillSuggestionStatus;

import com.skillsathi.backend.skill.entity.SkillSuggestion;

public interface SkillSuggestionRepository extends JpaRepository<SkillSuggestion, Integer> {

    /** Applies the optional status filter for the moderation queue. */
    Page<SkillSuggestion> findByStatus(SkillSuggestionStatus status, Pageable pageable);

}
