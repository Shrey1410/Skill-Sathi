package com.skillsathi.backend.skill.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skillsathi.backend.skill.entity.Skill;

public interface SkillSetRepository extends JpaRepository<Skill, Integer> {

}
