package com.skillsathi.backend.skill.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.skillsathi.backend.skill.constants.EnumConstants.SkillCategory;
import com.skillsathi.backend.skill.entity.Skill;

public interface SkillSetRepository extends JpaRepository<Skill, Integer> {

    boolean existsBySkillNameIgnoreCaseAndSkillCategory(String skillName, SkillCategory skillCategory);

    boolean existsBySkillNameIgnoreCaseAndSkillCategoryAndIdNot(String skillName, SkillCategory skillCategory,
            Integer id);

    /** Searches the skill catalog using optional name/description and category filters. */
    @Query("select s from Skill s where " +
            "(:query is null or lower(s.skillName) like lower(concat('%', :query, '%')) " +
            "or lower(s.description) like lower(concat('%', :query, '%'))) " +
            "and (:category is null or s.skillCategory = :category)")
    Page<Skill> search(@Param("query") String query, @Param("category") SkillCategory category, Pageable pageable);

}
