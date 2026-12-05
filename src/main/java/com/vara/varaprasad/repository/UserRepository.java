
package com.vara.varaprasad.repository;

import com.vara.varaprasad.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Check whether a username already exists (Sign Up)
    boolean existsByUsername(String username);

    // Find a user using their username (Sign In)
    Optional<User> findByUsername(String username);
}
