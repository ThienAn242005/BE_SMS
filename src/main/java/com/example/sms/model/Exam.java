package com.example.sms.model;

import java.time.LocalDate;
import java.time.LocalTime;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "exams")
public class Exam {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate examDate; // Ngày thi thực tế
    
    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime; 
    
    private Integer duration; // Thời gian làm bài (phút)
    private String shift; // Ca thi
    private String examType; // GIỮA KỲ, CUỐI KỲ...

    @ManyToOne
    @JoinColumn(name = "term_id") // QUAN TRỌNG: Gắn với đợt học
    private AcademicTerm academicTerm;

    @ManyToOne
    @JoinColumn(name = "course_id")
    private Course course; 

    @ManyToOne
    @JoinColumn(name = "teacher_id")
    private Teacher teacher; 

    @ManyToOne
    @JoinColumn(name = "room_id")
    private Room room; 
}