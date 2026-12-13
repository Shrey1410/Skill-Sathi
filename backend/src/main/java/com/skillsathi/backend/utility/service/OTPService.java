package com.skillsathi.backend.utility.service;

import java.security.SecureRandom;

import org.springframework.stereotype.Service;

/**
 * Generates cryptographically strong six-digit one-time passwords.
 */
@Service
public class OTPService {

    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * @return a zero-padded six-digit OTP
     */
    public String generateOTP() {
        int otp = secureRandom.nextInt(1_000_000);
        return String.format("%06d", otp);
    }

}
