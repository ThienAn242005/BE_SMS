package com.example.sms.model;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "student_academic")
public class StudentAcademic {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // QUẢN LÝ KHÓA HỌC
    private Integer entryYear; 
    private String batch;      // Ví dụ: K22

    // KẾT QUẢ HỌC TẬP
    private Double gpa;
    private Integer totalCredits;
    private Integer failedCredits; // Dùng để check khóa portal nếu rớt > 50%
    
    private String academicStatus;   // NORMAL, WARNING, DISMISSAL
    private String enrollmentStatus; // STUDYING, RESERVED, GRADUATED
    private String rank;
    private boolean isDebt; // Trạng thái nợ học phí
    private boolean isLocked; 
    private String lockReason;
    @ManyToOne
    @JoinColumn(name = "advisor_id")
    @JsonIgnoreProperties("students")
    private Teacher advisor; // Cố vấn học tập
}