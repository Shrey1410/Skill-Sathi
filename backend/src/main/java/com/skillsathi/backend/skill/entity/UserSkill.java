package com.skillsathi.backend.skill.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.skillsathi.backend.auth.entity.User;
import com.skillsathi.backend.skill.constants.EnumConstants.ProficiencyLevel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;

@Entity
@Data
@Table(name="user_skill", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "skill_id"}))
public class UserSkill {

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
    @Column(name="proficiency_level")
    private ProficiencyLevel proficiencyLevel;

    @Column(name="years_of_exp")
    private Integer yearsOfExp;

    @Column(name="rating")
    private Double rating;

    @Column(name="no_of_user_rated")
    private Integer noOfUserRated;

    @Column(name="completed_teaching_sessions")
    private Integer completedTeachingSessions;

    @CreationTimestamp
    @Column(name="created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name="updated_at")
    private LocalDateTime updatedAt;

}
