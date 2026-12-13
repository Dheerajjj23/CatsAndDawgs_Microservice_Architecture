package com.ecom.User.repository;

import com.ecom.User.modal.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Long> {

    boolean existsByAuthUserId(Long authUserId);

    Optional<User> findByAuthUserId(Long authUserId);
}