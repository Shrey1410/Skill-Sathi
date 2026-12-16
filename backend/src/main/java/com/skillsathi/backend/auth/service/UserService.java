package com.skillsathi.backend.auth.service;

import com.skillsathi.backend.auth.dto.UserControllerDTO.AdminLoginRequest;
import com.skillsathi.backend.auth.dto.UserControllerDTO.JWTTokenDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.LoginRequestDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.OTPRequestDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.RegisterRequestDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.RegisterResponseDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.UserDTO;
import com.skillsathi.backend.auth.exception.AuthException;
import com.skillsathi.backend.auth.exception.InvalidFileException;
import org.springframework.web.multipart.MultipartFile;

/** Defines authentication, password, and user-profile operations. */
public interface UserService {

    public RegisterResponseDTO registerUser(RegisterRequestDTO registerRequestDTO) throws AuthException;

    public Boolean validateOTP(OTPRequestDTO otpRequestDTO) throws AuthException;

    public String generateOTPAndSend(String email) throws AuthException;

    public JWTTokenDTO loginUser(LoginRequestDTO requestDTO) throws AuthException;

    public JWTTokenDTO refreshTokens(String refreshToken) throws AuthException;

    public UserDTO getUserProfile(Integer userId) throws AuthException;

    public UserDTO updateUserProfile(UserDTO profileDTO, MultipartFile profileImage, Integer userId)
            throws AuthException, InvalidFileException;

    public void updateUserPassword(String otp, String userId, String newPassword) throws AuthException;

    public JWTTokenDTO adminUserLogin(AdminLoginRequest adminLoginRequest) throws AuthException;
}
