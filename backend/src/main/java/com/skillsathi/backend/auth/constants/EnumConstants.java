package com.skillsathi.backend.auth.constants;

/**
 * Enumerations used by authentication and account-provider code.
 */
public class EnumConstants {

    public static enum AuthProvider {

        GOOGLE_PROVIDER, EMAIL_PASSWORD_PROVIDER

    }

    public static enum UserRole {
        USER, ADMIN
    }

}
