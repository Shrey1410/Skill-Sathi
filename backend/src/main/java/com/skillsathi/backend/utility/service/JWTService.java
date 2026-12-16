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

    /** Supported JWT lifetimes and purposes. */
    public static enum TokenType {
        ACCESS_TOKEN, REFRESH_TOKEN
    }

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

    /** Generates a signed JWT containing user claims and the selected token type. */
    public String generateToken(Integer userId, String username, String email, UserRole role,
            JWTService.TokenType tokenType) {
        long expirationTime = switch (tokenType) {
            case ACCESS_TOKEN -> accessExpirationTime;
            case REFRESH_TOKEN -> refreshExpirationTime;
        };
        JwtClaimsSet jwtClaimsSet = JwtClaimsSet.builder()
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusMillis(expirationTime))
                .claim("tokenType", tokenType.name())
                .claim("userId", userId)
                .claim("username", username)
                .claim("email", email)
                .claim("role", role.toString())
                .build();
        JwsHeader jwsHeader = JwsHeader.with(SignatureAlgorithm.RS256).build();
        JwtEncoderParameters jwtEncoderParameters = JwtEncoderParameters.from(jwsHeader, jwtClaimsSet);
        Jwt jwt = jwtEncoder.encode(jwtEncoderParameters);
        return jwt.getTokenValue();
    }

    /** Decodes a JWT and returns its claims after signature and expiry checks. */
    public Map<String, Object> decodeToken(String token) {
        Jwt jwt = jwtDecoder.decode(token);
        return jwt.getClaims();
    }

    /** Decodes a JWT and rejects it unless its token type is refresh. */
    public Map<String, Object> decodeRefreshToken(String token) {
        Map<String, Object> claims = decodeToken(token);
        if (!TokenType.REFRESH_TOKEN.name().equals(claims.get("tokenType"))) {
            throw new JwtException("Refresh token required.");
        }
        return claims;
    }

}
