package com.example.sms.services;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.sms.model.Payment;
import com.example.sms.model.Student;
import com.example.sms.enums.NotificationType;
import com.example.sms.model.Notification;
import com.example.sms.repository.EnrollmentRepository;
import com.example.sms.repository.PaymentRepository;
import com.example.sms.repository.StudentRepository;
import com.example.sms.repository.NotificationRepository;

@Service
public class PaymentService {
    private final PaymentRepository repo;
    private final StudentRepository studentRepo;
    
    @Autowired 
    private EnrollmentRepository enrollmentRepo;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private NotificationRepository notificationRepo;

    public PaymentService(PaymentRepository repo, StudentRepository studentRepo) { 
        this.repo = repo; 
        this.studentRepo = studentRepo;
    }

    public static class PaymentNotification {
        private String type;
        private String message;
        private Double amount;
        private String semester;
        private LocalDateTime timestamp;

        public PaymentNotification(String type, String message, Double amount, String semester) {
            this.type = type;
            this.message = message;
            this.amount = amount;
            this.semester = semester;
            this.timestamp = LocalDateTime.now();
        }

        public String getType() { return type; }
        public String getMessage() { return message; }
        public Double getAmount() { return amount; }
        public String getSemester() { return semester; }
        public LocalDateTime getTimestamp() { return timestamp; }
    }

    public List<Payment> getByStudentCode(String studentCode) {
        return repo.findByStudentStudentCode(studentCode);
    }

    public List<Payment> getPaidHistory(Long studentId) {
        return repo.findByStudentIdAndStatus(studentId, "PAID");
    }

    public List<Payment> getByStudentId(Long studentId) { 
        return repo.findByStudentId(studentId); 
    }

    public List<Payment> getAll() { 
        return repo.findAll(); 
    }

    public Optional<Payment> getById(Long id) { 
        return repo.findById(id); 
    }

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

    @Transactional
    public void processPaymentSuccess(Long paymentId) {
        Payment p = repo.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hóa đơn ID: " + paymentId));

        p.setAmountPaid(p.getTotalAmount());
        p.setBalance(0.0); 
        p.setStatus("PAID");
        p.setLastPaymentDate(LocalDateTime.now());
        repo.save(p);

        Student student = p.getStudent();
        if (student != null) {
            List<Payment> allPayments = repo.findByStudentId(student.getId());
            boolean stillHasDebt = allPayments.stream()
                    .anyMatch(pay -> pay.getBalance() != null && pay.getBalance() > 0);

            String title = "THÔNG BÁO THANH TOÁN HỌC PHÍ THÀNH CÔNG";
            String description = String.format(
                    "Giao dịch thành công: Số tiền %,.0f VNĐ cho %s đã được ghi nhận vào lúc %s.",
                    p.getTotalAmount(),
                    p.getSemester(),
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy"))
            );

            Notification note = new Notification();
            note.setTitle(title);
            note.setDescription(description);
            note.setIsRead(false);
            note.setIsGlobal(false);
            note.setType(NotificationType.FINANCE);
            note.setStudent(student);
            note.setCreatedAt(LocalDateTime.now());
            notificationRepo.save(note);

            if (!stillHasDebt && student.getAcademic() != null) {
                student.getAcademic().setDebt(false);
                student.getAcademic().setLocked(false);
                student.getAcademic().setLockReason(null);
                studentRepo.save(student);

                messagingTemplate.convertAndSendToUser(
                    student.getStudentCode(), 
                    "/queue/status", 
                    new PaymentNotification("UNLOCKED", description, p.getTotalAmount(), p.getSemester())
                );
            } else {
                messagingTemplate.convertAndSendToUser(
                    student.getStudentCode(), 
                    "/queue/status", 
                    new PaymentNotification("PAID_SUCCESS", description, p.getTotalAmount(), p.getSemester())
                );
            }
        }
    }

    public void delete(Long id) { 
        repo.deleteById(id); 
    }

    public boolean isSemesterPaid(Long studentId, String semesterName) {
        Optional<Payment> payment = repo.findByStudentIdAndSemester(studentId, semesterName)
                                         .stream().findFirst();
        return payment.isPresent() && "PAID".equals(payment.get().getStatus());
    }

    public boolean isSemesterPaid(String studentCode, String semesterName) {
        Optional<Payment> payment = repo.findByStudentStudentCodeAndSemester(studentCode, semesterName)
                                         .stream().findFirst();
        return payment.isPresent() && "PAID".equals(payment.get().getStatus());
    }

    public boolean hasTuitionDebt(Long studentId) {
        List<Payment> payments = repo.findByStudentId(studentId);
        return payments.stream().anyMatch(p -> p.getBalance() > 0);
    }

    public List<String> getDebtSubjectNames(Long studentId) {
        return enrollmentRepo.findByStudentId(studentId).stream()
                .filter(e -> !e.getCourse().getSemester().getStatus().equals("PAID"))
                .map(e -> e.getCourse().getSubject().getSubjectName())
                .collect(Collectors.toList());
    }
}