package com.skillsathi.backend.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.skillsathi.backend.auth.entity.User;


public interface UserRepository extends JpaRepository<User, Integer> {

    public Optional<User> findByEmailId(String emailId);

    public Optional<User> findByUserName(String userName);
}
