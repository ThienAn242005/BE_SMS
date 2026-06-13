package com.example.sms.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "payments", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "student_id", "semester" })
})
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Double totalAmount; // Tổng số tiền phải đóng (tính từ tín chỉ)
    private Double amountPaid; // Số tiền thực tế sinh viên đã đóng
    private LocalDateTime lastPaymentDate;
    private LocalDateTime createdAt;
    private Double balance;
    private String status; // PENDING (Chờ), PARTIAL (Một phần), PAID (Đã xong)
    private String semester; // Học kỳ (ví dụ: HK1-2025)
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id")
    @JsonIgnoreProperties({"payments", "program", "enrollments"})
    private Student student;
    @OneToOne
    @JoinColumn(name = "enrollment_id") // Tên cột khóa ngoại trong bảng payments
    private Enrollment enrollment;

    
}