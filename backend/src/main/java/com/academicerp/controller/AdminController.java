package com.academicerp.controller;

import com.academicerp.dto.AdminDashboardDto;
import com.academicerp.dto.AdminStudentDto;
import com.academicerp.dto.BillDetailsDto;
import com.academicerp.dto.CreateBillRequest;
import com.academicerp.dto.PaymentHistoryDto;
import com.academicerp.dto.StudentProfileDto;
import com.academicerp.service.BillService;
import com.academicerp.service.PaymentService;
import com.academicerp.service.ReceiptService;
import com.academicerp.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * ADMIN role only (every URL under /api/admin is protected in SecurityConfig).
 * The Admin creates bills and VIEWS payments/receipts, but cannot make or record payments:
 * only the student pays (see BillController.payBill).
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final StudentService studentService;
    private final BillService billService;
    private final PaymentService paymentService;
    private final ReceiptService receiptService;

    public AdminController(StudentService studentService, BillService billService,
                           PaymentService paymentService, ReceiptService receiptService) {
        this.studentService = studentService;
        this.billService = billService;
        this.paymentService = paymentService;
        this.receiptService = receiptService;
    }

    // GET /api/admin/dashboard
    @GetMapping("/dashboard")
    public AdminDashboardDto getDashboard() {
        return billService.getAdminDashboard();
    }

    // GET /api/admin/students?search=IMT2023
    @GetMapping("/students")
    public List<AdminStudentDto> getStudents(@RequestParam(required = false) String search) {
        return studentService.searchStudents(search);
    }

    // GET /api/admin/students/{studentId}
    @GetMapping("/students/{studentId}")
    public StudentProfileDto getStudent(@PathVariable Long studentId) {
        return studentService.getProfileByStudentId(studentId);
    }

    // GET /api/admin/students/{studentId}/bills
    @GetMapping("/students/{studentId}/bills")
    public List<BillDetailsDto> getStudentBills(@PathVariable Long studentId) {
        return billService.getBillDetailsForStudent(studentId);
    }

    // POST /api/admin/bills  -> 201 Created
    @PostMapping("/bills")
    public ResponseEntity<BillDetailsDto> createBill(@Valid @RequestBody CreateBillRequest request) {
        BillDetailsDto created = billService.createBill(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // GET /api/admin/payments  -> complete payment history
    @GetMapping("/payments")
    public List<PaymentHistoryDto> getAllPayments() {
        return paymentService.getAllPayments();
    }

    // GET /api/admin/payments/{paymentId}/receipt -> PDF of any payment
    @GetMapping("/payments/{paymentId}/receipt")
    public ResponseEntity<byte[]> downloadReceipt(@PathVariable Long paymentId) {
        byte[] pdf = receiptService.generateReceiptForAdmin(paymentId);
        return ReceiptController.pdfResponse(pdf, paymentId);
    }
}
