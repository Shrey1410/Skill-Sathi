package com.skillsathi.backend.auth.constants;

/**
 * Validation messages used by authentication request DTOs.
 */
public class MessageConstants {
    
    public static final String INVALID_USERNAME = "Username must start with a letter and contain at least 3 characters.";
    public static final String CANNOT_BLANK = "This field is required and cannot be blank.";
    public static final String INVALID_EMAIL = "Enter a valid email address.";
    public static final String INVALID_PASSWORD = "Password must be at least 8 characters and include an uppercase letter, a lowercase letter, a digit, and one of @$!%*?&#; no other characters are allowed.";
    public static final String INVALID_NAME = "First and last names must each contain at least 3 characters.";
    public static final String INVALID_OTP = "OTP must contain exactly 6 digits.";
    public static final String INVALID_PROFILE_DESCRIPTION = "Description must be at most 1000 characters.";

}
