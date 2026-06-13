package com.example.sms.model;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "enrollments")
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate registrationDate;
    private boolean approved;
    @ManyToOne
    @JoinColumn(name = "term_id") // Gắn trực tiếp vào học kỳ đăng ký
    private AcademicTerm academicTerm;
    @ManyToOne
    @JoinColumn(name = "student_id")
    @JsonIgnore
    private Student student;
    @OneToOne(mappedBy = "enrollment")
    @JsonIgnore // "enrollment" là tên biến trong class Payment
    private Payment payment;
    @ManyToOne
    @JoinColumn(name = "subject_id")
    @JsonIgnoreProperties("enrollments")
    private Subject subject;
    @ManyToOne
    @JoinColumn(name = "course_id")
    @JsonIgnoreProperties("enrollments")
    private Course course;
    // getters and setters
}
