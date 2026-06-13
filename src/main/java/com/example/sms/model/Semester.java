package com.example.sms.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "semesters")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Semester {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name; // "Học kỳ 1", "Học kỳ 2", "Học kỳ Hè"

    private String academicYear; // "2024-2025", "2025-2026"

    @Column(unique = true)
    private String semesterCode; // "20241", "20242" (Dùng để sort và logic hệ thống)

    private LocalDate startDate; // Nên dùng LocalDate nếu được
    private LocalDate endDate;
    private boolean isCurrent;
    private String status; // "OPEN", "CLOSED", "ON_GOING" (Đang học)

    @OneToMany(mappedBy = "semester")
    @JsonIgnore
    private List<Curriculum> curriculums;

    // Vẫn nên giữ quan hệ với Course nếu Course của bro có JoinColumn(name =
    // "semester_id")
    @OneToMany(mappedBy = "semester")
    @JsonIgnore
    private List<Course> courses;
}