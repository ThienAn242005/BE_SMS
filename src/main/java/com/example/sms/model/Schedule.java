package com.example.sms.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import com.example.sms.enums.ScheduleStatus;
import com.example.sms.enums.SessionType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "schedules")
public class Schedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // QUAN TRỌNG: Phải có ngày cụ thể để hoãn/bù
    private LocalDate date; 

    @Enumerated(EnumType.STRING)
    private DayOfWeek dayOfWeek; // Giữ lại để dễ hiển thị Thứ trên UI

    // Quản lý theo Tiết (Ví dụ: Tiết 1 - 5)
    private Integer startPeriod;
    private Integer endPeriod;

    private LocalTime startTime;
    private LocalTime endTime;

    @ManyToOne
    @JoinColumn(name = "room_id")
    @JsonIgnoreProperties("courses")
    private Room room;

    @ManyToOne
    @JoinColumn(name = "course_id")
    @JsonIgnoreProperties({ "schedules", "enrollments", "grades" })
    private Course course;

    @ManyToOne
    @JoinColumn(name = "teacher_id")
    private Teacher teacher;

    @ManyToOne
    @JoinColumn(name = "term_id")
    private AcademicTerm academicTerm;

    @Enumerated(EnumType.STRING)
    private ScheduleStatus status = ScheduleStatus.ACTIVE; // Mặc định là ACTIVE

    @Enumerated(EnumType.STRING)
    private SessionType sessionType; // THEORY, PRACTICE, EXAM

    private String note; // Lưu lý do hoãn hoặc thông báo cho sinh viên
}