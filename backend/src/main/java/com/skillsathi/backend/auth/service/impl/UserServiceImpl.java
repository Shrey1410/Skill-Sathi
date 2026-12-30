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
import com.skillsathi.backend.auth.constants.EnumConstants.AuthProvider;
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
@Transactional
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
     * Registers an account after checking required identifiers and username/email
     * uniqueness. The password is stored only as a hash, email verification starts
     * immediately, and the returned response contains no authentication tokens.
     */
    public RegisterResponseDTO registerUser(RegisterRequestDTO registerRequestDTO) throws AuthException {
        try {
            String userName = registerRequestDTO.getUserName();
            String emailId = registerRequestDTO.getEmailId();

            if (userName == null || userName.isBlank()) {
                throw new AuthException("Username is required.");
            }

            if (emailId == null || emailId.isBlank()) {
                throw new AuthException("Email address is required.");
            }

            Optional<User> userOptional = userRepository.findByUserName(userName);
            if (userOptional.isPresent()) {
                throw new AuthException("Username already exists.");
            }
            userOptional = userRepository.findByEmailId(emailId);
            if (!userOptional.isEmpty()) {
                throw new AuthException("EmailId already exists.");
            }

            User user = modelMapper.map(registerRequestDTO, User.class);
            user.setPasswordHash(passwordEncoder.encode(registerRequestDTO.getPassword()));
            user.setIsEmailVerified(false);
            user = userRepository.save(user);
            String message = generateOTPAndSend(user.getEmailId());
            UserDTO userDTO = modelMapper.map(user, UserDTO.class);
            RegisterResponseDTO response = new RegisterResponseDTO();
            response.setMessage(message);
            response.setUserDTO(userDTO);
            return response;

        } catch (Exception e) {
            throw new AuthException(e.getMessage());
        }
    }

    /**
     * Generates a fresh five-minute OTP, stores only its password-encoder hash,
     * resets its attempt counter, and emails the plaintext code. A new record
     * replaces the account's current code through the repository's email key.
     */
    public String generateOTPAndSend(String email) throws AuthException {
        try {
            User user = userRepository.findByEmailId(email).orElseThrow(() -> new AuthException("Invalid User."));
            String otp = otpService.generateOTP();

            Optional<EmailVerificationCode> emailVerificationCodeOptional = emailVerificationCodeRepository
                    .findByEmailId(email);

            if (emailVerificationCodeOptional.isEmpty()) {
                EmailVerificationCode emailVerificationCode = new EmailVerificationCode();
                emailVerificationCode.setEmailId(user.getEmailId());
                emailVerificationCode.setOtpHash(passwordEncoder.encode(otp));
                emailVerificationCode.setExpiresAt(LocalDateTime.now().plusMinutes(5));
                emailVerificationCode.setNoOfAttempts(0);
                emailVerificationCodeRepository.save(emailVerificationCode);
                emailService.sendEmail(user.getEmailId(), "OTP for Email Verification", otp);
            } else {
                EmailVerificationCode emailVerificationCode = emailVerificationCodeOptional.get();
                emailVerificationCode.setOtpHash(passwordEncoder.encode(otp));
                emailVerificationCode.setExpiresAt(LocalDateTime.now().plusMinutes(5));
                emailVerificationCode.setNoOfAttempts(0);
                emailVerificationCodeRepository.save(emailVerificationCode);
                emailService.sendEmail(user.getEmailId(), "OTP for Email Verification", otp);
            }
            return "OTP Generated and Sent on Email ID.";
        } catch (Exception e) {
            throw new AuthException(e.getMessage());
        }
    }

    /**
     * Checks that the email and OTP are present, a code exists and is unexpired,
     * and fewer than three attempts have been used. Attempts are incremented
     * before comparing the hash, so incorrect codes count toward the limit.
     */
    public Boolean validateOTP(OTPRequestDTO otpRequestDTO) throws AuthException {
        try {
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

            if (emailVerificationCode.getNoOfAttempts() >= 3) {
                throw new AuthException("Maximum OTP verification attempts exceeded.");
            }

            if (emailVerificationCode.getExpiresAt().isBefore(LocalDateTime.now())) {
                throw new AuthException("OTP has expired.");
            }

            emailVerificationCode.setNoOfAttempts(emailVerificationCode.getNoOfAttempts() + 1);
            emailVerificationCodeRepository.save(emailVerificationCode);

            Boolean result = passwordEncoder.matches(otp, emailVerificationCode.getOtpHash());

            if (!result) {
                throw new AuthException("Incorrect OTP.");
            }

            User user = userRepository.findByEmailId(emailId)
                    .orElseThrow(() -> new AuthException("User Does not exits."));
            user.setIsEmailVerified(true);
            userRepository.save(user);

            return true;
        } catch (Exception e) {
            throw new AuthException(e.getMessage());
        }
    }

    /**
     * (non-Javadoc)
     * 
     * @see com.skillsathi.backend.auth.service.UserService#loginUser(com.skillsathi.backend.auth.dto.UserControllerDTO.LoginRequestDTO)
     */
    public JWTTokenDTO loginUser(LoginRequestDTO requestDTO) throws AuthException {
        try {
            String userNameOrEmail = requestDTO.getUserNameOrEmailId();
            User user = null;
            if (isEmail(userNameOrEmail)) {
                user = userRepository.findByEmailId(userNameOrEmail)
                        .orElseThrow(() -> new AuthException("EmailId does not exists."));
            } else {
                user = userRepository.findByUserName(userNameOrEmail)
                        .orElseThrow(() -> new AuthException("Username does not exists."));
            }

            Boolean result = passwordEncoder.matches(requestDTO.getPassword(), user.getPasswordHash());

            if (!result) {
                throw new AuthException("Incorrect user Password!");
            }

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
        } catch (Exception e) {
            throw new AuthException(e.getMessage());
        }
    }

    /** Finds a user by ID and maps the entity to the public profile DTO. */
    public UserDTO getUserProfile(Integer userId) throws AuthException {
        try {
            User user = userRepository.findById(userId).orElseThrow(() -> new AuthException("Invalid UserId"));

            UserDTO userDTO = modelMapper.map(user, UserDTO.class);

            return userDTO;
        } catch (Exception e) {
            throw new AuthException(e.getMessage());
        }
    }

    @Override
    public JWTTokenDTO refreshTokens(String refreshToken) throws AuthException {
        try {
            if (refreshToken == null || refreshToken.isBlank()) {
                throw new AuthException("Refresh token is required.");
            }
            JWTTokenDTO tokens = new JWTTokenDTO();
            Map<String, Object> claims = jwtService.decodeRefreshToken(refreshToken);
            Integer userId = ((Number) claims.get(JWTService.USER_ID)).intValue();
            String role = (String) claims.get(JWTService.ROLE);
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
                tokens.setAccessToken(jwtService.generateToken(null, adminUserName, adminUserEmail, UserRole.ADMIN,
                        JWTService.TokenType.ACCESS_TOKEN));
                tokens.setRefreshToken(jwtService.generateToken(null, adminUserName, adminUserEmail, UserRole.ADMIN,
                        JWTService.TokenType.REFRESH_TOKEN));
            }
            return tokens;
        } catch (Exception ex) {
            throw new AuthException(ex.getMessage());
        }
    }

    /**
     * Resets a password by username or email after verifying the stored OTP hash
     * and expiry. On success the password is re-hashed and the OTP is deleted;
     * incorrect attempts do not consume the email-verification attempt counter.
     */
    public void updateUserPassword(String otp, String userNameOrEmail, String newPassword) throws AuthException {
        try {
            User user = null;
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

            if (emailVerificationCode.getExpiresAt().isBefore(LocalDateTime.now())) {
                throw new AuthException("OTP Expired.");
            }

            if (!passwordEncoder.matches(otp, emailVerificationCode.getOtpHash())) {
                throw new AuthException("Incorrect OTP Found!");
            }

            user.setPasswordHash(passwordEncoder.encode(newPassword));

            userRepository.save(user);
            emailVerificationCodeRepository.delete(emailVerificationCode);
        } catch (Exception e) {
            throw new AuthException(e.getMessage());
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

    /** Distinguishes the supported email-shaped login identifier from usernames. */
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
     * (non-Javadoc)
     * TODO: Comment to be added
     * 
     * @see com.skillsathi.backend.auth.service.UserService#adminUserLogin(com.skillsathi.backend.auth.dto.UserControllerDTO.AdminLoginRequest)
     */
    @Override
    public JWTTokenDTO adminUserLogin(AdminLoginRequest adminLoginRequest) throws AuthException {
        try {
            if (adminLoginRequest == null || adminLoginRequest.getPasscode() == null
                    || !adminMagicKey.equals(adminLoginRequest.getPasscode())) {
                throw new AuthException("Incorrect Magic Code.");
            }
            JWTTokenDTO tokens = new JWTTokenDTO();
            tokens.setAccessToken(jwtService.generateToken(123, adminUserName, adminUserEmail, UserRole.ADMIN,
                    JWTService.TokenType.ACCESS_TOKEN));
            tokens.setRefreshToken(jwtService.generateToken(123, adminUserName, adminUserEmail, UserRole.ADMIN,
                    JWTService.TokenType.REFRESH_TOKEN));
            return tokens;
        } catch (Exception e) {
            throw new AuthException(e.getMessage());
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
            response.setRegistrationRequired(false);
            response.setUserDTO(modelMapper.map(user, UserDTO.class));
            response.setTokens(issueUserTokens(user));
            return response;
        } catch (AuthException e) {
            throw e;
        } catch (Exception e) {
            logger.warn("Firebase Google login failed", e);
            throw new AuthException("Invalid or unverifiable Firebase ID token.");
        }
    }

    @Override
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
            throw new AuthException("Unable to complete Google registration.");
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
        if (userAuthProviderRepository.findByUserIdAndProvider(user.getId(), AuthProvider.GOOGLE_PROVIDER).isEmpty()) {
            UserAuthProvider provider = new UserAuthProvider();
            provider.setUser(user);
            provider.setProvider(AuthProvider.GOOGLE_PROVIDER);
            provider.setProviderId(firebaseUid.hashCode() & Integer.MAX_VALUE);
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
            throw new AuthException(e.getMessage());
        }
    }

}
