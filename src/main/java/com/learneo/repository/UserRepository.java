
package com.learneo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.learneo.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    // Find user by email
    Optional<User> findByEmail(String email);

    // Check whether email already exists
    boolean existsByEmail(String email);
}
