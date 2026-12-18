package com.skillsathi.backend.skill.exception;

/** Runtime business exception for invalid skill operations and missing records. */
public class SkillException extends RuntimeException {
    public SkillException(String message) {
        super(message);
    }
}
