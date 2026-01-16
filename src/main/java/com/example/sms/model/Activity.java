package com.example.sms.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "activities")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Activity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title; // Tên hoạt động

    @Column(columnDefinition = "TEXT")
    private String description; // Mô tả chi tiết

    private int point; // Điểm rèn luyện sẽ cộng

    @Column(name = "start_date")
    private LocalDateTime startDate; // Ngày diễn ra

    @Column(name = "max_participants")
    private Integer maxParticipants; // Giới hạn số người tham gia

    private String status; // UPCOMING, ONGOING, COMPLETED

    // Liên kết đến mục tiêu chí rèn luyện (VD: Mục IV.1)
    @ManyToOne
    @JoinColumn(name = "criteria_id")
    private TrainingCriteria criteria;

    // Liên kết với học kỳ để dễ dàng lọc điểm theo kỳ
    @ManyToOne
    @JoinColumn(name = "semester_id")
    private Semester semester;
}