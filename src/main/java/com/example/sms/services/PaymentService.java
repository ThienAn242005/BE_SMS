package com.example.sms.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // Thêm cái này
import com.example.sms.model.Payment;
import com.example.sms.model.Student;
import com.example.sms.repository.PaymentRepository;
import com.example.sms.repository.StudentRepository;

@Service
public class PaymentService {
    private final PaymentRepository repo;
    private final StudentRepository studentRepo;

    public PaymentService(PaymentRepository repo, StudentRepository studentRepo) { 
        this.repo = repo; 
        this.studentRepo = studentRepo;
    }

    public List<Payment> getPaidHistory(Long studentId) {
    return repo.findByStudentIdAndStatus(studentId, "PAID");
}
    public List<Payment> getByStudentId(Long studentId) { return repo.findByStudentId(studentId); }
    public List<Payment> getAll() { return repo.findAll(); }
    public Optional<Payment> getById(Long id) { return repo.findById(id); }

    // --- HÀM SAVE HIỆN TẠI CỦA ÔNG (VẪN CẦN ĐỂ QUẢN LÝ TẠO MỚI) ---
    public Payment save(Payment p) {
        if (p.getStudent() != null && p.getStudent().getId() != null) {
            Student student = studentRepo.findById(p.getStudent().getId())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sinh viên ID: " + p.getStudent().getId()));
            p.setStudent(student);
        }
        
        if (p.getTotalAmount() != null && p.getAmountPaid() != null) {
            p.setBalance(p.getTotalAmount() - p.getAmountPaid());
        }

        return repo.save(p);
    }

    // --- 🟢 HÀM CẦN THÊM: XỬ LÝ KHI VNPAY THÀNH CÔNG ---
    @Transactional
    public void processPaymentSuccess(Long paymentId) {
        Payment p = repo.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn ID: " + paymentId));

        // 1. Cập nhật số tiền đã nộp (Nộp đủ 100% qua VNPay)
        p.setAmountPaid(p.getTotalAmount());
        
        // 2. Chỉnh số dư nợ về 0
        p.setBalance(0.0); 

        // 3. Đổi trạng thái sang PAID
        p.setStatus("PAID");
        p.setLastPaymentDate(LocalDateTime.now());
        // 4. Lưu lại thông tin thanh toán để sau này đối soát
        //p.setUpdatedAt(LocalDateTime.now()); // Nếu ông có trường này
        // p.setPaymentMethod("VNPAY"); // Nếu ông có trường phương thức thanh toán

        repo.save(p);
        
        // 5. Nếu ông muốn dùng cái WebSocket nãy mình làm:
        // notificationService.sendNotification(...); 
    }

    public void delete(Long id) { repo.deleteById(id); }

    public boolean isSemesterPaid(Long studentId, String semesterName) {
        Optional<Payment> payment = repo.findByStudentIdAndSemester(studentId, semesterName)
                                         .stream().findFirst();
        return payment.isPresent() && "PAID".equals(payment.get().getStatus());
    }
}