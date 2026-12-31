package com.skillsathi.backend.auth.constants;

/**
 * Enumerations used by authentication and account-provider code.
 */
public class EnumConstants {

    /** Bit flags for the authentication methods enabled on an account. */
    public static enum AuthMethod {
        EMAIL_PASSWORD(1), GOOGLE(2), BOTH(3);

        private final int bitValue;

        AuthMethod(int bitValue) {
            this.bitValue = bitValue;
        }

        public int getBitValue() {
            return bitValue;
        }

        public AuthMethod withGoogle() {
            return this == EMAIL_PASSWORD ? BOTH : this;
        }

        public AuthMethod withEmailPassword() {
            return this == GOOGLE ? BOTH : this;
        }
    }

    public static enum UserRole {
        USER, ADMIN
    }

}
