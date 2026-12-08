package com.academicerp.dto;

import com.academicerp.entity.BillStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One row of the Due Bills / Paid Bills tables.
 * totalPaid, balance and status are calculated by BillService.
 */
public class BillSummaryDto {

    private Long billId;
    private String description;
    private LocalDate billDate;
    private LocalDate dueDate;
    private BigDecimal amount;
    private BigDecimal totalPaid;
    private BigDecimal balance;
    private BillStatus status;
    private int instalmentCount;
    private LocalDate lastPaymentDate;

    public Long getBillId() { return billId; }
    public void setBillId(Long billId) { this.billId = billId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getBillDate() { return billDate; }
    public void setBillDate(LocalDate billDate) { this.billDate = billDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getTotalPaid() { return totalPaid; }
    public void setTotalPaid(BigDecimal totalPaid) { this.totalPaid = totalPaid; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public BillStatus getStatus() { return status; }
    public void setStatus(BillStatus status) { this.status = status; }

    public int getInstalmentCount() { return instalmentCount; }
    public void setInstalmentCount(int instalmentCount) { this.instalmentCount = instalmentCount; }

    public LocalDate getLastPaymentDate() { return lastPaymentDate; }
    public void setLastPaymentDate(LocalDate lastPaymentDate) { this.lastPaymentDate = lastPaymentDate; }
}
