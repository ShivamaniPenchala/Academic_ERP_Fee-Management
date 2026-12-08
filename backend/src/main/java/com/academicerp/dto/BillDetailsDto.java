package com.academicerp.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * A bill together with its student and the full list of instalments.
 * Used by the Bill Details page (student) and the Student Bills page (admin).
 */
public class BillDetailsDto extends BillSummaryDto {

    private Long studentId;
    private String studentName;
    private String rollNumber;
    private List<PaymentDto> payments = new ArrayList<>();

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    public List<PaymentDto> getPayments() { return payments; }
    public void setPayments(List<PaymentDto> payments) { this.payments = payments; }
}
