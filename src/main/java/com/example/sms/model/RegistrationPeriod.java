package com.example.sms.model;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "registration_periods")
public class RegistrationPeriod {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name; // Ví dụ: Đăng ký học phần Kỳ 1 - 2026
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private boolean active;

    @ManyToOne
    @JoinColumn(name = "semester_id")
    private Semester semester; // Đợt đăng ký này thuộc học kỳ nào
}