package com.skillsathi.backend.auth.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skillsathi.backend.auth.entity.UserAuthProvider;

public interface UserAuthProviderRepository extends JpaRepository<UserAuthProvider, Integer> {

}
