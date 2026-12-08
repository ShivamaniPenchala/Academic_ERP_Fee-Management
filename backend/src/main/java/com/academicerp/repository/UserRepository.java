package com.academicerp.repository;

import com.academicerp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Database access for the users table. Spring Data JPA writes the SQL from the method names. */
public interface UserRepository extends JpaRepository<User, Long> {

    // SELECT * FROM users WHERE LOWER(email) = LOWER(?)
    Optional<User> findByEmailIgnoreCase(String email);
}
