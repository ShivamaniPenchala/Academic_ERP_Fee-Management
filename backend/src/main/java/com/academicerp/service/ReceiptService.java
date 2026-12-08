package com.academicerp.service;

import com.academicerp.entity.Bill;
import com.academicerp.entity.Payment;
import com.academicerp.entity.Student;
import com.academicerp.exception.ResourceNotFoundException;
import com.academicerp.repository.PaymentRepository;
import com.academicerp.util.DisplayDate;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Builds the PDF fee receipt for ONE payment (instalment) using the OpenPDF library.
 * The PDF is created in memory (byte[]) and sent to the browser as a download.
 */
@Service
@Transactional(readOnly = true)
public class ReceiptService {

    // Colours and fonts used in the receipt
    private static final Color PRIMARY = new Color(30, 58, 138);
    private static final Color LIGHT_BG = new Color(239, 243, 251);
    private static final Color BORDER = new Color(203, 213, 225);
    private static final Font TITLE_FONT = new Font(Font.HELVETICA, 18, Font.BOLD, PRIMARY);
    private static final Font SUBTITLE_FONT = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.DARK_GRAY);
    private static final Font HEADING_FONT = new Font(Font.HELVETICA, 13, Font.BOLD, Color.WHITE);
    private static final Font SECTION_FONT = new Font(Font.HELVETICA, 11, Font.BOLD, PRIMARY);
    private static final Font LABEL_FONT = new Font(Font.HELVETICA, 10, Font.BOLD, Color.DARK_GRAY);
    private static final Font VALUE_FONT = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.BLACK);
    private static final Font SMALL_FONT = new Font(Font.HELVETICA, 8, Font.ITALIC, Color.GRAY);

    private final PaymentRepository paymentRepository;
    private final String institutionName;
    private final String institutionAddress;

    public ReceiptService(PaymentRepository paymentRepository,
                          @Value("${app.institution-name}") String institutionName,
                          @Value("${app.institution-address}") String institutionAddress) {
        this.paymentRepository = paymentRepository;
        this.institutionName = institutionName;
        this.institutionAddress = institutionAddress;
    }

    /** Student download: the payment must belong to this student, otherwise 404. */
    public byte[] generateReceiptForStudent(Long paymentId, Long studentId) {
        Payment payment = paymentRepository.findByPaymentIdAndBill_Student_StudentId(paymentId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment " + paymentId + " was not found."));
        return buildReceipt(payment);
    }

    /** Admin download: any payment. */
    public byte[] generateReceiptForAdmin(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment " + paymentId + " was not found."));
        return buildReceipt(payment);
    }

    private byte[] buildReceipt(Payment payment) {
        Bill bill = payment.getBill();
        Student student = bill.getStudent();

        // Totals "as of this payment": add this instalment and all instalments before it.
        BigDecimal totalPaidUpToThis = BigDecimal.ZERO;
        for (Payment p : bill.getPayments()) {
            if (p.getInstalmentNo() <= payment.getInstalmentNo()) {
                totalPaidUpToThis = totalPaidUpToThis.add(p.getAmount());
            }
        }
        BigDecimal remaining = bill.getAmount().subtract(totalPaidUpToThis);
        String status = "PARTIALLY PAID";
        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            status = "PAID";
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // ---------- Header ----------
            Paragraph institution = new Paragraph(institutionName, TITLE_FONT);
            institution.setAlignment(Element.ALIGN_CENTER);
            document.add(institution);

            Paragraph address = new Paragraph(institutionAddress, SUBTITLE_FONT);
            address.setAlignment(Element.ALIGN_CENTER);
            address.setSpacingAfter(12);
            document.add(address);

            PdfPTable banner = new PdfPTable(1);
            banner.setWidthPercentage(100);
            PdfPCell bannerCell = new PdfPCell(new Phrase("FEE PAYMENT RECEIPT", HEADING_FONT));
            bannerCell.setBackgroundColor(PRIMARY);
            bannerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            bannerCell.setPadding(8);
            bannerCell.setBorder(Rectangle.NO_BORDER);
            banner.addCell(bannerCell);
            banner.setSpacingAfter(10);
            document.add(banner);

            PdfPTable meta = createTable();
            addRow(meta, "Receipt Number", "RCPT-" + payment.getPaymentId());
            addRow(meta, "Receipt Generated On", DisplayDate.format(LocalDate.now()));
            document.add(meta);

            // ---------- Student ----------
            document.add(sectionTitle("Student Details"));
            PdfPTable studentTable = createTable();
            addRow(studentTable, "Student Name", student.getUser().getFullName());
            addRow(studentTable, "Roll Number", student.getRollNumber());
            addRow(studentTable, "Course / Domain", student.getDomain().getName());
            addRow(studentTable, "Email", student.getUser().getEmail());
            document.add(studentTable);

            // ---------- Payment ----------
            document.add(sectionTitle("Payment Details"));
            PdfPTable paymentTable = createTable();
            addRow(paymentTable, "Bill ID", String.valueOf(bill.getBillId()));
            addRow(paymentTable, "Bill Description", bill.getDescription());
            addRow(paymentTable, "Payment ID", String.valueOf(payment.getPaymentId()));
            addRow(paymentTable, "Instalment", payment.getInstalmentNo() + " of " + bill.getPayments().size());
            addRow(paymentTable, "Payment Date", DisplayDate.format(payment.getPaymentDate()));
            addRow(paymentTable, "Payment Mode", payment.getPaymentMode().name().replace('_', ' '));
            addRow(paymentTable, "Transaction Reference", payment.getTransactionReference());
            document.add(paymentTable);

            // ---------- Amounts ----------
            document.add(sectionTitle("Amount Summary"));
            PdfPTable amountTable = createTable();
            addRow(amountTable, "Bill Amount", money(bill.getAmount()));
            addRow(amountTable, "Amount Paid (this instalment)", money(payment.getAmount()));
            addRow(amountTable, "Total Amount Paid (up to this instalment)", money(totalPaidUpToThis));
            addRow(amountTable, "Remaining Balance", money(remaining));
            addRow(amountTable, "Payment Status", status);
            document.add(amountTable);

            // ---------- Footer ----------
            Paragraph footer = new Paragraph(
                    "This is a computer-generated receipt and does not require a signature.", SMALL_FONT);
            footer.setAlignment(Element.ALIGN_CENTER);
            footer.setSpacingBefore(30);
            document.add(footer);

        } catch (DocumentException ex) {
            throw new IllegalStateException("Could not create the receipt PDF", ex);
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
        return out.toByteArray();
    }

    // ---------- small helpers ----------

    private Paragraph sectionTitle(String text) {
        Paragraph title = new Paragraph(text, SECTION_FONT);
        title.setSpacingBefore(14);
        title.setSpacingAfter(6);
        return title;
    }

    private PdfPTable createTable() throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[] {2f, 3f});
        return table;
    }

    private void addRow(PdfPTable table, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, LABEL_FONT));
        labelCell.setBackgroundColor(LIGHT_BG);
        labelCell.setBorderColor(BORDER);
        labelCell.setPadding(6);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, VALUE_FONT));
        valueCell.setBorderColor(BORDER);
        valueCell.setPadding(6);
        table.addCell(valueCell);
    }

    /** Standard PDF fonts have no Rupee symbol, so "Rs." is used. Example: Rs. 50,000.00 */
    private String money(BigDecimal amount) {
        return "Rs. " + String.format("%,.2f", amount);
    }
}
