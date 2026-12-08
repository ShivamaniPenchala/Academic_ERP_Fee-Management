package com.academicerp.dto;

import java.math.BigDecimal;

/**
 * Data for the Student Dashboard cards (GET /api/students/dashboard).
 */
public class DashboardDto {

    private StudentProfileDto profile;
    private BigDecimal totalFees;
    private BigDecimal totalPaid;
    private BigDecimal outstandingAmount;
    private int totalBills;
    private int paidBills;
    private int pendingBills;
    private int overdueBills;

    public StudentProfileDto getProfile() { return profile; }
    public void setProfile(StudentProfileDto profile) { this.profile = profile; }

    public BigDecimal getTotalFees() { return totalFees; }
    public void setTotalFees(BigDecimal totalFees) { this.totalFees = totalFees; }

    public BigDecimal getTotalPaid() { return totalPaid; }
    public void setTotalPaid(BigDecimal totalPaid) { this.totalPaid = totalPaid; }

    public BigDecimal getOutstandingAmount() { return outstandingAmount; }
    public void setOutstandingAmount(BigDecimal outstandingAmount) { this.outstandingAmount = outstandingAmount; }

    public int getTotalBills() { return totalBills; }
    public void setTotalBills(int totalBills) { this.totalBills = totalBills; }

    public int getPaidBills() { return paidBills; }
    public void setPaidBills(int paidBills) { this.paidBills = paidBills; }

    public int getPendingBills() { return pendingBills; }
    public void setPendingBills(int pendingBills) { this.pendingBills = pendingBills; }

    public int getOverdueBills() { return overdueBills; }
    public void setOverdueBills(int overdueBills) { this.overdueBills = overdueBills; }
}
