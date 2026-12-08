package com.academicerp.dto;

import java.math.BigDecimal;

/**
 * Data for the Admin Dashboard cards (GET /api/admin/dashboard).
 */
public class AdminDashboardDto {

    private int totalStudents;
    private int totalBills;
    private BigDecimal totalBilled;
    private BigDecimal totalCollected;
    private BigDecimal totalOutstanding;
    private int paidBills;
    private int partiallyPaidBills;
    private int pendingBills;
    private int overdueBills;

    public int getTotalStudents() { return totalStudents; }
    public void setTotalStudents(int totalStudents) { this.totalStudents = totalStudents; }

    public int getTotalBills() { return totalBills; }
    public void setTotalBills(int totalBills) { this.totalBills = totalBills; }

    public BigDecimal getTotalBilled() { return totalBilled; }
    public void setTotalBilled(BigDecimal totalBilled) { this.totalBilled = totalBilled; }

    public BigDecimal getTotalCollected() { return totalCollected; }
    public void setTotalCollected(BigDecimal totalCollected) { this.totalCollected = totalCollected; }

    public BigDecimal getTotalOutstanding() { return totalOutstanding; }
    public void setTotalOutstanding(BigDecimal totalOutstanding) { this.totalOutstanding = totalOutstanding; }

    public int getPaidBills() { return paidBills; }
    public void setPaidBills(int paidBills) { this.paidBills = paidBills; }

    public int getPartiallyPaidBills() { return partiallyPaidBills; }
    public void setPartiallyPaidBills(int partiallyPaidBills) { this.partiallyPaidBills = partiallyPaidBills; }

    public int getPendingBills() { return pendingBills; }
    public void setPendingBills(int pendingBills) { this.pendingBills = pendingBills; }

    public int getOverdueBills() { return overdueBills; }
    public void setOverdueBills(int overdueBills) { this.overdueBills = overdueBills; }
}
