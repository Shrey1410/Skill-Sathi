package com.skillsathi.backend.skill.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.skillsathi.backend.skill.constants.EnumConstants.SkillCategory;
import com.skillsathi.backend.skill.entity.UserSkill;

public interface UserSkillRepository extends JpaRepository<UserSkill, Integer> {

  boolean existsByUser_IdAndSkill_Id(Integer userId, Integer skillId);

  java.util.Optional<UserSkill> findByUser_IdAndSkill_Id(Integer userId, Integer skillId);

  boolean existsByUser_IdAndSkill_IdAndIdNot(Integer userId, Integer skillId, Integer id);

  /** Filters a user's skill card by optional skill text and category. */
  @Query("""
      select us
      from UserSkill us
      join us.skill s
      where us.user.id = :userId
        and (:query is null or lower(s.skillName) like lower(concat('%', :query, '%'))
             or lower(s.description) like lower(concat('%', :query, '%')))
        and (:category is null or s.skillCategory = :category)
      """)
  Page<UserSkill> findUserSkillCard(
      @Param("userId") Integer userId,
      @Param("query") String query,
      @Param("category") SkillCategory category,
      Pageable pageable);
}
