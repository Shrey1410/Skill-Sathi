package com.skillsathi.backend.auth.dto;

import java.time.LocalDateTime;

import com.skillsathi.backend.auth.constants.MessageConstants;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

public class UserControllerDTO {

    /**
     * Registration input. 
     * All the Input Level validations are Added here
     */
    @Data
    public static class RegisterRequestDTO {
        private Integer id;

        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        @Pattern(regexp = "^[a-zA-Z].{2,}$", message = MessageConstants.INVALID_USERNAME)
        private String userName;

        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        @Email(message = MessageConstants.INVALID_EMAIL)
        private String emailId;

        private Boolean isEmailVerified;

        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*?&#]{8,}$", message = MessageConstants.INVALID_PASSWORD)
        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        private String password;

        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        @Size(min = 3, message = MessageConstants.INVALID_NAME)
        private String firstName;

        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        @Size(min =3, message = MessageConstants.INVALID_NAME)
        private String lastName;

        private String profileAvatar;

        private LocalDateTime createdAt;

        private LocalDateTime updatedAt;

        @Size(max = 1000, message = MessageConstants.INVALID_PROFILE_DESCRIPTION)
        private String description;
    }

    /** Registration response containing the public profile and status message. */
    @Data
    public static class RegisterResponseDTO {
        private UserDTO userDTO;
        private String message;
    }

    /**
     * OTP verification input. The OTP must be exactly six decimal digits and
     * the email must be non-blank and syntactically valid.
     */
    @Data
    public static class OTPRequestDTO {
        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        @Pattern(regexp = "^([0-9]{6})$", message = MessageConstants.INVALID_OTP)
        private String otp;

        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        @Email(message = MessageConstants.INVALID_EMAIL)
        private String email;
    }

    /**
     * OTPVerificationResponse
     */
    @Data
    public static class OTPVerificationResponse {
        private Boolean isVerified;
        private String message;
    }

    /** Login credentials accepting a username or email address. */
    @Data
    public static class LoginRequestDTO {
        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        private String userNameOrEmailId;

        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*?&#]{8,}$", message = MessageConstants.INVALID_PASSWORD)
        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        private String password;
    }

    @Data
    public static class UserDTO {
        private String userName;
        private String emailId;
        private Integer id;
        private String firstName;
        private String lastName;
        private Boolean isEmailVerified;
        private String description;
        private String profileAvatar;
    }

    /** Only editable profile properties are accepted by the profile update route. */
    @Data
    public static class UpdateProfileRequestDTO {
        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        @Size(min = 3, message = MessageConstants.INVALID_NAME)
        private String firstName;

        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        @Size(min = 3, message = MessageConstants.INVALID_NAME)
        private String lastName;

        @Size(max = 1000, message = MessageConstants.INVALID_PROFILE_DESCRIPTION)
        private String description;
    }

    @Data
    public static class JWTTokenDTO {
        private String accessToken;
        private String refreshToken;
        private UserDTO userDTO;
    }

    @Data
    public static class UpdatePasswordRequestDTO {
        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        @Pattern(regexp = "^[0-9]{6}$", message = MessageConstants.INVALID_OTP)
        private String otp;

        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[@$!%*?&#])[A-Za-z\\d@$!%*?&#]{8,}$", message = MessageConstants.INVALID_PASSWORD)
        private String newPassword;

        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        private String userNameOrEmail;
    }

    @Data
    public static class AdminLoginRequest {
        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        private String passcode;
    }

    @Data
    public static class GoogleLoginRequestDTO {
        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        private String idToken;
    }

    @Data
    public static class GoogleRegistrationRequestDTO {
        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        private String idToken;

        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        @Pattern(regexp = "^[a-zA-Z].{2,}$", message = MessageConstants.INVALID_USERNAME)
        private String userName;

        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        @Size(min = 3, message = MessageConstants.INVALID_NAME)
        private String firstName;

        @NotBlank(message = MessageConstants.CANNOT_BLANK)
        @Size(min = 3, message = MessageConstants.INVALID_NAME)
        private String lastName;
    }

    @Data
    public static class GoogleLoginResponseDTO {
        private boolean registrationRequired;
        private UserDTO userDTO;
        private JWTTokenDTO tokens;
    }

}
