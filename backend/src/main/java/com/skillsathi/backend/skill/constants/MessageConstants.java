package com.skillsathi.backend.skill.constants;

/** Validation messages for skill API requests. */
public final class MessageConstants {

    public static final String REQUIRED = "This field is required and cannot be blank.";
    public static final String SKILL_NAME_SIZE = "Skill name must contain between 2 and 100 characters.";
    public static final String DESCRIPTION_SIZE = "Description must contain between 2 and 1000 characters.";
    public static final String SKILL_ID_REQUIRED = "A skill ID is required.";
    public static final String SUGGESTION_STATUS_REQUIRED = "A suggestion status is required.";
    public static final String PAGE_NUMBER_MIN = "Page number must be zero or greater.";
    public static final String PAGE_SIZE_RANGE = "Page size must be between 1 and 100.";
    public static final String INVALID_SKILL_CATEGORY = "Invalid skill category.";
    public static final String INVALID_SUGGESTION_STATUS = "Invalid skill suggestion status.";
    public static final String SUGGESTION_FINAL_STATUS_REQUIRED = "A valid suggestion ID and final status are required.";
}
