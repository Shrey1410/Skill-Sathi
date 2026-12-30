package com.skillsathi.backend.auth.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.skillsathi.backend.auth.dto.UserControllerDTO.AdminLoginRequest;
import com.skillsathi.backend.auth.dto.UserControllerDTO.GoogleLoginRequestDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.GoogleRegistrationRequestDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.GoogleLoginResponseDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.JWTTokenDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.LoginRequestDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.OTPRequestDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.OTPVerificationResponse;
import com.skillsathi.backend.auth.dto.UserControllerDTO.RegisterRequestDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.RegisterResponseDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.UserDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.UpdateProfileRequestDTO;
import com.skillsathi.backend.auth.dto.UserControllerDTO.UpdatePasswordRequestDTO;
import com.skillsathi.backend.auth.exception.AuthException;
import com.skillsathi.backend.auth.service.UserService;

import jakarta.validation.Valid;

import java.time.Duration;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import com.skillsathi.backend.auth.exception.InvalidFileException;

/**
 * Exposes authentication and authenticated user profile endpoints.
 */
@RestController
@RequestMapping("/api/v1/auth")
@Validated
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    public static final String ACCESS_TOKEN = "accessToken";
    public static final String REFRESH_TOKEN = "refreshToken";

    private static final Integer EXPIRATION_REFRESH = 7;
    private static final Integer EXPIRATION_ACCESS = 15;

    /**
     * Authenticates the configured administrator using the configured
     * passcode/magicKey.
     * Both tokens are returned as secure, HTTP-only cookies; no token is exposed
     * in the response body.
     */
    @PostMapping("/admin/login")
    public ResponseEntity<String> adminUserLogin(@RequestBody @Valid AdminLoginRequest adminLoginRequest)
            throws AuthException {
        JWTTokenDTO tokens = userService.adminUserLogin(adminLoginRequest);

        ResponseCookie accessTokenCookie = ResponseCookie.from(ACCESS_TOKEN, tokens.getAccessToken())
                .httpOnly(true).secure(true).sameSite("Strict").path("/").maxAge(Duration.ofMinutes(EXPIRATION_ACCESS))
                .build();

        ResponseCookie refreshTokenCookie = ResponseCookie.from(REFRESH_TOKEN, tokens.getRefreshToken())
                .httpOnly(true).secure(true).sameSite("Strict").path("/api/v1/auth/refresh")
                .maxAge(Duration.ofDays(EXPIRATION_REFRESH)).build();

        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.SET_COOKIE, accessTokenCookie.toString());
        headers.add(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString());
        return new ResponseEntity<>("Admin Logged In Successfully", headers, HttpStatus.OK);
    }

    /**
     * Registers a user and starts email verification without issuing tokens.
     * 
     * @param requestDTO validated registration fields
     * @return created user and verification message
     * @throws AuthException if the username or email is already in use
     */
    @PostMapping("/register")
    public ResponseEntity<RegisterResponseDTO> registerUser(@RequestBody @Valid RegisterRequestDTO requestDTO)
            throws AuthException {
        RegisterResponseDTO responseDTO = userService.registerUser(requestDTO);
        return new ResponseEntity<RegisterResponseDTO>(responseDTO, HttpStatus.CREATED);
    }

    /**
     * Verifies the email OTP supplied in the request.
     * 
     * @param otpRequestDTO validated email and six-digit OTP
     * @return verification result and message
     * @throws AuthException if the OTP is expired, incorrect, or exhausted
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<OTPVerificationResponse> verifyOTP(@RequestBody @Valid OTPRequestDTO otpRequestDTO)
            throws AuthException {
        Boolean result = userService.validateOTP(otpRequestDTO);
        OTPVerificationResponse otpVerificationResponse = new OTPVerificationResponse();
        otpVerificationResponse.setIsVerified(result);
        otpVerificationResponse.setMessage("OTP verified successfully.");
        return new ResponseEntity<OTPVerificationResponse>(otpVerificationResponse, HttpStatus.OK);
    }

    /**
     * Generates and emails a new verification OTP.
     * 
     * @param email recipient email address
     * @return delivery status message
     * @throws AuthException if no account exists for the email
     */
    @GetMapping("/new-otp")
    public ResponseEntity<String> generateNewOTP(@RequestParam String email) throws AuthException {
        String result = userService.generateOTPAndSend(email);
        return new ResponseEntity<String>(result, HttpStatus.OK);
    }

    /**
     * Authenticates with a username or email and password. Unverified accounts
     * receive a new OTP and a forbidden response; verified accounts receive
     * their profile with tokens set as HTTP-only cookies.
     * 
     * @param requestDTO login credentials
     * @return the user profile and, on success, token cookies
     * @throws AuthException if the account or password is invalid
     */
    @PostMapping("/login")
    public ResponseEntity<UserDTO> loginUser(@RequestBody @Valid LoginRequestDTO requestDTO) throws AuthException {
        JWTTokenDTO jwtTokenDTO = userService.loginUser(requestDTO);
        if (jwtTokenDTO.getAccessToken() == null || jwtTokenDTO.getRefreshToken() == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(jwtTokenDTO.getUserDTO());
        }
        return tokenResponse(jwtTokenDTO);
    }

    /**
     * Exchanges the refresh-token cookie for a rotated token pair.
     * 
     * @param refreshToken optional refresh-token cookie
     * @return the user profile and replacement token cookies
     * @throws AuthException if the cookie is missing or invalid, or the account is
     *                       unverified
     */
    @PostMapping("/refresh")
    public ResponseEntity<UserDTO> refreshTokens(
            @CookieValue(value = "refreshToken", required = false) String refreshToken)
            throws AuthException {
        return tokenResponse(userService.refreshTokens(refreshToken));
    }

    /**
     * Writes a newly issued token pair to cookies and returns only the user DTO.
     * Cookie paths, lifetimes, SameSite, Secure, and HttpOnly settings are kept
     * consistent for login and refresh responses.
     */
    private ResponseEntity<UserDTO> tokenResponse(JWTTokenDTO jwtTokenDTO) {
        ResponseCookie accessTokenCookie = ResponseCookie.from("accessToken", jwtTokenDTO.getAccessToken())
                .httpOnly(true).secure(true).sameSite("Strict").path("/").maxAge(Duration.ofMinutes(15)).build();
        ResponseCookie refreshTokenCookie = ResponseCookie.from("refreshToken", jwtTokenDTO.getRefreshToken())
                .httpOnly(true).secure(true).sameSite("Strict").path("/api/v1/auth/refresh")
                .maxAge(Duration.ofDays(7)).build();
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.SET_COOKIE, accessTokenCookie.toString());
        headers.add(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString());
        return new ResponseEntity<>(jwtTokenDTO.getUserDTO(), headers, HttpStatus.OK);
    }

    /**
     * Replaces the password after validating the supplied email OTP.
     * 
     * @param requestDTO validated OTP, account identifier, and new password
     * @return confirmation message
     * @throws AuthException if the account or OTP is invalid or the OTP has expired
     */
    @PutMapping("/update-password")
    public ResponseEntity<String> updatePassword(@RequestBody @Valid UpdatePasswordRequestDTO requestDTO)
            throws AuthException {
        userService.updateUserPassword(requestDTO.getOtp(), requestDTO.getUserNameOrEmail(),
                requestDTO.getNewPassword());
        return new ResponseEntity<String>("Password updated successfully.", HttpStatus.OK);
    }

    /**
     * Clears the browser's access and refresh token cookies. This is client-side
     * logout; it does not revoke already issued JWTs on the server.
     *
     * @return confirmation and expired token cookies
     */
    @GetMapping("/logout")
    public ResponseEntity<String> logoutUser() {
        ResponseCookie accessTokenCookie = ResponseCookie.from("accessToken", "")
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/")
                .maxAge(Duration.ZERO)
                .build();

        ResponseCookie refreshTokenCookie = ResponseCookie.from("refreshToken", "")
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/api/v1/auth/refresh")
                .maxAge(Duration.ZERO)
                .build();

        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(HttpHeaders.SET_COOKIE, accessTokenCookie.toString());
        httpHeaders.add(HttpHeaders.SET_COOKIE, refreshTokenCookie.toString());

        return new ResponseEntity<String>("User Logged Out successfully", httpHeaders, HttpStatus.OK);
    }

    /**
     * Updates the current user's profile and optional profile image. The user ID
     * comes from the access-token principal, never from request data.
     * 
     * @param requestDTO   profile fields to update
     * @param profileImage optional image file
     * @param jwt          authenticated principal
     * @return updated profile
     * @throws AuthException        if image storage fails or the authenticated user
     *                              cannot be found
     * @throws InvalidFileException if the supplied image is invalid or unreadable
     */
    @PutMapping("/user-profile")
    public ResponseEntity<UserDTO> updateUserProfile(@RequestPart("profile") @Valid UpdateProfileRequestDTO requestDTO,
            @RequestPart(value = "profileImage", required = false) MultipartFile profileImage,
            @AuthenticationPrincipal Jwt jwt) throws AuthException, InvalidFileException {
        return new ResponseEntity<UserDTO>(userService.updateUserProfile(requestDTO, profileImage,
                authenticatedUserId(jwt)), HttpStatus.OK);
    }

    /**
     * Returns the authenticated user's profile.
     * 
     * @param jwt authenticated principal containing the user ID
     * @return current profile
     * @throws AuthException if the principal has no user ID or the user does not
     *                       exist
     */
    @GetMapping("/user-profile")
    public ResponseEntity<UserDTO> getUserProfile(@AuthenticationPrincipal Jwt jwt) throws AuthException {
        Integer userId = authenticatedUserId(jwt);
        if (userId == null)
            throw new AuthException("User is not Authenticated");
        return new ResponseEntity<UserDTO>(userService.getUserProfile(userId), HttpStatus.OK);
    }

    @PostMapping("/google")
    public ResponseEntity<?> loginUsingGoogle(@RequestBody @Valid GoogleLoginRequestDTO googleLoginRequestBody) throws AuthException {
        GoogleLoginResponseDTO result = userService.googleLogin(googleLoginRequestBody);
        if (result.isRegistrationRequired()) {
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(result);
        }
        return tokenResponse(result.getTokens());
    }

    @PostMapping("/google/complete-registration")
    public ResponseEntity<UserDTO> completeGoogleRegistration(
            @RequestBody @Valid GoogleRegistrationRequestDTO requestDTO) throws AuthException {
        return tokenResponse(userService.completeGoogleRegistration(requestDTO));
    }

    /** Extracts the authenticated user's ID and rejects requests without a JWT. */
    private Integer authenticatedUserId(Jwt jwt) {
        if (jwt == null) {
            throw new BadCredentialsException("Authentication required.");
        }
        Object claim = jwt.getClaim("userId");
        if (claim instanceof Number userId) {
            return userId.intValue();
        }
        return null;
    }

}
