package com.academicerp.service;

import com.academicerp.dto.AdminDashboardDto;
import com.academicerp.dto.BillDetailsDto;
import com.academicerp.dto.BillSummaryDto;
import com.academicerp.dto.CreateBillRequest;
import com.academicerp.dto.PaymentDto;
import com.academicerp.entity.Bill;
import com.academicerp.entity.BillStatus;
import com.academicerp.entity.Payment;
import com.academicerp.entity.Student;
import com.academicerp.exception.BadRequestException;
import com.academicerp.exception.ResourceNotFoundException;
import com.academicerp.repository.BillRepository;
import com.academicerp.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * All bill-related business logic:
 *  - total paid    = sum of the bill's payments
 *  - balance       = bill amount - total paid
 *  - status        = PAID / OVERDUE / PARTIALLY_PAID / PENDING
 *  - due bills, paid bills, bill details with instalments, creating bills.
 *
 * readOnly = true: methods only read data unless they say @Transactional themselves.
 */
@Service
@Transactional(readOnly = true)
public class BillService {

    private final BillRepository billRepository;
    private final StudentRepository studentRepository;

    public BillService(BillRepository billRepository, StudentRepository studentRepository) {
        this.billRepository = billRepository;
        this.studentRepository = studentRepository;
    }

    // ===================== Calculations =====================

    /** Adds up every instalment of the bill. */
    public BigDecimal calculateTotalPaid(Bill bill) {
        BigDecimal total = BigDecimal.ZERO;
        for (Payment payment : bill.getPayments()) {
            total = total.add(payment.getAmount());
        }
        return total;
    }

    /**
     * Status rules (checked in this order):
     *  1. nothing left to pay            -> PAID
     *  2. due date passed, money left    -> OVERDUE
     *  3. something paid, money left     -> PARTIALLY_PAID
     *  4. nothing paid yet               -> PENDING
     */
    public BillStatus calculateStatus(Bill bill, BigDecimal totalPaid) {
        BigDecimal balance = bill.getAmount().subtract(totalPaid);
        LocalDate today = LocalDate.now();

        if (balance.compareTo(BigDecimal.ZERO) <= 0) {
            return BillStatus.PAID;
        }
        if (bill.getDueDate().isBefore(today)) {
            return BillStatus.OVERDUE;
        }
        if (totalPaid.compareTo(BigDecimal.ZERO) > 0) {
            return BillStatus.PARTIALLY_PAID;
        }
        return BillStatus.PENDING;
    }

    // ===================== Entity -> DTO =====================

    public BillSummaryDto toSummaryDto(Bill bill) {
        BillSummaryDto dto = new BillSummaryDto();
        fillSummary(dto, bill);
        return dto;
    }

    /** Copies the common bill fields and the calculated totals into a DTO. */
    private void fillSummary(BillSummaryDto dto, Bill bill) {
        BigDecimal totalPaid = calculateTotalPaid(bill);

        dto.setBillId(bill.getBillId());
        dto.setDescription(bill.getDescription());
        dto.setBillDate(bill.getBillDate());
        dto.setDueDate(bill.getDueDate());
        dto.setAmount(bill.getAmount());
        dto.setTotalPaid(totalPaid);
        dto.setBalance(bill.getAmount().subtract(totalPaid));
        dto.setStatus(calculateStatus(bill, totalPaid));
        dto.setInstalmentCount(bill.getPayments().size());

        // The last instalment's date is the "payment date" shown for paid bills
        LocalDate lastPaymentDate = null;
        for (Payment payment : bill.getPayments()) {
            if (lastPaymentDate == null || payment.getPaymentDate().isAfter(lastPaymentDate)) {
                lastPaymentDate = payment.getPaymentDate();
            }
        }
        dto.setLastPaymentDate(lastPaymentDate);
    }

    /** Bill + student + every instalment with running totals. */
    public BillDetailsDto toDetailsDto(Bill bill) {
        BillDetailsDto dto = new BillDetailsDto();
        fillSummary(dto, bill);

        Student student = bill.getStudent();
        dto.setStudentId(student.getStudentId());
        dto.setStudentName(student.getUser().getFullName());
        dto.setRollNumber(student.getRollNumber());

        // Running total: after instalment 1, after instalment 2, ...
        BigDecimal runningTotal = BigDecimal.ZERO;
        List<PaymentDto> paymentDtos = new ArrayList<>();
        for (Payment payment : bill.getPayments()) {
            runningTotal = runningTotal.add(payment.getAmount());
            paymentDtos.add(toPaymentDto(payment, runningTotal, bill.getAmount().subtract(runningTotal)));
        }
        dto.setPayments(paymentDtos);
        return dto;
    }

