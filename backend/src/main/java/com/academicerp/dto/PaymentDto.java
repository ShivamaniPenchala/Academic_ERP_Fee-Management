package com.academicerp.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One instalment of a bill.
 * totalPaidAfter / balanceAfter = running totals right after this instalment was paid.
 */
public class PaymentDto {

    private Long paymentId;
    private Integer instalmentNo;
    private LocalDate paymentDate;
    private BigDecimal amount;
    private String paymentMode;
    private String transactionReference;
    private BigDecimal totalPaidAfter;
    private BigDecimal balanceAfter;

    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }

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

    public BigDecimal getTotalPaidAfter() { return totalPaidAfter; }
    public void setTotalPaidAfter(BigDecimal totalPaidAfter) { this.totalPaidAfter = totalPaidAfter; }

    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public void setBalanceAfter(BigDecimal balanceAfter) { this.balanceAfter = balanceAfter; }
}
