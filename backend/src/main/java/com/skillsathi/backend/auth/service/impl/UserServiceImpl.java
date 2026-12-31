package com.skillsathi.backend.auth.service.impl;

import com.skillsathi.backend.utility.config.AsyncConfig;
import com.skillsathi.backend.utility.service.EmailService;
import com.skillsathi.backend.utility.service.JWTService;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;

import com.cloudinary.Cloudinary;
import com.skillsathi.backend.auth.constants.EnumConstants.UserRole;
import com.skillsathi.backend.auth.constants.Constants;
import com.skillsathi.backend.auth.constants.EnumConstants.AuthMethod;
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
import com.skillsathi.backend.auth.entity.EmailVerificationCode;
import com.skillsathi.backend.auth.entity.User;
import com.skillsathi.backend.auth.entity.UserAuthProvider;
import com.skillsathi.backend.auth.exception.AuthException;
import com.skillsathi.backend.auth.exception.InvalidFileException;
import com.skillsathi.backend.auth.repository.EmailVerificationCodeRepository;
import com.skillsathi.backend.auth.repository.UserRepository;
import com.skillsathi.backend.auth.repository.UserAuthProviderRepository;
import com.skillsathi.backend.auth.service.ImageFileService;
import com.skillsathi.backend.auth.service.UserService;
import com.skillsathi.backend.utility.service.OTPService;

@Service
@Transactional(rollbackFor = Exception.class, noRollbackFor = AuthException.class)
public class UserServiceImpl implements UserService {

    @Value("${app.admin.magicKey}")
    private String adminMagicKey;

    @Value("${app.admin.userName}")
    private String adminUserName;

    @Value("${app.admin.userEmail}")
    private String adminUserEmail;

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    private final ModelMapper modelMapper = new ModelMapper();

    private final EmailService emailService;

    private final UserRepository userRepository;

    private final UserAuthProviderRepository userAuthProviderRepository;

    private final PasswordEncoder passwordEncoder;

    private final OTPService otpService;

    private final EmailVerificationCodeRepository emailVerificationCodeRepository;

    private final JWTService jwtService;

    private final ImageFileService imageFileService;

    private static final List<String> ALLOWED_EXTENSION = List.of("jpg", "jpeg", "png");

    private static final Integer MAX_FILE_SIZE = 1024 * 1024;

    UserServiceImpl(UserRepository userRepository, UserAuthProviderRepository userAuthProviderRepository,
            PasswordEncoder passwordEncoder, OTPService otpService,
            EmailVerificationCodeRepository emailVerificationCodeRepository, EmailService emailService,
            JWTService jwtService, Cloudinary cloudinary, ImageFileService imageFileService, AsyncConfig asyncConfig) {
        this.userRepository = userRepository;
        this.userAuthProviderRepository = userAuthProviderRepository;
        this.emailVerificationCodeRepository = emailVerificationCodeRepository;
        this.passwordEncoder = passwordEncoder;
        this.otpService = otpService;
        this.emailService = emailService;
        this.jwtService = jwtService;
        this.imageFileService = imageFileService;
    }

    /**
     * Handles the user registration Logic
     */
    public RegisterResponseDTO registerUser(RegisterRequestDTO registerRequestDTO) throws AuthException {
        try {
            // Validate the userName and emailId
            String userName = registerRequestDTO.getUserName();
            String emailId = registerRequestDTO.getEmailId();

            if (userName == null || userName.isBlank()) {
                throw new AuthException("Username is required.");
            }

            if (emailId == null || emailId.isBlank()) {
                throw new AuthException("Email address is required.");
            }

            // Validates the uniqueness of the emaiId and the username
            Optional<User> userOptional = userRepository.findByUserName(userName);
            if (userOptional.isPresent()) {
                throw new AuthException("Username already exists.");
            }
            userOptional = userRepository.findByEmailId(emailId);
            if (!userOptional.isEmpty()) {
                throw new AuthException("EmailId already exists.");
            }

            // Create the user Entity and Save it in Database
            User user = modelMapper.map(registerRequestDTO, User.class);
            user.setPasswordHash(passwordEncoder.encode(registerRequestDTO.getPassword()));
            user.setIsEmailVerified(false);
            user = userRepository.save(user);

            // Creates an auth provider entity corresponding to user
            UserAuthProvider authProvider = new UserAuthProvider();
            authProvider.setUser(user);
            authProvider.setProvider(AuthMethod.EMAIL_PASSWORD);
            authProvider.setProviderId(user.getId());
            userAuthProviderRepository.save(authProvider);

            // Handle OTP Generation and Sending Logic
            String message = generateOTPAndSend(user.getEmailId());
            UserDTO userDTO = modelMapper.map(user, UserDTO.class);
            RegisterResponseDTO response = new RegisterResponseDTO();
            response.setMessage(message);
            response.setUserDTO(userDTO);
            return response;
        } catch (AuthException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Unable to register user.", e);
        }
    }

