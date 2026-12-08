package com.academicerp.repository;

import com.academicerp.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Database access for the students table. */
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Find the student profile that belongs to a logged-in user
    Optional<Student> findByUser_UserId(Long userId);

    List<Student> findAllByOrderByRollNumberAsc();

    // Admin search: roll number OR name contains the search text
    List<Student> findByRollNumberContainingIgnoreCaseOrUser_FullNameContainingIgnoreCaseOrderByRollNumberAsc(
            String rollNumberText, String nameText);
}
