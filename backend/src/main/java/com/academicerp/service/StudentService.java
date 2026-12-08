package com.academicerp.service;

import com.academicerp.dto.AdminStudentDto;
import com.academicerp.dto.BillSummaryDto;
import com.academicerp.dto.DashboardDto;
import com.academicerp.dto.StudentProfileDto;
import com.academicerp.entity.BillStatus;
import com.academicerp.entity.Student;
import com.academicerp.exception.ResourceNotFoundException;
import com.academicerp.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Student profile, student dashboard and the Admin's student list. */
@Service
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;
    private final BillService billService;

    public StudentService(StudentRepository studentRepository, BillService billService) {
        this.studentRepository = studentRepository;
        this.billService = billService;
    }

    /**
     * Finds the student linked to the logged-in user.
     * Student endpoints ALWAYS use this (never a student id from the URL),
     * so a student can only ever see their own data.
     */
    public Long getStudentIdForUser(Long userId) {
        Student student = studentRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No student profile is linked to this account."));
        return student.getStudentId();
    }

    public StudentProfileDto getProfileForUser(Long userId) {
        Student student = studentRepository.findByUser_UserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No student profile is linked to this account."));
        return toProfileDto(student);
    }

    public StudentProfileDto getProfileByStudentId(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student " + studentId + " was not found."));
        return toProfileDto(student);
    }

    public DashboardDto getDashboardForUser(Long userId) {
        StudentProfileDto profile = getProfileForUser(userId);
        List<BillSummaryDto> bills = billService.getAllBillSummaries(profile.getStudentId());

        BigDecimal totalFees = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;
        int paidBills = 0;
        int pendingBills = 0;
        int overdueBills = 0;

        for (BillSummaryDto bill : bills) {
            totalFees = totalFees.add(bill.getAmount());
            totalPaid = totalPaid.add(bill.getTotalPaid());
            if (bill.getStatus() == BillStatus.PAID) {
                paidBills++;
            } else {
                pendingBills++;   // anything not fully paid counts as pending
            }
            if (bill.getStatus() == BillStatus.OVERDUE) {
                overdueBills++;
            }
        }

        DashboardDto dashboard = new DashboardDto();
        dashboard.setProfile(profile);
        dashboard.setTotalFees(totalFees);
        dashboard.setTotalPaid(totalPaid);
        dashboard.setOutstandingAmount(totalFees.subtract(totalPaid));
        dashboard.setTotalBills(bills.size());
        dashboard.setPaidBills(paidBills);
        dashboard.setPendingBills(pendingBills);
        dashboard.setOverdueBills(overdueBills);
        return dashboard;
    }

    /** Admin: list all students, or only those whose roll number / name contains the search text. */
    public List<AdminStudentDto> searchStudents(String search) {
        List<Student> students;
        if (search == null || search.trim().isEmpty()) {
            students = studentRepository.findAllByOrderByRollNumberAsc();
        } else {
            String text = search.trim();
            students = studentRepository
                    .findByRollNumberContainingIgnoreCaseOrUser_FullNameContainingIgnoreCaseOrderByRollNumberAsc(text, text);
        }

        List<AdminStudentDto> result = new ArrayList<>();
        for (Student student : students) {
            result.add(toAdminStudentDto(student));
        }
        return result;
    }

    private AdminStudentDto toAdminStudentDto(Student student) {
        List<BillSummaryDto> bills = billService.getAllBillSummaries(student.getStudentId());
        BigDecimal totalFees = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;
        for (BillSummaryDto bill : bills) {
            totalFees = totalFees.add(bill.getAmount());
            totalPaid = totalPaid.add(bill.getTotalPaid());
        }

        AdminStudentDto dto = new AdminStudentDto();
        dto.setStudentId(student.getStudentId());
        dto.setFullName(student.getUser().getFullName());
        dto.setEmail(student.getUser().getEmail());
        dto.setRollNumber(student.getRollNumber());
        dto.setDomainName(student.getDomain().getName());
        dto.setAdmissionYear(student.getAdmissionYear());
        dto.setBillCount(bills.size());
        dto.setTotalFees(totalFees);
        dto.setTotalPaid(totalPaid);
        dto.setOutstandingAmount(totalFees.subtract(totalPaid));
        return dto;
    }

    public StudentProfileDto toProfileDto(Student student) {
        StudentProfileDto dto = new StudentProfileDto();
        dto.setStudentId(student.getStudentId());
        dto.setFullName(student.getUser().getFullName());
        dto.setEmail(student.getUser().getEmail());
        dto.setRollNumber(student.getRollNumber());
        dto.setDomainCode(student.getDomain().getCode());
        dto.setDomainName(student.getDomain().getName());
        dto.setAdmissionYear(student.getAdmissionYear());
        return dto;
    }
}