    /**
     * Handles OTP Generation Logic
     */
    public String generateOTPAndSend(String email) throws AuthException {
        try {
            // Validate EmailId
            if (email.isBlank()) {
                throw new AuthException("Invalid EmailId");
            }

            User user = userRepository.findByEmailId(email).orElseThrow(() -> new AuthException("Invalid User."));
            String otp = otpService.generateOTP();

            Optional<EmailVerificationCode> emailVerificationCodeOptional = emailVerificationCodeRepository
                    .findByEmailId(email);

            // Generates the OTP for emailVerification and send on emailId
            if (emailVerificationCodeOptional.isEmpty()) {
                EmailVerificationCode emailVerificationCode = new EmailVerificationCode();
                emailVerificationCode.setEmailId(user.getEmailId());
                emailVerificationCode.setOtpHash(passwordEncoder.encode(otp));
                emailVerificationCode.setExpiresAt(LocalDateTime.now().plusMinutes(5));
                emailVerificationCode.setNoOfAttempts(0);
                emailVerificationCode.setIsUsed(false);
                emailVerificationCodeRepository.save(emailVerificationCode);
                emailService.sendEmail(user.getEmailId(), "OTP for Email Verification", otp);
            } else {
                EmailVerificationCode emailVerificationCode = emailVerificationCodeOptional.get();
                emailVerificationCode.setOtpHash(passwordEncoder.encode(otp));
                emailVerificationCode.setExpiresAt(LocalDateTime.now().plusMinutes(5));
                emailVerificationCode.setNoOfAttempts(0);
                emailVerificationCode.setIsUsed(false);
                emailVerificationCodeRepository.save(emailVerificationCode);
                emailService.sendEmail(user.getEmailId(), "OTP for Email Verification", otp);
            }
            return "OTP Generated and Sent on Email ID.";
        } catch (AuthException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Unable to generate verification code.", e);
        }
    }

    /**
     * Handles OTP verification Logic for an emailId
     */
    public Boolean validateOTP(OTPRequestDTO otpRequestDTO) throws AuthException {
        try {
            // Validate emailId and OTP
            String emailId = otpRequestDTO.getEmail();
            String otp = otpRequestDTO.getOtp();

            if (emailId == null || emailId.isEmpty()) {
                throw new AuthException("Invalid or Empty EmailId.");
            }

            if (otp == null || otp.isEmpty()) {
                throw new AuthException("Invalid or Empty OTP.");
            }

            EmailVerificationCode emailVerificationCode = emailVerificationCodeRepository.findByEmailId(emailId)
                    .orElseThrow(() -> new AuthException("Invalid EmailId."));

            if (emailVerificationCode.getIsUsed()) {
                throw new AuthException("Invalid OTP.");
            }

            if (emailVerificationCode.getNoOfAttempts() >= 3) {
                throw new AuthException("Maximum OTP verification attempts exceeded.");
            }

            if (emailVerificationCode.getExpiresAt().isBefore(LocalDateTime.now())) {
                throw new AuthException("OTP has expired.");
            }

            // Update the No of Attempts and isUsed State of OTP
            Boolean result = passwordEncoder.matches(otp, emailVerificationCode.getOtpHash());
            emailVerificationCode.setNoOfAttempts(emailVerificationCode.getNoOfAttempts() + 1);
            if(result) emailVerificationCode.setIsUsed(true);
            emailVerificationCodeRepository.save(emailVerificationCode);

            if (!result) {
                throw new AuthException("Incorrect OTP.");
            }

            // Set Email Verified if OTP Matches
            User user = userRepository.findByEmailId(emailId)
                    .orElseThrow(() -> new AuthException("User Does not exits."));
            user.setIsEmailVerified(true);
            userRepository.save(user);

            return true;
        } catch (AuthException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Unable to validate verification code.", e);
        }
    }

