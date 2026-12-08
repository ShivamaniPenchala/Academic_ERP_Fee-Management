package com.academicerp.repository;

import com.academicerp.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Database access for the bills table. */
public interface BillRepository extends JpaRepository<Bill, Long> {

    List<Bill> findByStudent_StudentIdOrderByDueDateAsc(Long studentId);

    // Used for students: the bill is returned ONLY if it belongs to this student.
    // This is what stops a student from opening another student's bill by changing the URL.
    Optional<Bill> findByBillIdAndStudent_StudentId(Long billId, Long studentId);
}
