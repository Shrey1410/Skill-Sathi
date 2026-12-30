package com.skillsathi.backend.auth.service;

import com.skillsathi.backend.auth.dto.UserControllerDTO.AdminLoginRequest;
import com.skillsathi.backend.auth.dto.UserControllerDTO.GoogleLoginRequestDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.GoogleRegistrationRequestDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.GoogleLoginResponseDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.JWTTokenDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.LoginRequestDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.OTPRequestDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.RegisterRequestDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.RegisterResponseDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.UserDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.UpdateProfileRequestDTO;
import com.skillsathi.backend.auth.exception.AuthException;
import com.skillsathi.backend.auth.exception.InvalidFileException;
import org.springframework.web.multipart.MultipartFile;

/** Defines authentication, password, and user-profile operations. */
public interface UserService {

    /** Creates an unverified account, hashes its password, and sends a verification OTP. */
    public RegisterResponseDTO registerUser(RegisterRequestDTO registerRequestDTO) throws AuthException;

    /** Validates an OTP, including expiration and the configured attempt limit. */
    public Boolean validateOTP(OTPRequestDTO otpRequestDTO) throws AuthException;

    /** Replaces the outstanding OTP for an existing account and emails the new code. */
    public String generateOTPAndSend(String email) throws AuthException;

    /** Authenticates by username/email; unverified accounts receive an OTP but no tokens. */
    public JWTTokenDTO loginUser(LoginRequestDTO requestDTO) throws AuthException;

    /** Validates and rotates a refresh token, requiring verified status for user accounts. */
    public JWTTokenDTO refreshTokens(String refreshToken) throws AuthException;

    /** Loads an existing user's public profile by authenticated user ID. */
    public UserDTO getUserProfile(Integer userId) throws AuthException;

    /** Updates only supplied profile fields and optionally replaces a validated image. */
    public UserDTO updateUserProfile(UpdateProfileRequestDTO profileDTO, MultipartFile profileImage, Integer userId)
            throws AuthException, InvalidFileException;

    /** Verifies the reset OTP and replaces the account password hash. */
    public void updateUserPassword(String otp, String userId, String newPassword) throws AuthException;

    /** Authenticates the configured administrator using the server-side magic key. */
    public JWTTokenDTO adminUserLogin(AdminLoginRequest adminLoginRequest) throws AuthException;

    public GoogleLoginResponseDTO googleLogin(GoogleLoginRequestDTO googleLoginRequestDTO) throws AuthException;

    public JWTTokenDTO completeGoogleRegistration(GoogleRegistrationRequestDTO requestDTO) throws AuthException;
}