    /**
     * Handles User Login through Email/Password Flow
     */
    public JWTTokenDTO loginUser(LoginRequestDTO requestDTO) throws AuthException {
        try {
            // Validate UserName or Email
            String userNameOrEmail = requestDTO.getUserNameOrEmailId();
            User user = null;
            if (isEmail(userNameOrEmail)) {
                user = userRepository.findByEmailId(userNameOrEmail)
                        .orElseThrow(() -> new AuthException("EmailId does not exists."));
            } else {
                user = userRepository.findByUserName(userNameOrEmail)
                        .orElseThrow(() -> new AuthException("Username does not exists."));
            }

            // Validate Password
            Boolean result = passwordEncoder.matches(requestDTO.getPassword(), user.getPasswordHash());

            if (!result) {
                throw new AuthException("Incorrect user Password!");
            }

            ensureEmailPasswordProvider(user);

            UserDTO userDTO = modelMapper.map(user, UserDTO.class);
            JWTTokenDTO jwtTokenDTO = new JWTTokenDTO();
            jwtTokenDTO.setUserDTO(userDTO);

            // Do not issue tokens until the account has verified ownership of its email.
            if (!Boolean.TRUE.equals(user.getIsEmailVerified())) {
                generateOTPAndSend(user.getEmailId());
                return jwtTokenDTO;
            }

            String accessToken = jwtService.generateToken(user.getId(), user.getUserName(), user.getEmailId(),
                    UserRole.USER,
                    JWTService.TokenType.ACCESS_TOKEN);
            String refreshToken = jwtService.generateToken(user.getId(), user.getUserName(), user.getEmailId(),
                    UserRole.USER,
                    JWTService.TokenType.REFRESH_TOKEN);
            jwtTokenDTO.setAccessToken(accessToken);
            jwtTokenDTO.setRefreshToken(refreshToken);
            return jwtTokenDTO;
        } catch (AuthException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Unable to log in.", e);
        }
    }

    /** 
     * Finds a user by ID and maps the entity to the public profile DTO. 
     */
    public UserDTO getUserProfile(Integer userId) throws AuthException {
        try {
            User user = userRepository.findById(userId).orElseThrow(() -> new AuthException("Invalid UserId"));

            UserDTO userDTO = modelMapper.map(user, UserDTO.class);

            return userDTO;
        } catch (AuthException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Unable to load user profile.", e);
        }
    }

    /** 
     * Refresh Access Token using Refresh Token
     */
    public JWTTokenDTO refreshTokens(String refreshToken) throws AuthException {
        try {
            // Validates the Refresh Token
            if (refreshToken == null || refreshToken.isBlank()) {
                throw new AuthException("Refresh token is required.");
            }
            JWTTokenDTO tokens = new JWTTokenDTO();
            Map<String, Object> claims = jwtService.decodeRefreshToken(refreshToken);
            Integer userId = ((Number) claims.get(Constants.USER_ID)).intValue();
            String role = (String) claims.get(Constants.ROLE);

            // User refreshes re-check account existence and verification; admin
            // refreshes use the currently configured administrator identity.
            if (UserRole.USER.toString().equals(role)) {
                User user = userRepository.findById(userId)
                        .orElseThrow(() -> new AuthException("Invalid user."));

                if (!Boolean.TRUE.equals(user.getIsEmailVerified())) {
                    throw new AuthException("Email must be verified before login.");
                }

                tokens.setUserDTO(modelMapper.map(user, UserDTO.class));
                tokens.setAccessToken(
                        jwtService.generateToken(user.getId(), user.getUserName(), user.getEmailId(), UserRole.USER,
                                JWTService.TokenType.ACCESS_TOKEN));
                tokens.setRefreshToken(
                        jwtService.generateToken(user.getId(), user.getUserName(), user.getEmailId(), UserRole.USER,
                                JWTService.TokenType.REFRESH_TOKEN));
            } else {
                tokens.setAccessToken(jwtService.generateToken(1, adminUserName, adminUserEmail, UserRole.ADMIN,
                        JWTService.TokenType.ACCESS_TOKEN));
                tokens.setRefreshToken(jwtService.generateToken(1, adminUserName, adminUserEmail, UserRole.ADMIN,
                        JWTService.TokenType.REFRESH_TOKEN));
            }
            return tokens;
        } catch (AuthException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to refresh tokens.", ex);
        }
    }

