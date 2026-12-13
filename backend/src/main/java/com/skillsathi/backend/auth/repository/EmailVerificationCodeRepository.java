package com.skillsathi.backend.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skillsathi.backend.auth.entity.EmailVerificationCode;

public interface EmailVerificationCodeRepository extends JpaRepository<EmailVerificationCode, Integer> {

    Optional<EmailVerificationCode> findByEmailId(String emailId);

}
