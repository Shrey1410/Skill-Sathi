package com.skillsathi.backend.skill.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skillsathi.backend.skill.entity.UserSkill;

public interface UserSkillRepository extends JpaRepository<UserSkill, Integer> {

}