    /**
     * Resets a password by username or email after verifying the stored OTP hash
     * expiry, use state, and attempt limit. Failed OTP checks consume an attempt;
     * on success the password is re-hashed and the OTP is deleted.
     */
    public void updateUserPassword(String otp, String userNameOrEmail, String newPassword) throws AuthException {
        try {
            if (otp == null || otp.isBlank() || userNameOrEmail == null || userNameOrEmail.isBlank()
                    || newPassword == null || newPassword.isBlank()) {
                throw new AuthException("OTP, account identifier, and new password are required.");
            }

            User user;
            if (isEmail(userNameOrEmail)) {
                user = userRepository.findByEmailId(userNameOrEmail)
                        .orElseThrow(() -> new AuthException("EmailId does not exists."));
            } else {
                user = userRepository.findByUserName(userNameOrEmail)
                        .orElseThrow(() -> new AuthException("Username does not exists."));
            }
            EmailVerificationCode emailVerificationCode = emailVerificationCodeRepository
                    .findByEmailId(user.getEmailId())
                    .orElseThrow(() -> new AuthException("OTP not found!"));

            if (emailVerificationCode.getIsUsed() == null || emailVerificationCode.getIsUsed()) {
                throw new AuthException("OTP is invalid.");
            }
            if (emailVerificationCode.getNoOfAttempts() == null || emailVerificationCode.getNoOfAttempts() >= 3) {
                throw new AuthException("Maximum OTP verification attempts exceeded.");
            }
            if (emailVerificationCode.getExpiresAt() == null
                    || !emailVerificationCode.getExpiresAt().isAfter(LocalDateTime.now())) {
                throw new AuthException("OTP Expired.");
            }

            boolean matches = emailVerificationCode.getOtpHash() != null
                    && passwordEncoder.matches(otp, emailVerificationCode.getOtpHash());
            emailVerificationCode.setNoOfAttempts(emailVerificationCode.getNoOfAttempts() + 1);
            if (!matches) {
                emailVerificationCodeRepository.save(emailVerificationCode);
                throw new AuthException("Incorrect OTP Found!");
            }

            user.setPasswordHash(passwordEncoder.encode(newPassword));

            userRepository.save(user);
            emailVerificationCodeRepository.delete(emailVerificationCode);
        } catch (AuthException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Unable to update password.", e);
        }
    }

    /**
     * Applies only non-null profile fields. A non-empty image is validated and
     * uploaded before its URL/public ID replace the stored values. Failure to
     * delete the old remote image is logged and does not fail the profile update.
     */
    public UserDTO updateUserProfile(UpdateProfileRequestDTO profileUpdateDTO, MultipartFile file, Integer userId)
            throws AuthException, InvalidFileException {
        try {
            User user = userRepository.findById(userId).orElseThrow(() -> new AuthException("Invalid user Id"));
            if (profileUpdateDTO.getFirstName() != null)
                user.setFirstName(profileUpdateDTO.getFirstName());
            if (profileUpdateDTO.getLastName() != null)
                user.setLastName(profileUpdateDTO.getLastName());
            if (profileUpdateDTO.getDescription() != null)
                user.setDescription(profileUpdateDTO.getDescription());

            if (file != null && !file.isEmpty()) {
                byte[] bytes = profileImageValidation(file);
                Map<?, ?> fileData;
                try {
                    fileData = imageFileService.uploadImage(bytes);
                } catch (IOException exception) {
                    throw new AuthException("Unable to store the profile image.");
                }
                String imageUrl = (String) fileData.get("secure_url");
                String publicId = (String) fileData.get("public_id");

                if (imageUrl == null || publicId == null) {
                    throw new AuthException("Image storage returned incomplete metadata.");
                }

                if (user.getAvatarPublicId() != null) {
                    try {
                        imageFileService.deleteImage(user.getAvatarPublicId());
                    } catch (IOException exception) {
                        logger.warn("Unable to remove previous profile image {}", user.getAvatarPublicId(), exception);
                    }
                }
                user.setProfileAvatar(imageUrl);
                user.setAvatarPublicId(publicId);
            }

            User savedUser = userRepository.save(user);
            return modelMapper.map(savedUser, UserDTO.class);
        } catch (InvalidFileException e) {
            throw new InvalidFileException(e.getMessage());
        } catch (AuthException e) {
            throw new AuthException(e.getMessage());
        }
    }

