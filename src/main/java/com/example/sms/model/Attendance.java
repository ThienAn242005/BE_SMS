package com.example.sms.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "attendance")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Liên kết với buổi học cụ thể
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    // Liên kết với bảng Student (chứa thông tin sinh viên)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student; 

    // Trạng thái: 'PRESENT', 'ABSENT', 'LATE'
    @Column(nullable = false, length = 20)
    private String status;

    // Ngày điểm danh thực tế
    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    // Ghi chú lý do
    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        // Nếu lúc lưu chưa có ngày, tự lấy ngày của hôm nay
        if (this.attendanceDate == null) {
            this.attendanceDate = LocalDate.now();
        }
    }
}