package com.skillsathi.backend.skill.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.skillsathi.backend.auth.entity.User;
import com.skillsathi.backend.skill.constants.EnumConstants.ProficiencyLevel;
import com.skillsathi.backend.skill.constants.EnumConstants.UserSkillWishStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name="user_skill_wish", uniqueConstraints = @UniqueConstraint(
        columnNames = {"user_id", "skill_id", "target_proficiency_level"}))
public class UserSkillWish {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name="user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name="skill_id")
    private Skill skill;

    @Enumerated(EnumType.STRING)
    @Column(name="target_proficiency_level", nullable = false)
    private ProficiencyLevel targetProficiencyLevel;

    @Enumerated(EnumType.STRING)
    @Column(name="status", nullable = false)
    private UserSkillWishStatus status = UserSkillWishStatus.WISH;

    @CreationTimestamp
    @Column(name="created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name="updated_at")
    private LocalDateTime updatedAt;
    
}
