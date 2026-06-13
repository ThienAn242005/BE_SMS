package com.example.sms.controller;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.sms.model.Payment;
import com.example.sms.services.InvoiceService;
import com.example.sms.services.PaymentService;
import com.example.sms.services.VNPayService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;
    
    @Autowired
    private VNPayService vnPayService;
    
    @Autowired
    private InvoiceService invoiceService;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @GetMapping
    public List<Payment> getAll() {
        return service.getAll();
    }

    // --- 🟢 SỬA THEO STUDENT CODE ---
    @GetMapping("/student/code/{studentCode}")
    public ResponseEntity<List<Payment>> getPaymentsByStudentCode(@PathVariable String studentCode) {
        // Bạn cần đảm bảo service.getByStudentCode đã được định nghĩa trong PaymentService
        List<Payment> payments = service.getByStudentCode(studentCode);
        return ResponseEntity.ok(payments);
    }

    // Giữ lại hàm ID cũ cho Admin/Kế toán
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Payment>> getPaymentsByStudent(@PathVariable Long studentId) {
        List<Payment> payments = service.getByStudentId(studentId);
        return ResponseEntity.ok(payments);
    }

    @PostMapping
    public Payment create(@RequestBody Payment p) {
        return service.save(p);
    }

    @PatchMapping("/{id}/pay")
    public ResponseEntity<Payment> processPayment(@PathVariable Long id, @RequestParam Double amount) {
        return service.getById(id).map(existing -> {
            Double currentPaid = existing.getAmountPaid() != null ? existing.getAmountPaid() : 0.0;
            existing.setAmountPaid(currentPaid + amount);
            existing.setLastPaymentDate(java.time.LocalDateTime.now());

            if (existing.getAmountPaid() >= existing.getTotalAmount()) {
                existing.setStatus("PAID");
            } else {
                existing.setStatus("PARTIAL");
            }

            return ResponseEntity.ok(service.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    // --- 🟢 SỬA: NHẬN SỐ TIỀN THANH TOÁN TỪ BODY (DÙNG CHO VNPAY) ---
    @PostMapping("/{id}/create-vnpay")
    public ResponseEntity<?> createVNPayPayment(
            @PathVariable Long id, 
            @RequestBody Map<String, Long> payload, // Nhận số tiền từ Frontend
            HttpServletRequest request) {
            
        return service.getById(id).map(payment -> {
            Long amount = payload.get("amount");
            
            // Nếu không gửi amount, mặc định lấy số tiền còn nợ (balance)
            if (amount == null) {
                Double balance = payment.getBalance();
                amount = (balance != null) ? balance.longValue() : 0L;
            }

            if (amount <= 0) {
                return ResponseEntity.badRequest().body("Số tiền thanh toán không hợp lệ.");
            }

            String paymentUrl = vnPayService.createPaymentUrl(id, amount, request);
            return ResponseEntity.ok(Collections.singletonMap("url", paymentUrl));
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/vnpay-callback")
    public ResponseEntity<?> vnpayCallback(@RequestParam Map<String, String> params) {
        boolean isValid = vnPayService.verifyPayment(new HashMap<>(params));

        if (!isValid) {
            return ResponseEntity.badRequest().body(Map.of("status", "failed", "message", "Chữ ký không hợp lệ!"));
        }

        String responseCode = params.get("vnp_ResponseCode");
        String paymentIdStr = params.get("vnp_TxnRef");

        if ("00".equals(responseCode) && paymentIdStr != null) {
            Long paymentId = Long.parseLong(paymentIdStr);
            service.processPaymentSuccess(paymentId);
            return ResponseEntity.ok(Map.of("status", "success"));
        }

        return ResponseEntity.badRequest().body(Map.of("status", "failed", "message", "Giao dịch thất bại"));
    }

    @GetMapping(value = "/invoice-image/{id}", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] getInvoiceImage(@PathVariable Long id) {
        return invoiceService.generateInvoiceImage(id);
    }

    @GetMapping("/public-verify/{id}")
    public ResponseEntity<?> publicVerify(@PathVariable Long id) {
        return service.getById(id).map(p -> {
            Map<String, Object> response = new HashMap<>();
            response.put("studentName", p.getStudent().getFullName());
            response.put("studentCode", p.getStudent().getStudentCode());
            response.put("amount", p.getAmountPaid());
            response.put("payDate", p.getLastPaymentDate());
            return ResponseEntity.ok(response);
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/confirm-request")
    public ResponseEntity<Payment> confirmRequest(@PathVariable Long id) {
        return service.getById(id).map(existing -> {
            existing.setStatus("PROCESSING");
            return ResponseEntity.ok(service.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getById(@PathVariable Long id) {
        return service.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Payment> update(@PathVariable Long id, @RequestBody Payment details) {
        return service.getById(id).map(existing -> {
            existing.setTotalAmount(details.getTotalAmount());
            existing.setAmountPaid(details.getAmountPaid());
            existing.setStatus(details.getStatus());
            return ResponseEntity.ok(service.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }
}