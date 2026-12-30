package com.skillsathi.backend.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skillsathi.backend.auth.entity.UserAuthProvider;
import com.skillsathi.backend.auth.constants.EnumConstants.AuthProvider;
import java.util.Optional;

public interface UserAuthProviderRepository extends JpaRepository<UserAuthProvider, Integer> {

    Optional<UserAuthProvider> findByProviderAndProviderId(AuthProvider provider, int providerId);

    Optional<UserAuthProvider> findByUserIdAndProvider(Integer userId, AuthProvider provider);

}