    private PaymentDto toPaymentDto(Payment payment, BigDecimal totalPaidAfter, BigDecimal balanceAfter) {
        PaymentDto dto = new PaymentDto();
        dto.setPaymentId(payment.getPaymentId());
        dto.setInstalmentNo(payment.getInstalmentNo());
        dto.setPaymentDate(payment.getPaymentDate());
        dto.setAmount(payment.getAmount());
        dto.setPaymentMode(payment.getPaymentMode().name());
        dto.setTransactionReference(payment.getTransactionReference());
        dto.setTotalPaidAfter(totalPaidAfter);
        dto.setBalanceAfter(balanceAfter);
        return dto;
    }

    // ===================== Student operations =====================

    /** Every bill of one student (used for dashboard totals). */
    public List<BillSummaryDto> getAllBillSummaries(Long studentId) {
        List<BillSummaryDto> result = new ArrayList<>();
        for (Bill bill : billRepository.findByStudent_StudentIdOrderByDueDateAsc(studentId)) {
            result.add(toSummaryDto(bill));
        }
        return result;
    }

    /** Bills that still have money to pay (PENDING, PARTIALLY_PAID, OVERDUE). */
    public List<BillSummaryDto> getDueBills(Long studentId) {
        List<BillSummaryDto> dueBills = new ArrayList<>();
        for (BillSummaryDto bill : getAllBillSummaries(studentId)) {
            if (bill.getStatus() != BillStatus.PAID) {
                dueBills.add(bill);
            }
        }
        return dueBills;
    }

    /** Bills that are fully paid. */
    public List<BillSummaryDto> getPaidBills(Long studentId) {
        List<BillSummaryDto> paidBills = new ArrayList<>();
        for (BillSummaryDto bill : getAllBillSummaries(studentId)) {
            if (bill.getStatus() == BillStatus.PAID) {
                paidBills.add(bill);
            }
        }
        return paidBills;
    }

    /**
     * One bill for a student. The query includes the student id, so a bill of another
     * student is "not found" -> 404. The student cannot even learn that it exists.
     */
    public BillDetailsDto getBillForStudent(Long billId, Long studentId) {
        return toDetailsDto(findBillForStudent(billId, studentId));
    }

    /** The bill entity, only if it belongs to this student (used for viewing and paying). */
    public Bill findBillForStudent(Long billId, Long studentId) {
        return billRepository.findByBillIdAndStudent_StudentId(billId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Bill " + billId + " was not found."));
    }

    // ===================== Admin operations =====================

    /** All bills of one student with their instalments (Admin -> Student Bills page). */
    public List<BillDetailsDto> getBillDetailsForStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student " + studentId + " was not found.");
        }
        List<BillDetailsDto> result = new ArrayList<>();
        for (Bill bill : billRepository.findByStudent_StudentIdOrderByDueDateAsc(studentId)) {
            result.add(toDetailsDto(bill));
        }
        return result;
    }

    @Transactional
    public BillDetailsDto createBill(CreateBillRequest request) {
        Student student = studentRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student " + request.getStudentId() + " was not found."));

        // @Positive on the DTO already checks this; repeated here so the rule is visible in the service.
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Bill amount must be greater than 0.");
        }
        if (request.getDueDate().isBefore(request.getBillDate())) {
            throw new BadRequestException("Due date cannot be earlier than the bill date.");
        }

        Bill bill = new Bill();
        bill.setStudent(student);
        bill.setDescription(request.getDescription().trim());
        bill.setAmount(request.getAmount());
        bill.setBillDate(request.getBillDate());
        bill.setDueDate(request.getDueDate());

        Bill saved = billRepository.save(bill);
        return toDetailsDto(saved);
    }

    /** Totals for the Admin dashboard cards. */
    public AdminDashboardDto getAdminDashboard() {
        AdminDashboardDto dto = new AdminDashboardDto();
        BigDecimal totalBilled = BigDecimal.ZERO;
        BigDecimal totalCollected = BigDecimal.ZERO;
        int paid = 0;
        int partiallyPaid = 0;
        int pending = 0;
        int overdue = 0;

        List<Bill> allBills = billRepository.findAll();
        for (Bill bill : allBills) {
            BigDecimal billPaid = calculateTotalPaid(bill);
            totalBilled = totalBilled.add(bill.getAmount());
            totalCollected = totalCollected.add(billPaid);

            BillStatus status = calculateStatus(bill, billPaid);
            if (status == BillStatus.PAID) {
                paid++;
            } else if (status == BillStatus.PARTIALLY_PAID) {
                partiallyPaid++;
            } else if (status == BillStatus.PENDING) {
                pending++;
            } else {
                overdue++;
            }
        }

        dto.setTotalStudents((int) studentRepository.count());
        dto.setTotalBills(allBills.size());
        dto.setTotalBilled(totalBilled);
        dto.setTotalCollected(totalCollected);
        dto.setTotalOutstanding(totalBilled.subtract(totalCollected));
        dto.setPaidBills(paid);
        dto.setPartiallyPaidBills(partiallyPaid);
        dto.setPendingBills(pending);
        dto.setOverdueBills(overdue);
        return dto;
    }
}
