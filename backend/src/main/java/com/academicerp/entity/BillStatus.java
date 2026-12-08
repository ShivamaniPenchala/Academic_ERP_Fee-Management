package com.academicerp.entity;

/**
 * Status of a bill. It is NOT stored in the database;
 * BillService calculates it from the bill's payments and due date.
 */
public enum BillStatus {
    PENDING,
    PARTIALLY_PAID,
    PAID,
    OVERDUE
}
