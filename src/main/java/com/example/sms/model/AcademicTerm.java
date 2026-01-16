package com.example.sms.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "academic_terms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AcademicTerm {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String termName; // Ví dụ: "Đợt 1", "Đợt 2"

    @Column(nullable = false)
    private LocalDate startDate; // Ngày bắt đầu Tuần 1

    @Column(nullable = false)
    private LocalDate endDate;   // Ngày kết thúc Tuần 15

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "semester_id", nullable = false)
    private Semester semester; // Thuộc học kỳ lớn nào (Kỳ 1, Kỳ 2, Kỳ Hè)

    // --- LOGIC HELPER METHODS ---

    /**
     * Tính toán xem một ngày cụ thể thuộc tuần thứ mấy của đợt học này
     */
    public int getWeekNumber(LocalDate date) {
        if (date.isBefore(startDate) || date.isAfter(endDate)) {
            return -1; // Ngoài phạm vi đợt học
        }
        return (int) (ChronoUnit.DAYS.between(startDate, date) / 7) + 1;
    }

    /**
     * Kiểm tra xem ngày đó có phải tuần thi (Tuần 15) hay không
     */
    public boolean isExamWeek(LocalDate date) {
        return getWeekNumber(date) == 15;
    }

    /**
     * Kiểm tra xem có phải tuần dự phòng (Tuần 13, 14) hay không
     */
    public boolean isBackupWeek(LocalDate date) {
        int week = getWeekNumber(date);
        return week == 13 || week == 14;
    }

    /**
     * Kiểm tra xem ngày đó có cho phép học bù không (Tuần 1 - 14)
     */
    public boolean isAllowReschedule(LocalDate date) {
        int week = getWeekNumber(date);
        return week >= 1 && week <= 14;
    }
}