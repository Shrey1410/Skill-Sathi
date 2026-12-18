package com.skillsathi.backend.skill.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.skillsathi.backend.skill.constants.EnumConstants.SkillCategory;
import com.skillsathi.backend.skill.constants.EnumConstants.ProficiencyLevel;
import com.skillsathi.backend.skill.entity.UserSkillWish;

public interface UserSkillWishRepository extends JpaRepository<UserSkillWish, Integer> {

  boolean existsByUser_IdAndSkill_IdAndTargetProficiencyLevel(
      Integer userId, Integer skillId, ProficiencyLevel targetProficiencyLevel);

  boolean existsByUser_IdAndSkill_IdAndTargetProficiencyLevelAndIdNot(
      Integer userId, Integer skillId, ProficiencyLevel targetProficiencyLevel, Integer id);

  java.util.List<UserSkillWish> findAllByUser_IdAndSkill_Id(Integer userId, Integer skillId);

  /** Filters a user's wishes by optional skill text and category. */
  @Query("""
      select wish from UserSkillWish wish
      where wish.user.id = :userId
        and (:query is null or lower(wish.skill.skillName) like lower(concat('%', :query, '%'))
             or lower(wish.skill.description) like lower(concat('%', :query, '%')))
        and (:category is null or wish.skill.skillCategory = :category)
      """)
  Page<UserSkillWish> getUserWishList(@Param("userId") Integer userId, @Param("query") String query,
      @Param("category") SkillCategory category, Pageable pageable);

}
