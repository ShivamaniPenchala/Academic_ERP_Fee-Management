package com.academicerp.controller;

import com.academicerp.config.AppUserPrincipal;
import com.academicerp.dto.BillDetailsDto;
import com.academicerp.dto.BillSummaryDto;
import com.academicerp.dto.StudentPaymentRequest;
import com.academicerp.service.BillService;
import com.academicerp.service.PaymentService;
import com.academicerp.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * STUDENT role only. The student id is taken from the logged-in user,
 * NEVER from the URL, so changing the URL cannot show another student's bills.
 */
@RestController
@RequestMapping("/api/bills")
public class BillController {

    private final BillService billService;
    private final StudentService studentService;
    private final PaymentService paymentService;

    public BillController(BillService billService, StudentService studentService, PaymentService paymentService) {
        this.billService = billService;
        this.studentService = studentService;
        this.paymentService = paymentService;
    }

    // GET /api/bills/due
    @GetMapping("/due")
    public List<BillSummaryDto> getDueBills(@AuthenticationPrincipal AppUserPrincipal principal) {
        Long studentId = studentService.getStudentIdForUser(principal.getUserId());
        return billService.getDueBills(studentId);
    }

    // GET /api/bills/paid
    @GetMapping("/paid")
    public List<BillSummaryDto> getPaidBills(@AuthenticationPrincipal AppUserPrincipal principal) {
        Long studentId = studentService.getStudentIdForUser(principal.getUserId());
        return billService.getPaidBills(studentId);
    }

    // GET /api/bills/{billId}  -> bill + all instalments + totals
    @GetMapping("/{billId}")
    public BillDetailsDto getBill(@PathVariable Long billId,
                                  @AuthenticationPrincipal AppUserPrincipal principal) {
        Long studentId = studentService.getStudentIdForUser(principal.getUserId());
        return billService.getBillForStudent(billId, studentId);
    }

    // POST /api/bills/{billId}/payments  -> student pays (part of) their own bill online -> 201
    @PostMapping("/{billId}/payments")
    public ResponseEntity<BillDetailsDto> payBill(@PathVariable Long billId,
                                                  @Valid @RequestBody StudentPaymentRequest request,
                                                  @AuthenticationPrincipal AppUserPrincipal principal) {
        Long studentId = studentService.getStudentIdForUser(principal.getUserId());
        BillDetailsDto updatedBill = paymentService.payAsStudent(billId, studentId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(updatedBill);
    }
}
