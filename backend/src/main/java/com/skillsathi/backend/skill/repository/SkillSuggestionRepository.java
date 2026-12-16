package com.skillsathi.backend.skill.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skillsathi.backend.skill.entity.SkillSuggestion;

public interface SkillSuggestionRepository extends JpaRepository<SkillSuggestion, Integer> {

}
