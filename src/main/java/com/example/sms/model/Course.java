package com.example.sms.model;

import java.time.LocalDate;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "courses")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sectionCode; 
    private Integer maxCapacity;
    private Integer currentEnrolled;
    private LocalDate startDate;
    private LocalDate endDate;

    @Column(name = "tuition_fee")
    private Double tuitionFee;

    @ManyToOne
    @JoinColumn(name = "subject_id")
    private Subject subject; 

    @ManyToOne
    @JoinColumn(name = "semester_id")
    private Semester semester; 

    // --- BỔ SUNG QUAN TRỌNG: Để check logic Đợt học và Tuần thi ---
    @ManyToOne
    @JoinColumn(name = "academic_term_id")
    private AcademicTerm academicTerm; 

    @ManyToOne
    @JoinColumn(name = "teacher_id")
    private Teacher teacher; 

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JsonIgnoreProperties("course")
    private List<Schedule> schedules;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL)
    @JsonIgnore // Tránh vòng lặp vô hạn khi trả về JSON
    private List<Enrollment> enrollments;

    @ManyToOne
    @JoinColumn(name = "room_id")
    private Room room; 

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Grade> grades;
}