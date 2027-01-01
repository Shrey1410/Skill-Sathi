package com.skillsathi.backend.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skillsathi.backend.auth.entity.UserAuthProvider;
import com.skillsathi.backend.auth.constants.EnumConstants.AuthMethod;
import java.util.Optional;

public interface UserAuthProviderRepository extends JpaRepository<UserAuthProvider, Integer> {

    Optional<UserAuthProvider> findByProviderAndProviderId(AuthMethod provider, String providerId);

    Optional<UserAuthProvider> findByUserId(Integer userId);

}
