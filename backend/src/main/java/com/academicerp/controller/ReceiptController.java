package com.academicerp.controller;

import com.academicerp.config.AppUserPrincipal;
import com.academicerp.service.ReceiptService;
import com.academicerp.service.StudentService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** STUDENT role only: download the PDF receipt of one of your own payments. */
@RestController
@RequestMapping("/api/receipts")
public class ReceiptController {

    private final ReceiptService receiptService;
    private final StudentService studentService;

    public ReceiptController(ReceiptService receiptService, StudentService studentService) {
        this.receiptService = receiptService;
        this.studentService = studentService;
    }

    // GET /api/receipts/{paymentId}/download -> PDF file
    @GetMapping("/{paymentId}/download")
    public ResponseEntity<byte[]> downloadReceipt(@PathVariable Long paymentId,
                                                  @AuthenticationPrincipal AppUserPrincipal principal) {
        Long studentId = studentService.getStudentIdForUser(principal.getUserId());
        byte[] pdf = receiptService.generateReceiptForStudent(paymentId, studentId);
        return pdfResponse(pdf, paymentId);
    }

    /** Wraps PDF bytes in a response that the browser saves as a file. Also used by AdminController. */
    public static ResponseEntity<byte[]> pdfResponse(byte[] pdf, Long paymentId) {
        String fileName = "Fee_Receipt_" + paymentId + ".pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(pdf);
    }
}
