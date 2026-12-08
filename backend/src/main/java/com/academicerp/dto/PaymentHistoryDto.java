package com.academicerp.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One row of the Admin's complete payment history.
 */
public class PaymentHistoryDto {

    private Long paymentId;
    private Long billId;
    private String billDescription;
    private Long studentId;
    private String studentName;
    private String rollNumber;
    private Integer instalmentNo;
    private LocalDate paymentDate;
    private BigDecimal amount;
    private String paymentMode;
    private String transactionReference;

    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }

    public Long getBillId() { return billId; }
    public void setBillId(Long billId) { this.billId = billId; }

    public String getBillDescription() { return billDescription; }
    public void setBillDescription(String billDescription) { this.billDescription = billDescription; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getRollNumber() { return rollNumber; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }

    public Integer getInstalmentNo() { return instalmentNo; }
    public void setInstalmentNo(Integer instalmentNo) { this.instalmentNo = instalmentNo; }

    public LocalDate getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDate paymentDate) { this.paymentDate = paymentDate; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }
}
