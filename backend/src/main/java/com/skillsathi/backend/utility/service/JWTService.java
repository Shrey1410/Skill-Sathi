package com.skillsathi.backend.utility.service;

import org.springframework.stereotype.Service;

import com.skillsathi.backend.auth.constants.EnumConstants.UserRole;

import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import java.time.Instant;
import java.util.Map;

import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;

/**
 * Creates and validates access and refresh JWTs.
 */
@Service
public class JWTService {

    /** Supported JWT Types. */
    public static enum TokenType {
        ACCESS_TOKEN, REFRESH_TOKEN
    }

    public static String TOKEN_TYPE = "tokenType";
    public static String USER_ID = "userId";
    public static String USER_NAME = "username";
    public static String EMAIL = "email";
    public static String ROLE = "role";

    // Access tokens expire after 15 minutes.
    private final Long accessExpirationTime = 900000L;

    // Refresh tokens expire after seven days.
    private final Long refreshExpirationTime = 604800000L;

    private final JwtEncoder jwtEncoder;

    private final JwtDecoder jwtDecoder;

    public JWTService(JwtEncoder jwtEncoder, JwtDecoder jwtDecoder) {
        this.jwtDecoder = jwtDecoder;
        this.jwtEncoder = jwtEncoder;
    }

    /**
     * Generates a signed JWT containing user claims and the selected token type.
     */
    public String generateToken(Integer userId, String username, String email, UserRole role,
            JWTService.TokenType tokenType) throws Exception {
        try {
            // Select the JWT expirationTime according to the Token Type.
            long expirationTime = switch (tokenType) {
                case ACCESS_TOKEN -> accessExpirationTime;
                case REFRESH_TOKEN -> refreshExpirationTime;
            };

            // JWT Generation Logic
            JwtClaimsSet jwtClaimsSet = JwtClaimsSet.builder()
                    .issuedAt(Instant.now())
                    .expiresAt(Instant.now().plusMillis(expirationTime))
                    .claim(TOKEN_TYPE, tokenType.name())
                    .claim(USER_ID, userId)
                    .claim(USER_NAME, username)
                    .claim(EMAIL, email)
                    .claim(ROLE, role.toString())
                    .build();
            JwsHeader jwsHeader = JwsHeader.with(SignatureAlgorithm.RS256).build();
            JwtEncoderParameters jwtEncoderParameters = JwtEncoderParameters.from(jwsHeader, jwtClaimsSet);
            Jwt jwt = jwtEncoder.encode(jwtEncoderParameters);
            return jwt.getTokenValue();
        } catch (Exception e) {
            throw new Exception(
                    "Error in generating JWT Token for username: " + username + " role: " + role.toString());
        }
    }

    /** Decodes a JWT and returns its claims after signature and expiry checks. */
    public Map<String, Object> decodeToken(String token) throws Exception {
        try {
            Jwt jwt = jwtDecoder.decode(token);
            return jwt.getClaims();
        } catch (Exception e) {
            throw new Exception("Error in decoding JWT Token: " + e.getMessage());
        }
    }

    /** Decodes a JWT and rejects it unless its token type is refresh. */
    public Map<String, Object> decodeRefreshToken(String token) throws Exception {
        try {
            Map<String, Object> claims = decodeToken(token);
            if (!TokenType.REFRESH_TOKEN.name().equals(claims.get(TOKEN_TYPE))) {
                throw new JwtException("Refresh token required.");
            }
            return claims;
        } catch (Exception e) {
            throw new Exception(e.getMessage());
        }
    }

}
