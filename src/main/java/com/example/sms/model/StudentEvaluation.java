package com.example.sms.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Data
@Entity
@Table(name = "student_evaluations")
public class StudentEvaluation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id")
    @JsonIgnoreProperties({"program", "grades", "enrollments","paymments"})
    private Student student; // Liên kết với bảng Student

    @ManyToOne
    @JoinColumn(name = "semester_id")
    private Semester semester; // Liên kết với bảng Semester

    private Integer totalPointStudent = 0; // Tổng điểm sinh viên tự chấm
    private Integer totalPointAdvisor = 0; // Tổng điểm CVHT chấm
    private Integer totalPointDept = 0;    // Tổng điểm Khoa/Trường chốt

    private String status; // DRAFT, SUBMITTED, APPROVED
    
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt;

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}