    /** 
     * Distinguishes the supported email-shaped login identifier from usernames. 
     */
    private boolean isEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        String emailRegexp = "^([A-Za-z0-9]+@[A-Za-z0-9]+\\.[A-Za-z]{2,})$";
        return email.matches(emailRegexp);
    }

    /**
     * Rejects missing filenames, unsupported extensions, files over 1 MB, and
     * content that ImageIO cannot decode before attempting the remote upload.
     */
    private byte[] profileImageValidation(MultipartFile file) throws InvalidFileException {
        try {
            String fileName = file.getOriginalFilename();

            if (fileName == null || fileName.isEmpty() || !fileName.contains(".")) {
                throw new InvalidFileException("Invalid File Name");
            }

            String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();

            if (extension.isEmpty()) {
                throw new InvalidFileException("Invalid file extension");
            }

            if (!ALLOWED_EXTENSION.contains(extension)) {
                throw new InvalidFileException("Unsupported File Extension");
            }

            if (file.getSize() > MAX_FILE_SIZE) {
                throw new InvalidFileException("File size must not exceed 1 MB.");
            }

            byte[] bytes;
            try {
                bytes = file.getBytes();
            } catch (IOException exception) {
                throw new InvalidFileException("Unable to read the uploaded image.");
            }

            try (ByteArrayInputStream input = new ByteArrayInputStream(bytes)) {
                BufferedImage image = ImageIO.read(input);
                if (image == null) {
                    throw new InvalidFileException("Invalid or corrupted image");
                }
            } catch (IOException exception) {
                throw new InvalidFileException("Unable to read the uploaded image.");
            }

            return bytes;
        } catch (Exception e) {
            throw new InvalidFileException(e.getMessage());
        }

    }

    /**
     * Handles the Admin Authentication Flow.
     */
    public JWTTokenDTO adminUserLogin(AdminLoginRequest adminLoginRequest) throws AuthException {
        try {
            // Validates the passcode or magicKey
            if (adminLoginRequest == null || adminLoginRequest.getPasscode() == null
                    || !adminMagicKey.equals(adminLoginRequest.getPasscode())) {
                throw new AuthException("Incorrect Magic Code.");
            }
            // Generate the AccessToken, RefreshToken and Return it.
            JWTTokenDTO tokens = new JWTTokenDTO();
            tokens.setAccessToken(jwtService.generateToken(1, adminUserName, adminUserEmail, UserRole.ADMIN,
                    JWTService.TokenType.ACCESS_TOKEN));
            tokens.setRefreshToken(jwtService.generateToken(1, adminUserName, adminUserEmail, UserRole.ADMIN,
                    JWTService.TokenType.REFRESH_TOKEN));
            return tokens;
        } catch (AuthException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Unable to authenticate administrator.", e);
        }
    }

    public GoogleLoginResponseDTO googleLogin(GoogleLoginRequestDTO requestDTO) throws AuthException {
        try {
            if (requestDTO == null || requestDTO.getIdToken().isBlank()) {
                throw new AuthException("Invalid Firebase Id Token.");
            }
            FirebaseToken firebaseToken = verifyGoogleIdToken(requestDTO.getIdToken());
            User user = userRepository.findByEmailId(firebaseToken.getEmail()).orElse(null);
            GoogleLoginResponseDTO response = new GoogleLoginResponseDTO();
            if (user == null) {
                response.setRegistrationRequired(true);
                return response;
            }
            ensureGoogleProvider(user, firebaseToken.getUid());
            user.setIsEmailVerified(true);
            userRepository.save(user);
            response.setRegistrationRequired(false);
            response.setUserDTO(modelMapper.map(user, UserDTO.class));
            response.setTokens(issueUserTokens(user));
            return response;
        } catch (AuthException e) {
            throw e;
        } catch (Exception e) {
            logger.warn("Firebase Google login failed", e);
            throw new IllegalStateException("Unable to complete Google login.", e);
        }
    }

    public JWTTokenDTO completeGoogleRegistration(GoogleRegistrationRequestDTO requestDTO) throws AuthException {
        try {
            if (requestDTO == null || requestDTO.getIdToken().isBlank()) {
                throw new AuthException("Invalid Firebase Id Token.");
            }
            FirebaseToken firebaseToken = verifyGoogleIdToken(requestDTO.getIdToken());
            if (userRepository.findByEmailId(firebaseToken.getEmail()).isPresent()) {
                throw new AuthException("An account with this email already exists. Sign in with Google instead.");
            }
            if (userRepository.findByUserName(requestDTO.getUserName()).isPresent()) {
                throw new AuthException("Username already exists.");
            }

            User user = new User();
            user.setEmailId(firebaseToken.getEmail());
            user.setUserName(requestDTO.getUserName());
            user.setFirstName(requestDTO.getFirstName());
            user.setLastName(requestDTO.getLastName());
            user.setIsEmailVerified(true);
            user.setPasswordHash(passwordEncoder.encode(UUID.randomUUID().toString()));
            user = userRepository.save(user);
            ensureGoogleProvider(user, firebaseToken.getUid());

            return issueUserTokens(user);
        } catch (AuthException e) {
            throw e;
        } catch (Exception e) {
            logger.warn("Firebase Google registration completion failed", e);
            throw new IllegalStateException("Unable to complete Google registration.", e);
        }
    }

    private FirebaseToken verifyGoogleIdToken(String idToken) throws AuthException {
        if (idToken == null || idToken.isBlank())
            throw new AuthException("Firebase ID token is required.");
        try {
            FirebaseToken token = FirebaseAuth.getInstance().verifyIdToken(idToken);
            if (token.getEmail() == null || token.getEmail().isBlank()
                    || !Boolean.TRUE.equals(token.isEmailVerified())) {
                throw new AuthException("A verified email is required for Google login.");
            }
            return token;
        } catch (AuthException e) {
            throw e;
        } catch (Exception e) {
            throw new AuthException("Invalid or unverifiable Firebase ID token.");
        }
    }

    private void ensureGoogleProvider(User user, String firebaseUid) {
        Optional<UserAuthProvider> existingProvider = userAuthProviderRepository.findByUserId(user.getId());
        if (existingProvider.isPresent()) {
            UserAuthProvider provider = existingProvider.get();
            int providerId = firebaseUid.hashCode() & Integer.MAX_VALUE;
            if (provider.getProvider() == AuthMethod.GOOGLE || provider.getProvider() == AuthMethod.BOTH) {
                if (provider.getProviderId() != providerId) {
                    throw new IllegalStateException("Google account is already linked to a different provider ID.");
                }
            } else {
                provider.setProvider(AuthMethod.BOTH);
                provider.setProviderId(providerId);
                userAuthProviderRepository.save(provider);
            }
            if (provider.getProviderId() != providerId) {
                throw new IllegalStateException("Google account is already linked to a different provider ID.");
            }
        } else {
            UserAuthProvider provider = new UserAuthProvider();
            provider.setUser(user);
            provider.setProvider(AuthMethod.GOOGLE);
            provider.setProviderId(firebaseUid.hashCode() & Integer.MAX_VALUE);
            userAuthProviderRepository.save(provider);
        }
    }

    private void ensureEmailPasswordProvider(User user) {
        Optional<UserAuthProvider> existingProvider = userAuthProviderRepository.findByUserId(user.getId());
        if (existingProvider.isPresent()) {
            UserAuthProvider provider = existingProvider.get();
            if (provider.getProvider() == AuthMethod.GOOGLE) {
                provider.setProvider(AuthMethod.BOTH);
                userAuthProviderRepository.save(provider);
            }
        } else {
            UserAuthProvider provider = new UserAuthProvider();
            provider.setUser(user);
            provider.setProvider(AuthMethod.EMAIL_PASSWORD);
            provider.setProviderId(user.getId());
            userAuthProviderRepository.save(provider);
        }
    }

    private JWTTokenDTO issueUserTokens(User user) throws AuthException {
        try {
            JWTTokenDTO tokens = new JWTTokenDTO();
            tokens.setUserDTO(modelMapper.map(user, UserDTO.class));
            tokens.setAccessToken(
                    jwtService.generateToken(user.getId(), user.getUserName(), user.getEmailId(), UserRole.USER,
                            JWTService.TokenType.ACCESS_TOKEN));
            tokens.setRefreshToken(
                    jwtService.generateToken(user.getId(), user.getUserName(), user.getEmailId(), UserRole.USER,
                            JWTService.TokenType.REFRESH_TOKEN));
            return tokens;
        } catch (Exception e) {
            throw new IllegalStateException("Unable to issue tokens.", e);
        }
    }

}
